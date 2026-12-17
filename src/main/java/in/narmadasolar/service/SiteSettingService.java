package in.narmadasolar.service;

import in.narmadasolar.model.SiteSetting;
import in.narmadasolar.repository.SiteSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SiteSettingService {

    public static final String KEY_TARIFF = "calc.tariff_per_unit";
    public static final String KEY_UNITS_PER_KW = "calc.units_per_kw_month";
    public static final String KEY_PHONE = "company.phone";
    public static final String KEY_WHATSAPP = "company.whatsapp";
    public static final String KEY_EMAIL = "company.email";
    public static final String KEY_ADDRESS_EN = "company.address_en";
    public static final String KEY_ADDRESS_HI = "company.address_hi";
    public static final String KEY_CONTACT_PERSON = "company.contact_person";
    public static final String KEY_OWNER_HI = "company.owner_hi";
    public static final String KEY_GST = "company.gst_number";
    public static final String KEY_VENDOR_REG = "company.vendor_reg_number";
    public static final String KEY_HOURS_EN = "company.service_hours_en";
    public static final String KEY_HOURS_HI = "company.service_hours_hi";

    private final SiteSettingRepository repository;

    public SiteSettingService(SiteSettingRepository repository) {
        this.repository = repository;
    }

    public Map<String, String> getAllAsMap() {
        Map<String, String> map = new LinkedHashMap<>();
        for (SiteSetting s : repository.findAllByOrderBySettingKeyAsc()) {
            map.put(s.getSettingKey(), s.getSettingValue());
        }
        return map;
    }

    public List<SiteSetting> getAllSettings() {
        return repository.findAllByOrderBySettingKeyAsc();
    }

    public String getString(String key, String fallback) {
        return repository.findById(key)
                .map(SiteSetting::getSettingValue)
                .filter(v -> !v.isBlank())
                .orElse(fallback);
    }

    public double getTariffPerUnit() {
        try {
            double val = Double.parseDouble(getString(KEY_TARIFF, "7.00"));
            return val > 0 ? val : 7.00;
        } catch (NumberFormatException ex) {
            return 7.00;
        }
    }

    public int getUnitsPerKwMonth() {
        try {
            int val = Integer.parseInt(getString(KEY_UNITS_PER_KW, "120"));
            return val > 0 ? val : 120;
        } catch (NumberFormatException ex) {
            return 120;
        }
    }

    public ContactInfo getContactInfo() {
        Map<String, String> m = getAllAsMap();
        String phone = m.getOrDefault(KEY_PHONE, "+91 95214 08939");
        String whatsapp = m.getOrDefault(KEY_WHATSAPP, "919521408939").replaceAll("[^0-9]", "");
        if (whatsapp.isBlank()) {
            whatsapp = "919521408939";
        }
        return new ContactInfo(
                phone,
                phone.replaceAll("[^0-9+]", ""),
                whatsapp,
                m.getOrDefault(KEY_EMAIL, "contact@narmadasolar.example"),
                m.getOrDefault(KEY_ADDRESS_EN, "Kisan Point, Tiranga Chowk, Ganjbasoda (Vidisha), Madhya Pradesh"),
                m.getOrDefault(KEY_ADDRESS_HI, "किसान प्वाइंट, तिरंगा चौक, गंजबासौदा (विदिशा), मध्य प्रदेश"),
                m.getOrDefault(KEY_CONTACT_PERSON, "Aditya Pratap Singh Gurjar (Kirwaya)"),
                m.getOrDefault(KEY_OWNER_HI, "आदित्य प्रताप सिंह गुर्जर (किरवाया)"),
                m.getOrDefault(KEY_GST, "23XXXXX0000X1ZX (Placeholder)"),
                m.getOrDefault(KEY_VENDOR_REG, "MP-VENDOR-REG-PLACEHOLDER"),
                m.getOrDefault(KEY_HOURS_EN, "Mon – Sat, 9:30 AM – 6:30 PM"),
                m.getOrDefault(KEY_HOURS_HI, "सोमवार – शनिवार, सुबह 9:30 – शाम 6:30")
        );
    }

    @Transactional
    public void updateSettings(Map<String, String> updates) {
        for (Map.Entry<String, String> entry : updates.entrySet()) {
            repository.findById(entry.getKey()).ifPresent(setting -> {
                String clean = entry.getValue() == null ? "" : entry.getValue().trim();
                if (!clean.isEmpty()) {
                    setting.setSettingValue(clean);
                    repository.save(setting);
                }
            });
        }
    }

    public record ContactInfo(
            String phone,
            String phoneHref,
            String whatsappDigits,
            String email,
            String addressEn,
            String addressHi,
            String contactPerson,
            String ownerHi,
            String gstNumber,
            String vendorRegNumber,
            String serviceHoursEn,
            String serviceHoursHi
    ) {}
}
