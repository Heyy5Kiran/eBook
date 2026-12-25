-- Chakrir Bazar (চাকরির বাজার) — Supabase PostgreSQL Schema
-- Complete relational schema with UUID primary keys, FKs, constraints, indexes, soft deletes.

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 1. Admin Roles
CREATE TABLE IF NOT EXISTS admin_roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug VARCHAR(32) UNIQUE NOT NULL CHECK (slug IN ('user', 'editor', 'moderator', 'admin', 'super_admin')),
    display_name VARCHAR(64) NOT NULL,
    permissions JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 2. Users
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    role_slug VARCHAR(32) NOT NULL DEFAULT 'user' REFERENCES admin_roles(slug),
    is_active BOOLEAN NOT NULL DEFAULT true,
    is_email_verified BOOLEAN NOT NULL DEFAULT false,
    deleted_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role_slug);

-- 3. User Profiles
CREATE TABLE IF NOT EXISTS user_profiles (
    user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(32),
    preferred_language VARCHAR(8) NOT NULL DEFAULT 'en' CHECK (preferred_language IN ('en', 'bn')),
    avatar_url TEXT,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 4. Book Categories
CREATE TABLE IF NOT EXISTS book_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug VARCHAR(64) UNIQUE NOT NULL,
    name_en VARCHAR(100) NOT NULL,
    name_bn VARCHAR(120) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 5. Books (PDF eBooks stored privately in Cloudflare R2)
CREATE TABLE IF NOT EXISTS books (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(255) NOT NULL,
    title_bn VARCHAR(255),
    author VARCHAR(180) NOT NULL,
    category_slug VARCHAR(64) NOT NULL REFERENCES book_categories(slug),
    description TEXT NOT NULL DEFAULT '',
    cover_object_key TEXT,
    pdf_object_key TEXT NOT NULL UNIQUE,
    file_size_bytes BIGINT NOT NULL CHECK (file_size_bytes > 0),
    page_count INT NOT NULL DEFAULT 1,
    sha256_checksum VARCHAR(64) NOT NULL,
    download_available BOOLEAN NOT NULL DEFAULT true,
    is_published BOOLEAN NOT NULL DEFAULT true,
    is_popular BOOLEAN NOT NULL DEFAULT false,
    view_count INT NOT NULL DEFAULT 0,
    download_count INT NOT NULL DEFAULT 0,
    uploaded_by UUID REFERENCES users(id),
    deleted_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_books_category ON books(category_slug);
CREATE INDEX IF NOT EXISTS idx_books_published ON books(is_published, deleted_at);

-- 6. Job Categories
CREATE TABLE IF NOT EXISTS job_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug VARCHAR(64) UNIQUE NOT NULL,
    name_en VARCHAR(100) NOT NULL,
    name_bn VARCHAR(120) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 7. Job Circulars
CREATE TABLE IF NOT EXISTS job_circulars (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    circular_code VARCHAR(80),
    title VARCHAR(255) NOT NULL,
    title_bn VARCHAR(255),
    organization VARCHAR(220) NOT NULL,
    category_slug VARCHAR(64) NOT NULL REFERENCES job_categories(slug),
    published_date DATE NOT NULL,
    deadline DATE NOT NULL,
    vacancies VARCHAR(120),
    salary VARCHAR(160),
    description TEXT NOT NULL,
    qualifications TEXT NOT NULL,
    apply_instructions TEXT NOT NULL,
    official_url TEXT NOT NULL,
    source_reference VARCHAR(255) NOT NULL,
    attachment_object_key TEXT,
    is_featured BOOLEAN NOT NULL DEFAULT false,
    is_published BOOLEAN NOT NULL DEFAULT true,
    view_count INT NOT NULL DEFAULT 0,
    scheduled_publish_at TIMESTAMPTZ,
    created_by UUID REFERENCES users(id),
    deleted_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_jobs_category ON job_circulars(category_slug);
CREATE INDEX IF NOT EXISTS idx_jobs_deadline ON job_circulars(deadline);
CREATE INDEX IF NOT EXISTS idx_jobs_published ON job_circulars(is_published, deleted_at);

-- 8. News Sources
CREATE TABLE IF NOT EXISTS news_sources (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL,
    base_url TEXT UNIQUE NOT NULL,
    feed_url TEXT,
    robots_checked_at TIMESTAMPTZ,
    is_enabled BOOLEAN NOT NULL DEFAULT true,
    min_interval_minutes INT NOT NULL DEFAULT 60,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 9. News Imports (requires admin approval before publication)
CREATE TABLE IF NOT EXISTS news_imports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_id UUID REFERENCES news_sources(id) ON DELETE SET NULL,
    source_url TEXT UNIQUE NOT NULL,
    headline VARCHAR(255) NOT NULL,
    summary TEXT NOT NULL DEFAULT '',
    suggested_category VARCHAR(64) DEFAULT 'government',
    published_at TIMESTAMPTZ,
    status VARCHAR(24) NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'approved', 'rejected')),
    reviewed_by UUID REFERENCES users(id),
    reviewed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_news_imports_status ON news_imports(status);

-- 10. Bookmarks
CREATE TABLE IF NOT EXISTS bookmarks (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    job_id UUID NOT NULL REFERENCES job_circulars(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, job_id)
);

-- 11. Reading History
CREATE TABLE IF NOT EXISTS reading_history (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    book_id UUID NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    last_page INT NOT NULL DEFAULT 0,
    total_pages INT NOT NULL DEFAULT 1,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, book_id)
);

-- 12. Downloads
CREATE TABLE IF NOT EXISTS downloads (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    book_id UUID NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    downloaded_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_downloads_user ON downloads(user_id);
CREATE INDEX IF NOT EXISTS idx_downloads_book ON downloads(book_id);

-- 13. Notifications
CREATE TABLE IF NOT EXISTS notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(200) NOT NULL,
    body TEXT NOT NULL,
    topic VARCHAR(64) NOT NULL DEFAULT 'announcements',
    target_ref_id UUID,
    sent_by UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 14. Device Tokens (FCM)
CREATE TABLE IF NOT EXISTS device_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    token TEXT UNIQUE NOT NULL,
    platform VARCHAR(20) NOT NULL DEFAULT 'android',
    topics JSONB NOT NULL DEFAULT '["government","bank","ngo","pdfs","deadlines","announcements"]'::jsonb,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 15. Admin Audit Logs
CREATE TABLE IF NOT EXISTS admin_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(64) NOT NULL,
    target_id VARCHAR(120),
    details JSONB NOT NULL DEFAULT '{}'::jsonb,
    ip_address VARCHAR(64),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_audit_created ON admin_audit_logs(created_at DESC);

-- 16. Application Settings
CREATE TABLE IF NOT EXISTS app_settings (
    key VARCHAR(100) PRIMARY KEY,
    value JSONB NOT NULL DEFAULT '{}'::jsonb,
    updated_by UUID REFERENCES users(id),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Seed Roles
INSERT INTO admin_roles (slug, display_name, permissions) VALUES
('user', 'User', '{"read": true, "bookmark": true}'::jsonb),
('editor', 'Editor', '{"manage_jobs": true, "manage_books": true}'::jsonb),
('moderator', 'Moderator', '{"manage_news": true, "moderate_users": true}'::jsonb),
('admin', 'Admin', '{"manage_jobs": true, "manage_books": true, "manage_news": true, "manage_users": true, "view_analytics": true}'::jsonb),
('super_admin', 'Super Admin', '{"all": true}'::jsonb)
ON CONFLICT (slug) DO NOTHING;

-- Seed 8 Job Categories
INSERT INTO job_categories (slug, name_en, name_bn, sort_order) VALUES
('government', 'Government Jobs', 'সরকারি চাকরি', 1),
('bank', 'Bank Jobs', 'ব্যাংক চাকরি', 2),
('ngo', 'NGO Jobs', 'এনজিও চাকরি', 3),
('private', 'Private Jobs', 'বেসরকারি চাকরি', 4),
('defence', 'Defence Jobs', 'প্রতিরক্ষা চাকরি', 5),
('education', 'Education Jobs', 'শিক্ষা চাকরি', 6),
('healthcare', 'Healthcare Jobs', 'স্বাস্থ্যসেবা চাকরি', 7),
('other', 'Other Jobs', 'অন্যান্য চাকরি', 8)
ON CONFLICT (slug) DO NOTHING;

-- Seed 12 Book Categories
INSERT INTO book_categories (slug, name_en, name_bn, sort_order) VALUES
('govt_prep', 'Government Job Preparation', 'সরকারি চাকরি প্রস্তুতি', 1),
('bank_prep', 'Bank Job Preparation', 'ব্যাংক চাকরি প্রস্তুতি', 2),
('ngo_prep', 'NGO Job Preparation', 'এনজিও চাকরি প্রস্তুতি', 3),
('gk', 'General Knowledge', 'সাধারণ জ্ঞান', 4),
('bangla', 'Bangla', 'বাংলা', 5),
('english', 'English', 'ইংরেজি', 6),
('math', 'Mathematics', 'গণিত', 7),
('ict', 'ICT', 'আইসিটি', 8),
('science', 'Science', 'বিজ্ঞান', 9),
('prev_questions', 'Previous Questions', 'বিগত প্রশ্ন', 10),
('model_tests', 'Model Tests', 'মডেল টেস্ট', 11),
('other', 'Other', 'অন্যান্য', 12)
ON CONFLICT (slug) DO NOTHING;

-- Seed Official Job News Sources
INSERT INTO news_sources (name, base_url, feed_url, is_enabled, min_interval_minutes) VALUES
('BD Govt Job Net', 'https://bdgovtjob.net/', 'https://bdgovtjob.net/feed/', true, 120),
('BD Govt Info', 'https://bdgovt.info/', 'https://bdgovt.info/feed/', true, 120)
ON CONFLICT (base_url) DO NOTHING;

-- Default App Settings
INSERT INTO app_settings (key, value) VALUES
('ads_config', '{"online_read_ads": 1, "download_ads": 2, "test_mode": true}'::jsonb),
('storage_config', '{"provider": "cloudflare_r2", "signed_url_ttl_seconds": 300, "max_pdf_mb": 25}'::jsonb)
ON CONFLICT (key) DO NOTHING;
