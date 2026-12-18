package in.narmadasolar.controller;

import in.narmadasolar.model.Enquiry;
import in.narmadasolar.service.EnquiryService;
import in.narmadasolar.service.RateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class TrackController {

    private final EnquiryService enquiryService;
    private final RateLimiterService rateLimiterService;

    public TrackController(EnquiryService enquiryService, RateLimiterService rateLimiterService) {
        this.enquiryService = enquiryService;
        this.rateLimiterService = rateLimiterService;
    }

    @GetMapping("/track")
    public String showTracker(
            @RequestParam(required = false) String ref,
            @RequestParam(required = false) String mobile,
            HttpServletRequest request,
            Model model
    ) {
        String cleanRef = ref != null ? ref.trim() : "";
        String cleanMobile = mobile != null ? mobile.trim() : "";
        model.addAttribute("refInput", cleanRef);
        model.addAttribute("mobileInput", cleanMobile);
        model.addAttribute("notFound", false);
        model.addAttribute("rateLimited", false);

        if (!cleanRef.isEmpty() && !cleanMobile.isEmpty()) {
            if (!rateLimiterService.allowTrack(extractClientIp(request))) {
                model.addAttribute("rateLimited", true);
                return "track";
            }
            Optional<Enquiry> found = enquiryService.track(cleanRef, cleanMobile);
            if (found.isPresent()) {
                model.addAttribute("enquiry", found.get());
            } else {
                model.addAttribute("notFound", true);
            }
        }
        return "track";
    }

    @PostMapping("/track")
    public String lookupEnquiry(
            @RequestParam(defaultValue = "") String ref,
            @RequestParam(defaultValue = "") String mobile,
            HttpServletRequest request,
            Model model
    ) {
        model.addAttribute("refInput", ref.trim());
        model.addAttribute("mobileInput", mobile.trim());
        model.addAttribute("notFound", false);
        model.addAttribute("rateLimited", false);

        String ip = extractClientIp(request);
        if (!rateLimiterService.allowTrack(ip)) {
            model.addAttribute("rateLimited", true);
            return "track";
        }

        Optional<Enquiry> found = enquiryService.track(ref, mobile);
        if (found.isPresent()) {
            model.addAttribute("enquiry", found.get());
        } else {
            model.addAttribute("notFound", true);
        }
        return "track";
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
