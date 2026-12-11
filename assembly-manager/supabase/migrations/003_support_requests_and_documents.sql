-- ASSEMBLY MANAGER - Migration 003
-- Support requests raised by local congregations, managed by the central administrator,
-- plus readable policies for generated documents.

CREATE TABLE IF NOT EXISTS support_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_code TEXT NOT NULL,
    subject TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'open' CHECK (status IN ('open', 'resolved')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE support_requests ENABLE ROW LEVEL SECURITY;

-- Any authenticated user may open a request; only central admins read and resolve them.
CREATE POLICY "support_requests_insert_authenticated" ON support_requests
  FOR INSERT WITH CHECK (auth.uid() IS NOT NULL);

CREATE POLICY "support_requests_select_admin" ON support_requests
  FOR SELECT USING (is_platform_admin());

CREATE POLICY "support_requests_update_admin" ON support_requests
  FOR UPDATE USING (is_platform_admin()) WITH CHECK (is_platform_admin());

CREATE TRIGGER support_requests_set_updated_at
  BEFORE UPDATE ON support_requests
  FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- Generated documents: readable by active members, maintained by local staff roles.
CREATE POLICY "documents_read_member" ON documents
  FOR SELECT USING (is_congregation_member(congregation_id));

CREATE POLICY "documents_write_staff" ON documents
  FOR ALL USING (
    has_congregation_role(
      congregation_id,
      ARRAY['LOCAL_ADMIN', 'COBE', 'SECRETARY', 'VCM_COORDINATOR', 'SERVICE_OVERSEER']
    )
  )
  WITH CHECK (
    has_congregation_role(
      congregation_id,
      ARRAY['LOCAL_ADMIN', 'COBE', 'SECRETARY', 'VCM_COORDINATOR', 'SERVICE_OVERSEER']
    )
  );
