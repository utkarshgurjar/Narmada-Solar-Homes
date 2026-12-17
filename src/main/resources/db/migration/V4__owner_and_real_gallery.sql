INSERT INTO site_settings (setting_key, setting_value, label_en) VALUES
('company.owner_hi', 'आदित्य प्रताप सिंह गुर्जर (किरवाया)', 'Owner / Proprietor name (Hindi)');

UPDATE gallery_items
SET title_en = 'Home Exterior After Solar Installation',
    title_hi = 'सोलर लगने के बाद घर का बाहरी दृश्य',
    caption_en = 'Illustrative view of a completed residential rooftop solar array in warm daylight.',
    caption_hi = 'दिन के उजाले में पूर्ण आवासीय रूफटॉप सोलर सेटअप का उदाहरण दृश्य।',
    location_district = 'Vidisha (Ganjbasoda)',
    system_kw = 3,
    image_url = '/images/install-home-real.jpg'
WHERE display_order = 1;

UPDATE gallery_items
SET title_en = 'Elevated GI Structure on RCC Flat Roof',
    title_hi = 'आरसीसी छत पर ऊंची जीआई संरचना',
    caption_en = 'Illustrative view showing usable terrace space kept open beneath elevated solar panels.',
    caption_hi = 'सोलर पैनल के नीचे छत की खुली जगह का उपयोग दिखाता उदाहरण दृश्य।',
    location_district = 'Bhopal',
    system_kw = 3,
    image_url = '/images/install-rcc-real.jpg'
WHERE display_order = 2;

UPDATE gallery_items
SET title_en = 'Inverter, Protection & Net Meter Wall Setup',
    title_hi = 'इन्वर्टर, सुरक्षा बॉक्स व नेट मीटर सेटअप',
    caption_en = 'Illustrative view of a grid-tied inverter, ACDB/DCDB protection boxes, neat conduit wiring and net meter.',
    caption_hi = 'ग्रिड-टाइड इन्वर्टर, ACDB/DCDB सुरक्षा बॉक्स, व्यवस्थित वायरिंग और नेट मीटर का उदाहरण दृश्य।',
    location_district = 'Narmadapuram',
    system_kw = 2,
    image_url = '/images/install-inverter-real.jpg'
WHERE display_order = 3;
