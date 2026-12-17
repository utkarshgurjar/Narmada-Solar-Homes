CREATE TABLE solar_plans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    size_kw INT NOT NULL UNIQUE,
    name_en VARCHAR(120) NOT NULL,
    name_hi VARCHAR(120) NOT NULL,
    indicative_price_inr DECIMAL(12, 2) NOT NULL,
    approx_monthly_units INT NOT NULL,
    roof_area_sqm INT NOT NULL,
    suits_en VARCHAR(300) NOT NULL,
    suits_hi VARCHAR(300) NOT NULL,
    panels_cost DECIMAL(12, 2) NULL,
    inverter_cost DECIMAL(12, 2) NULL,
    structure_cost DECIMAL(12, 2) NULL,
    wiring_protection_cost DECIMAL(12, 2) NULL,
    installation_cost DECIMAL(12, 2) NULL,
    net_metering_cost DECIMAL(12, 2) NULL,
    warranty_summary_en VARCHAR(255) NULL,
    warranty_summary_hi VARCHAR(255) NULL,
    display_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE enquiries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference_number VARCHAR(32) NOT NULL UNIQUE,
    customer_name VARCHAR(120) NOT NULL,
    mobile VARCHAR(15) NOT NULL,
    city_or_village VARCHAR(120) NOT NULL,
    district VARCHAR(80) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    monthly_bill_inr INT NULL,
    roof_type VARCHAR(60) NOT NULL,
    preferred_visit_date DATE NULL,
    scheduled_visit_date DATE NULL,
    message TEXT NULL,
    consent_given BOOLEAN NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'NEW',
    admin_notes TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_enquiries_ref_mobile ON enquiries (reference_number, mobile);
CREATE INDEX idx_enquiries_status ON enquiries (status);
CREATE INDEX idx_enquiries_district ON enquiries (district);

CREATE TABLE site_settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(500) NOT NULL,
    label_en VARCHAR(160) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE faqs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_en VARCHAR(350) NOT NULL,
    question_hi VARCHAR(350) NOT NULL,
    answer_en TEXT NOT NULL,
    answer_hi TEXT NOT NULL,
    category VARCHAR(60) NOT NULL DEFAULT 'GENERAL',
    display_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE gallery_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title_en VARCHAR(160) NOT NULL,
    title_hi VARCHAR(160) NOT NULL,
    caption_en VARCHAR(400) NOT NULL,
    caption_hi VARCHAR(400) NOT NULL,
    location_district VARCHAR(80) NOT NULL,
    system_kw INT NULL,
    image_url VARCHAR(400) NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE
);
