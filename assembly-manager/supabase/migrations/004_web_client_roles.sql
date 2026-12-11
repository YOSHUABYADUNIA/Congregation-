-- Seed the role identifiers referenced by user_roles and expose only a user's own
-- platform-admin marker so the web client can resolve its assigned workspace.
INSERT INTO roles (id, label_fr, label_en, label_sw, is_platform_scope)
VALUES
  ('CENTRAL_ADMIN', 'Administrateur central', 'Central administrator', 'Msimamizi mkuu', TRUE),
  ('LOCAL_ADMIN', 'Administrateur local', 'Local administrator', 'Msimamizi wa kutaniko', FALSE),
  ('COBE', 'Collège (COBE)', 'Elders (COBE)', 'Baraza (COBE)', FALSE),
  ('SECRETARY', 'Secrétaire', 'Secretary', 'Katibu', FALSE),
  ('VCM_COORDINATOR', 'Responsable VCM', 'Meeting coordinator', 'Mratibu wa mkutano', FALSE),
  ('SERVICE_OVERSEER', 'Surveillant de service', 'Service overseer', 'Mwangalizi wa huduma', FALSE),
  ('GROUP_OVERSEER', 'Responsable de groupe', 'Group overseer', 'Mwangalizi wa kikundi', FALSE),
  ('PUBLISHER', 'Proclamateur', 'Publisher', 'Mhubiri', FALSE),
  ('AUTHORIZED_USER', 'Utilisateur autorisé', 'Authorized user', 'Mtumiaji aliyeidhinishwa', FALSE)
ON CONFLICT (id) DO UPDATE SET
  label_fr = EXCLUDED.label_fr,
  label_en = EXCLUDED.label_en,
  label_sw = EXCLUDED.label_sw,
  is_platform_scope = EXCLUDED.is_platform_scope;

CREATE OR REPLACE FUNCTION public.handle_new_auth_user()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
BEGIN
  INSERT INTO public.profiles (id, email, full_name)
  VALUES (
    NEW.id,
    NEW.email,
    COALESCE(NULLIF(NEW.raw_user_meta_data ->> 'full_name', ''), split_part(NEW.email, '@', 1), 'Utilisateur')
  )
  ON CONFLICT (id) DO NOTHING;
  RETURN NEW;
END;
$$;

REVOKE ALL ON FUNCTION public.handle_new_auth_user() FROM PUBLIC;

DROP TRIGGER IF EXISTS assembly_manager_create_profile ON auth.users;
CREATE TRIGGER assembly_manager_create_profile
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE FUNCTION public.handle_new_auth_user();

CREATE POLICY "platform_admins_self_select" ON platform_admins
  FOR SELECT USING (user_id = auth.uid());
