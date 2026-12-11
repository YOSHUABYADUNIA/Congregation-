-- ASSEMBLY MANAGER - Zero-Trust Row Level Security (RLS) Policies
-- Enforces strict congregation isolation and protects confidential COBE / Secretariat records.

-- Helper functions
CREATE OR REPLACE FUNCTION is_platform_admin()
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
AS $$
  SELECT EXISTS (
    SELECT 1 FROM platform_admins
    WHERE user_id = auth.uid() AND is_active = TRUE
  );
$$;

CREATE OR REPLACE FUNCTION is_congregation_member(target_cong_id UUID)
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
AS $$
  SELECT EXISTS (
    SELECT 1 FROM congregation_memberships cm
    JOIN congregations c ON c.id = cm.congregation_id
    WHERE cm.congregation_id = target_cong_id
      AND cm.user_id = auth.uid()
      AND cm.status = 'active'
      AND c.status = 'active'
  );
$$;

CREATE OR REPLACE FUNCTION has_congregation_role(target_cong_id UUID, allowed_roles TEXT[])
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
AS $$
  SELECT EXISTS (
    SELECT 1 FROM user_roles ur
    JOIN congregation_memberships cm
      ON cm.congregation_id = ur.congregation_id AND cm.user_id = ur.user_id
    WHERE ur.congregation_id = target_cong_id
      AND ur.user_id = auth.uid()
      AND cm.status = 'active'
      AND ur.role_id = ANY(allowed_roles)
  );
$$;

-- Enable RLS across all tables
ALTER TABLE platform_admins ENABLE ROW LEVEL SECURITY;
ALTER TABLE congregations ENABLE ROW LEVEL SECURITY;
ALTER TABLE profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE invitations ENABLE ROW LEVEL SECURITY;
ALTER TABLE congregation_memberships ENABLE ROW LEVEL SECURITY;
ALTER TABLE roles ENABLE ROW LEVEL SECURITY;
ALTER TABLE permissions ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_roles ENABLE ROW LEVEL SECURITY;
ALTER TABLE meeting_agendas ENABLE ROW LEVEL SECURITY;
ALTER TABLE meeting_decisions ENABLE ROW LEVEL SECURITY;
ALTER TABLE weekly_programs ENABLE ROW LEVEL SECURITY;
ALTER TABLE meeting_assignments ENABLE ROW LEVEL SECURITY;
ALTER TABLE publishers ENABLE ROW LEVEL SECURITY;
ALTER TABLE service_reports ENABLE ROW LEVEL SECURITY;
ALTER TABLE pioneer_records ENABLE ROW LEVEL SECURITY;
ALTER TABLE service_groups ENABLE ROW LEVEL SECURITY;
ALTER TABLE group_members ENABLE ROW LEVEL SECURITY;
ALTER TABLE territories ENABLE ROW LEVEL SECURITY;
ALTER TABLE territory_assignments ENABLE ROW LEVEL SECURITY;
ALTER TABLE group_visits ENABLE ROW LEVEL SECURITY;
ALTER TABLE calendar_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE tasks ENABLE ROW LEVEL SECURITY;
ALTER TABLE notifications ENABLE ROW LEVEL SECURITY;
ALTER TABLE documents ENABLE ROW LEVEL SECURITY;
ALTER TABLE audit_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE sync_operations ENABLE ROW LEVEL SECURITY;
ALTER TABLE device_sessions ENABLE ROW LEVEL SECURITY;
ALTER TABLE data_versions ENABLE ROW LEVEL SECURITY;

-- Congregations: Central admin can manage spaces; members can view their own congregation metadata
CREATE POLICY "congregations_select" ON congregations
  FOR SELECT USING (is_platform_admin() OR is_congregation_member(id));

CREATE POLICY "congregations_manage_central" ON congregations
  FOR ALL USING (is_platform_admin()) WITH CHECK (is_platform_admin());

-- Profiles: Users read/update own profile; local admins see members in same congregation
CREATE POLICY "profiles_self" ON profiles
  FOR ALL USING (id = auth.uid()) WITH CHECK (id = auth.uid());

CREATE POLICY "profiles_same_cong_select" ON profiles
  FOR SELECT USING (
    EXISTS (
      SELECT 1 FROM congregation_memberships cm1
      JOIN congregation_memberships cm2 ON cm1.congregation_id = cm2.congregation_id
      WHERE cm1.user_id = auth.uid() AND cm2.user_id = profiles.id
        AND cm1.status = 'active'
    )
  );

-- Memberships & Roles: Strict separation (Central Admin cannot alter internal confidential data; Local Admin manages local roles)
CREATE POLICY "memberships_select" ON congregation_memberships
  FOR SELECT USING (user_id = auth.uid() OR has_congregation_role(congregation_id, ARRAY['LOCAL_ADMIN', 'COBE', 'SECRETARY']));

CREATE POLICY "memberships_local_admin" ON congregation_memberships
  FOR ALL USING (has_congregation_role(congregation_id, ARRAY['LOCAL_ADMIN']))
  WITH CHECK (has_congregation_role(congregation_id, ARRAY['LOCAL_ADMIN']));

CREATE POLICY "user_roles_select" ON user_roles
  FOR SELECT USING (is_congregation_member(congregation_id));

CREATE POLICY "user_roles_manage" ON user_roles
  FOR ALL USING (has_congregation_role(congregation_id, ARRAY['LOCAL_ADMIN']))
  WITH CHECK (has_congregation_role(congregation_id, ARRAY['LOCAL_ADMIN']));

-- COBE Confidential Tables: STRICTLY COBE only (Central Admin has NO automatic access!)
CREATE POLICY "cobe_agendas_access" ON meeting_agendas
  FOR ALL USING (has_congregation_role(congregation_id, ARRAY['COBE']))
  WITH CHECK (has_congregation_role(congregation_id, ARRAY['COBE']));

CREATE POLICY "cobe_decisions_access" ON meeting_decisions
  FOR ALL USING (has_congregation_role(congregation_id, ARRAY['COBE']))
  WITH CHECK (has_congregation_role(congregation_id, ARRAY['COBE']));

-- VCM Tables
CREATE POLICY "vcm_programs_read" ON weekly_programs
  FOR SELECT USING (is_congregation_member(congregation_id));

CREATE POLICY "vcm_programs_write" ON weekly_programs
  FOR ALL USING (has_congregation_role(congregation_id, ARRAY['VCM_COORDINATOR', 'COBE', 'LOCAL_ADMIN']))
  WITH CHECK (has_congregation_role(congregation_id, ARRAY['VCM_COORDINATOR', 'COBE', 'LOCAL_ADMIN']));

CREATE POLICY "vcm_assignments_read" ON meeting_assignments
  FOR SELECT USING (is_congregation_member(congregation_id));

CREATE POLICY "vcm_assignments_write" ON meeting_assignments
  FOR ALL USING (has_congregation_role(congregation_id, ARRAY['VCM_COORDINATOR', 'COBE']))
  WITH CHECK (has_congregation_role(congregation_id, ARRAY['VCM_COORDINATOR', 'COBE']));

-- Secretariat & Service Reports
CREATE POLICY "publishers_read" ON publishers
  FOR SELECT USING (
    has_congregation_role(congregation_id, ARRAY['SECRETARY', 'COBE', 'SERVICE_OVERSEER', 'GROUP_OVERSEER', 'VCM_COORDINATOR'])
    OR user_id = auth.uid()
  );

CREATE POLICY "publishers_write" ON publishers
  FOR ALL USING (has_congregation_role(congregation_id, ARRAY['SECRETARY', 'LOCAL_ADMIN']))
  WITH CHECK (has_congregation_role(congregation_id, ARRAY['SECRETARY', 'LOCAL_ADMIN']));

CREATE POLICY "reports_read" ON service_reports
  FOR SELECT USING (
    has_congregation_role(congregation_id, ARRAY['SECRETARY', 'COBE', 'SERVICE_OVERSEER', 'GROUP_OVERSEER'])
    OR EXISTS (SELECT 1 FROM publishers p WHERE p.id = service_reports.publisher_id AND p.user_id = auth.uid())
  );

CREATE POLICY "reports_write_unlocked" ON service_reports
  FOR INSERT WITH CHECK (
    has_congregation_role(congregation_id, ARRAY['SECRETARY', 'GROUP_OVERSEER'])
    OR EXISTS (SELECT 1 FROM publishers p WHERE p.id = service_reports.publisher_id AND p.user_id = auth.uid())
  );

CREATE POLICY "reports_update_secretary" ON service_reports
  FOR UPDATE USING (
    has_congregation_role(congregation_id, ARRAY['SECRETARY'])
    OR (NOT is_locked AND EXISTS (SELECT 1 FROM publishers p WHERE p.id = service_reports.publisher_id AND p.user_id = auth.uid()))
  );

-- Service Groups & Territories
CREATE POLICY "groups_read" ON service_groups FOR SELECT USING (is_congregation_member(congregation_id));
CREATE POLICY "groups_write" ON service_groups
  FOR ALL USING (has_congregation_role(congregation_id, ARRAY['SERVICE_OVERSEER', 'SECRETARY', 'LOCAL_ADMIN']))
  WITH CHECK (has_congregation_role(congregation_id, ARRAY['SERVICE_OVERSEER', 'SECRETARY', 'LOCAL_ADMIN']));

CREATE POLICY "territories_read" ON territories FOR SELECT USING (is_congregation_member(congregation_id));
CREATE POLICY "territories_write" ON territories
  FOR ALL USING (has_congregation_role(congregation_id, ARRAY['SERVICE_OVERSEER', 'GROUP_OVERSEER', 'SECRETARY']))
  WITH CHECK (has_congregation_role(congregation_id, ARRAY['SERVICE_OVERSEER', 'GROUP_OVERSEER', 'SECRETARY']));

-- Calendar, Tasks, Notifications, Sync, Audit
CREATE POLICY "calendar_read" ON calendar_events FOR SELECT USING (is_congregation_member(congregation_id));
CREATE POLICY "calendar_write" ON calendar_events
  FOR ALL USING (has_congregation_role(congregation_id, ARRAY['LOCAL_ADMIN', 'COBE', 'VCM_COORDINATOR', 'SECRETARY', 'SERVICE_OVERSEER']))
  WITH CHECK (has_congregation_role(congregation_id, ARRAY['LOCAL_ADMIN', 'COBE', 'VCM_COORDINATOR', 'SECRETARY', 'SERVICE_OVERSEER']));

CREATE POLICY "tasks_access" ON tasks
  FOR ALL USING (is_congregation_member(congregation_id))
  WITH CHECK (is_congregation_member(congregation_id));

CREATE POLICY "notifications_self" ON notifications
  FOR ALL USING (user_id = auth.uid() OR (user_id IS NULL AND is_congregation_member(congregation_id)));

CREATE POLICY "sync_operations_self" ON sync_operations
  FOR ALL USING (user_id = auth.uid()) WITH CHECK (user_id = auth.uid());

CREATE POLICY "audit_logs_read" ON audit_logs
  FOR SELECT USING (
    (congregation_id IS NULL AND is_platform_admin())
    OR has_congregation_role(congregation_id, ARRAY['LOCAL_ADMIN', 'COBE', 'SECRETARY'])
  );

CREATE POLICY "audit_logs_insert" ON audit_logs
  FOR INSERT WITH CHECK (auth.uid() IS NOT NULL);
