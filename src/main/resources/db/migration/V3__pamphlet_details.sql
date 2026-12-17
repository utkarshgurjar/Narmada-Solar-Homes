UPDATE site_settings SET setting_value = '+91 95214 08939' WHERE setting_key = 'company.phone';
UPDATE site_settings SET setting_value = '919521408939' WHERE setting_key = 'company.whatsapp';
UPDATE site_settings SET setting_value = 'Kisan Point, Tiranga Chowk, Ganjbasoda (Vidisha) — Serving Bhopal, Vidisha, Narmadapuram & Madhya Pradesh' WHERE setting_key = 'company.address_en';
UPDATE site_settings SET setting_value = 'किसान प्वाइंट, तिरंगा चौक, गंजबासौदा (विदिशा) — भोपाल, विदिशा, नर्मदापुरम और पूरे मध्य प्रदेश में सेवा उपलब्ध' WHERE setting_key = 'company.address_hi';

INSERT INTO site_settings (setting_key, setting_value, label_en) VALUES
('company.contact_person', 'Aditya Pratap Singh Gurjar (Kirwaya)', 'Primary contact name');
