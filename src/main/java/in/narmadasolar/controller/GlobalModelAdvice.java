package in.narmadasolar.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.narmadasolar.service.SiteSettingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalModelAdvice {

    private final SiteSettingService siteSettingService;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public GlobalModelAdvice(
            SiteSettingService siteSettingService,
            ObjectMapper objectMapper,
            @Value("${app.base-url:http://localhost:8080}") String baseUrl
    ) {
        this.siteSettingService = siteSettingService;
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl;
    }

    @ModelAttribute
    public void populateCommonAttributes(Model model, HttpServletRequest request) {
        boolean isHindi = "hi".equalsIgnoreCase(LocaleContextHolder.getLocale().getLanguage());
        SiteSettingService.ContactInfo contact = siteSettingService.getContactInfo();
        model.addAttribute("isHindi", isHindi);
        model.addAttribute("currentLang", isHindi ? "hi" : "en");
        model.addAttribute("toggleLang", isHindi ? "en" : "hi");
        model.addAttribute("currentPath", request.getRequestURI());
        model.addAttribute("contact", contact);
        model.addAttribute("baseUrl", baseUrl);
        model.addAttribute("localBusinessJsonLd", buildJsonLd(contact));
    }

    private String buildJsonLd(SiteSettingService.ContactInfo contact) {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("@context", "https://schema.org");
        schema.put("@type", "LocalBusiness");
        schema.put("name", "Narmada Solar Homes");
        schema.put("description", "Rooftop solar installer in Madhya Pradesh, India");
        schema.put("areaServed", "Madhya Pradesh");
        schema.put("telephone", contact.phone());
        schema.put("email", contact.email());
        schema.put("url", baseUrl);
        try {
            return objectMapper.writeValueAsString(schema).replace("</", "<\\/");
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
