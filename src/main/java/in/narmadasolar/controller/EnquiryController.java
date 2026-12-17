package in.narmadasolar.controller;

import in.narmadasolar.dto.EnquiryFormDto;
import in.narmadasolar.model.Enquiry;
import in.narmadasolar.service.EnquiryService;
import in.narmadasolar.service.RateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;
import java.util.List;

@Controller
public class EnquiryController {

    private static final List<String> MP_DISTRICTS = List.of(
            "Vidisha", "Bhopal", "Narmadapuram", "Indore", "Jabalpur", "Gwalior",
            "Ujjain", "Sagar", "Raisen", "Sehore", "Dewas", "Harda", "Betul",
            "Rewa", "Satna", "Chhindwara", "Katni", "Ratlam", "Other MP District"
    );

    private final EnquiryService enquiryService;
    private final RateLimiterService rateLimiterService;

    public EnquiryController(EnquiryService enquiryService, RateLimiterService rateLimiterService) {
        this.enquiryService = enquiryService;
        this.rateLimiterService = rateLimiterService;
    }

    @GetMapping("/enquiry")
    public String showForm(Model model) {
        if (!model.containsAttribute("enquiryForm")) {
            EnquiryFormDto dto = new EnquiryFormDto();
            dto.setFormLoadedAt(Instant.now().toEpochMilli());
            model.addAttribute("enquiryForm", dto);
        }
        model.addAttribute("districts", MP_DISTRICTS);
        return "enquiry";
    }

    @PostMapping("/enquiry")
    public String submitForm(
            @Valid @ModelAttribute("enquiryForm") EnquiryFormDto form,
            BindingResult bindingResult,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        model.addAttribute("districts", MP_DISTRICTS);

        // Normalize common +91 / 0 mobile formatting before or alongside validation
        String normalizedMobile = enquiryService.normalizeMobile(form.getMobile());
        if (!normalizedMobile.matches("^[6-9]\\d{9}$")) {
            bindingResult.rejectValue("mobile", "validation.mobile.invalid");
        } else {
            form.setMobile(normalizedMobile);
        }

        // Spam check 1: Honeypot field must remain empty
        if (form.getWebsite() != null && !form.getWebsite().isBlank()) {
            model.addAttribute("spamBlocked", true);
            return "enquiry";
        }

        // Spam check 2: Instant automated submission (< 1.2s)
        long now = Instant.now().toEpochMilli();
        if (form.getFormLoadedAt() == null || (now - form.getFormLoadedAt()) < 1200L) {
            model.addAttribute("spamBlocked", true);
            return "enquiry";
        }

        // Rate limit check per IP
        String clientIp = extractClientIp(request);
        if (!rateLimiterService.allowEnquiry(clientIp)) {
            model.addAttribute("rateLimited", true);
            return "enquiry";
        }

        if (bindingResult.hasErrors()) {
            return "enquiry";
        }

        Enquiry saved = enquiryService.submitEnquiry(form);
        redirectAttributes.addFlashAttribute("submittedRef", saved.getReferenceNumber());
        redirectAttributes.addFlashAttribute("submittedMobile", saved.getMobile());
        redirectAttributes.addFlashAttribute("submittedName", saved.getCustomerName());
        return "redirect:/enquiry";
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
