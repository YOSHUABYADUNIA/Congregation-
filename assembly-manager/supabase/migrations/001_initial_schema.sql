-- ASSEMBLY MANAGER - Initial PostgreSQL / Supabase Schema
-- Multi-tenant architecture with strict congregation_id isolation and auditability

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 1. Platform & Tenant Core
CREATE TABLE IF NOT EXISTS platform_admins (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE REFERENCES auth.users(id) ON DELETE CASCADE,
    display_name TEXT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS congregations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code TEXT NOT NULL UNIQUE,
    name TEXT NOT NULL,
    city TEXT,
    country TEXT,
    address TEXT,
    contact_email TEXT,
    contact_phone TEXT,
    default_language TEXT NOT NULL DEFAULT 'fr' CHECK (default_language IN ('fr', 'en', 'sw')),
    status TEXT NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'suspended', 'disabled')),
    enabled_modules JSONB NOT NULL DEFAULT '["dashboard","cobe","vcm","secretariat","service","territories","calendar","tasks","notifications","documents"]'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    email TEXT NOT NULL UNIQUE,
    full_name TEXT NOT NULL,
    phone TEXT,
    avatar_url TEXT,
    preferred_language TEXT NOT NULL DEFAULT 'fr' CHECK (preferred_language IN ('fr', 'en', 'sw')),
    notification_prefs JSONB NOT NULL DEFAULT '{"assignments":true,"deadlines":true,"reports":true,"meetings":true}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS roles (
    id TEXT PRIMARY KEY,
    label_fr TEXT NOT NULL,
    label_en TEXT NOT NULL,
    label_sw TEXT NOT NULL,
    is_platform_scope BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS permissions (
    id TEXT PRIMARY KEY,
    description TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS congregation_memberships (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    status TEXT NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'invited', 'suspended')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (congregation_id, user_id)
);

CREATE TABLE IF NOT EXISTS user_roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    role_id TEXT NOT NULL REFERENCES roles(id),
    granted_by UUID REFERENCES profiles(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (congregation_id, user_id, role_id)
);

CREATE TABLE IF NOT EXISTS invitations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    email TEXT NOT NULL,
    role_id TEXT NOT NULL REFERENCES roles(id),
    invited_by UUID NOT NULL REFERENCES profiles(id),
    token TEXT NOT NULL UNIQUE,
    status TEXT NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'accepted', 'revoked', 'expired')),
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 2. COBE (College of Elders - High Confidentiality)
CREATE TABLE IF NOT EXISTS meeting_agendas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    meeting_date DATE NOT NULL,
    topics JSONB NOT NULL DEFAULT '[]'::jsonb,
    chair_person TEXT,
    opening_prayer TEXT,
    closing_prayer TEXT,
    visiting_speaker TEXT,
    public_talk_title TEXT,
    is_confidential BOOLEAN NOT NULL DEFAULT TRUE,
    created_by UUID REFERENCES profiles(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS meeting_decisions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    agenda_id UUID REFERENCES meeting_agendas(id) ON DELETE SET NULL,
    summary TEXT NOT NULL,
    details TEXT,
    responsible_name TEXT NOT NULL,
    responsible_user_id UUID REFERENCES profiles(id),
    due_date DATE,
    status TEXT NOT NULL DEFAULT 'todo' CHECK (status IN ('todo', 'in_progress', 'done')),
    is_confidential BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 3. VCM Coordinator
CREATE TABLE IF NOT EXISTS weekly_programs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    week_start DATE NOT NULL,
    week_label TEXT NOT NULL,
    bible_reading TEXT,
    chairman_name TEXT,
    opening_prayer TEXT,
    closing_prayer TEXT,
    is_published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (congregation_id, week_start)
);

CREATE TABLE IF NOT EXISTS meeting_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    program_id UUID NOT NULL REFERENCES weekly_programs(id) ON DELETE CASCADE,
    section TEXT NOT NULL,
    part_title TEXT NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 10,
    assignee_name TEXT NOT NULL,
    assignee_user_id UUID REFERENCES profiles(id),
    assistant_name TEXT,
    substitute_name TEXT,
    human_validated BOOLEAN NOT NULL DEFAULT FALSE,
    status TEXT NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'confirmed', 'substituted', 'completed')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 4. Secretariat & Publishers
CREATE TABLE IF NOT EXISTS service_groups (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    overseer_name TEXT NOT NULL,
    assistant_name TEXT,
    meeting_location TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS publishers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    user_id UUID REFERENCES profiles(id),
    full_name TEXT NOT NULL,
    gender TEXT CHECK (gender IN ('M', 'F')),
    service_status TEXT NOT NULL DEFAULT 'publisher' CHECK (service_status IN ('publisher', 'auxiliary_pioneer', 'regular_pioneer', 'special_pioneer')),
    privilege TEXT DEFAULT 'none' CHECK (privilege IN ('none', 'elder', 'ministerial_servant')),
    group_id UUID REFERENCES service_groups(id) ON DELETE SET NULL,
    phone TEXT,
    email TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS group_members (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    group_id UUID NOT NULL REFERENCES service_groups(id) ON DELETE CASCADE,
    publisher_id UUID NOT NULL REFERENCES publishers(id) ON DELETE CASCADE,
    role_in_group TEXT NOT NULL DEFAULT 'member' CHECK (role_in_group IN ('overseer', 'assistant', 'member')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (group_id, publisher_id)
);

CREATE TABLE IF NOT EXISTS service_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    publisher_id UUID NOT NULL REFERENCES publishers(id) ON DELETE CASCADE,
    report_month TEXT NOT NULL, -- YYYY-MM
    participated BOOLEAN NOT NULL DEFAULT TRUE,
    hours NUMERIC(6,2),
    bible_studies INT NOT NULL DEFAULT 0,
    remarks TEXT,
    is_locked BOOLEAN NOT NULL DEFAULT FALSE,
    locked_at TIMESTAMPTZ,
    locked_by UUID REFERENCES profiles(id),
    reopen_justification TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (congregation_id, publisher_id, report_month)
);

CREATE TABLE IF NOT EXISTS pioneer_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    publisher_id UUID NOT NULL REFERENCES publishers(id) ON DELETE CASCADE,
    pioneer_type TEXT NOT NULL CHECK (pioneer_type IN ('auxiliary', 'regular', 'special')),
    start_date DATE NOT NULL,
    end_date DATE,
    service_year TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 5. Service Overseer & Territories
CREATE TABLE IF NOT EXISTS group_visits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    group_id UUID NOT NULL REFERENCES service_groups(id) ON DELETE CASCADE,
    visit_date DATE NOT NULL,
    visitor_name TEXT NOT NULL,
    notes TEXT,
    status TEXT NOT NULL DEFAULT 'planned' CHECK (status IN ('planned', 'completed', 'cancelled')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS territories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    territory_code TEXT NOT NULL,
    description TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'available' CHECK (status IN ('available', 'assigned', 'completed', 'needs_review')),
    assigned_to_name TEXT,
    assigned_group_id UUID REFERENCES service_groups(id) ON DELETE SET NULL,
    assigned_date DATE,
    last_completed_date DATE,
    center_lat DOUBLE PRECISION,
    center_lng DOUBLE PRECISION,
    boundary_geojson JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (congregation_id, territory_code)
);

CREATE TABLE IF NOT EXISTS territory_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    territory_id UUID NOT NULL REFERENCES territories(id) ON DELETE CASCADE,
    assignee_name TEXT NOT NULL,
    assigned_date DATE NOT NULL,
    returned_date DATE,
    coverage_notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 6. Calendar, Tasks, Notifications, Documents
CREATE TABLE IF NOT EXISTS calendar_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    category TEXT NOT NULL CHECK (category IN ('meeting', 'vcm', 'public_talk', 'group_visit', 'task_deadline', 'other')),
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ,
    location TEXT,
    required_role TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    description TEXT,
    assignee_name TEXT NOT NULL,
    assignee_user_id UUID REFERENCES profiles(id),
    start_date DATE,
    due_date DATE,
    priority TEXT NOT NULL DEFAULT 'medium' CHECK (priority IN ('low', 'medium', 'high', 'urgent')),
    status TEXT NOT NULL DEFAULT 'todo' CHECK (status IN ('todo', 'in_progress', 'done', 'suspended')),
    comments JSONB NOT NULL DEFAULT '[]'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    user_id UUID REFERENCES profiles(id) ON DELETE CASCADE,
    category TEXT NOT NULL,
    title TEXT NOT NULL,
    body TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    category TEXT NOT NULL,
    file_path TEXT NOT NULL,
    mime_type TEXT NOT NULL,
    is_confidential BOOLEAN NOT NULL DEFAULT FALSE,
    uploaded_by UUID REFERENCES profiles(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 7. Security, Audit & Offline Sync Metadata
CREATE TABLE IF NOT EXISTS audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID REFERENCES congregations(id) ON DELETE CASCADE,
    actor_user_id UUID REFERENCES profiles(id),
    actor_name TEXT NOT NULL,
    action TEXT NOT NULL,
    entity_type TEXT NOT NULL,
    entity_id TEXT,
    justification TEXT,
    metadata JSONB DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS sync_operations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID REFERENCES congregations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    entity_type TEXT NOT NULL,
    entity_id TEXT NOT NULL,
    operation TEXT NOT NULL CHECK (operation IN ('INSERT', 'UPDATE', 'DELETE')),
    payload JSONB NOT NULL,
    client_version BIGINT NOT NULL DEFAULT 1,
    status TEXT NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'synced', 'conflict', 'failed')),
    error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    synced_at TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS device_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    device_label TEXT NOT NULL,
    platform TEXT NOT NULL,
    last_seen_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    revoked_at TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS data_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    congregation_id UUID NOT NULL REFERENCES congregations(id) ON DELETE CASCADE,
    entity_type TEXT NOT NULL,
    version BIGINT NOT NULL DEFAULT 1,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (congregation_id, entity_type)
);

-- Indexes for multi-tenant query performance
CREATE INDEX IF NOT EXISTS idx_memberships_user ON congregation_memberships(user_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_cong_user ON user_roles(congregation_id, user_id);
CREATE INDEX IF NOT EXISTS idx_publishers_cong ON publishers(congregation_id);
CREATE INDEX IF NOT EXISTS idx_service_reports_cong_month ON service_reports(congregation_id, report_month);
CREATE INDEX IF NOT EXISTS idx_assignments_cong_prog ON meeting_assignments(congregation_id, program_id);
CREATE INDEX IF NOT EXISTS idx_territories_cong ON territories(congregation_id);
CREATE INDEX IF NOT EXISTS idx_tasks_cong ON tasks(congregation_id);
CREATE INDEX IF NOT EXISTS idx_calendar_cong_start ON calendar_events(congregation_id, starts_at);
CREATE INDEX IF NOT EXISTS idx_audit_cong_created ON audit_logs(congregation_id, created_at DESC);

-- Updated_at trigger helper
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;
