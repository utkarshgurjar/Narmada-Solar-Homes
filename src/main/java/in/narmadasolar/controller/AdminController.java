package in.narmadasolar.controller;

import in.narmadasolar.model.*;
import in.narmadasolar.repository.*;
import in.narmadasolar.service.IndianFormat;
import in.narmadasolar.service.SiteSettingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final EnquiryRepository enquiryRepository;
    private final SolarPlanRepository planRepository;
    private final FaqRepository faqRepository;
    private final GalleryItemRepository galleryRepository;
    private final SiteSettingService siteSettingService;
    private final IndianFormat indianFormat;

    public AdminController(
            EnquiryRepository enquiryRepository,
            SolarPlanRepository planRepository,
            FaqRepository faqRepository,
            GalleryItemRepository galleryRepository,
            SiteSettingService siteSettingService,
            IndianFormat indianFormat
    ) {
        this.enquiryRepository = enquiryRepository;
        this.planRepository = planRepository;
        this.faqRepository = faqRepository;
        this.galleryRepository = galleryRepository;
        this.siteSettingService = siteSettingService;
        this.indianFormat = indianFormat;
    }

    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    @GetMapping({"", "/"})
    public String root() {
        return "redirect:/admin/enquiries";
    }

    @GetMapping("/enquiries")
    public String listEnquiries(
            @RequestParam(required = false) EnquiryStatus status,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String search,
            Model model
    ) {
        String cleanDistrict = (district == null || district.isBlank()) ? null : district.trim();
        String cleanSearch = (search == null || search.isBlank()) ? null : search.trim();

        List<Enquiry> enquiries = enquiryRepository.searchEnquiries(status, cleanDistrict, cleanSearch);
        List<Enquiry> allEnquiries = enquiryRepository.findAll();
        long newCount = allEnquiries.stream().filter(e -> e.getStatus() == EnquiryStatus.NEW).count();
        long visitCount = allEnquiries.stream().filter(e -> e.getStatus() == EnquiryStatus.VISIT_SCHEDULED).count();
        long completedCount = allEnquiries.stream().filter(e ->
                e.getStatus() == EnquiryStatus.INSTALLED
                        || e.getStatus() == EnquiryStatus.NET_METER_DONE
                        || e.getStatus() == EnquiryStatus.SUBSIDY_RECEIVED).count();

        model.addAttribute("enquiries", enquiries);
        model.addAttribute("totalCount", allEnquiries.size());
        model.addAttribute("newCount", newCount);
        model.addAttribute("visitCount", visitCount);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("statuses", EnquiryStatus.values());
        model.addAttribute("districts", enquiryRepository.findDistinctDistricts());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedDistrict", cleanDistrict);
        model.addAttribute("searchQuery", cleanSearch);
        return "admin/enquiries";
    }

    @GetMapping("/enquiries/export")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(required = false) EnquiryStatus status,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String search
    ) {
        String cleanDistrict = (district == null || district.isBlank()) ? null : district.trim();
        String cleanSearch = (search == null || search.isBlank()) ? null : search.trim();

        List<Enquiry> enquiries = enquiryRepository.searchEnquiries(status, cleanDistrict, cleanSearch);
        StringBuilder csv = new StringBuilder();
        csv.append("Reference,Customer Name,Mobile,City/Village,District,Pincode,Monthly Bill INR,Roof Type,Preferred Date,Scheduled Date,Status,Notes,Created At\n");
        for (Enquiry e : enquiries) {
            csv.append(csvCell(e.getReferenceNumber())).append(',')
                    .append(csvCell(e.getCustomerName())).append(',')
                    .append(csvCell(e.getMobile())).append(',')
                    .append(csvCell(e.getCityOrVillage())).append(',')
                    .append(csvCell(e.getDistrict())).append(',')
                    .append(csvCell(e.getPincode())).append(',')
                    .append(csvCell(e.getMonthlyBillInr() != null ? e.getMonthlyBillInr().toString() : "")).append(',')
                    .append(csvCell(e.getRoofType())).append(',')
                    .append(csvCell(e.getPreferredVisitDate() != null ? e.getPreferredVisitDate().toString() : "")).append(',')
                    .append(csvCell(e.getScheduledVisitDate() != null ? e.getScheduledVisitDate().toString() : "")).append(',')
                    .append(csvCell(e.getStatus().getLabelEn())).append(',')
                    .append(csvCell(e.getAdminNotes())).append(',')
                    .append(csvCell(e.getCreatedAt() != null ? e.getCreatedAt().toString() : ""))
                    .append('\n');
        }

        byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=narmada-solar-enquiries.csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(bytes);
    }

    @GetMapping("/enquiries/{id}")
    public String viewEnquiry(@PathVariable Long id, Model model) {
        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Enquiry not found: " + id));
        model.addAttribute("enquiry", enquiry);
        model.addAttribute("statuses", EnquiryStatus.values());
        return "admin/enquiry-detail";
    }

    @PostMapping("/enquiries/{id}")
    public String updateEnquiry(
            @PathVariable Long id,
            @RequestParam EnquiryStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate scheduledVisitDate,
            @RequestParam(required = false) String adminNotes,
            RedirectAttributes redirectAttributes
    ) {
        Enquiry enquiry = enquiryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Enquiry not found: " + id));
        enquiry.setStatus(status);
        enquiry.setScheduledVisitDate(scheduledVisitDate);
        enquiry.setAdminNotes(adminNotes != null ? adminNotes.trim() : null);
        enquiryRepository.save(enquiry);
        redirectAttributes.addFlashAttribute("savedMsg", "Updated enquiry " + enquiry.getReferenceNumber());
        return "redirect:/admin/enquiries/" + id;
    }

    @GetMapping("/plans")
    public String managePlans(Model model) {
        model.addAttribute("plans", planRepository.findAllByOrderByDisplayOrderAscSizeKwAsc());
        model.addAttribute("indianFormat", indianFormat);
        return "admin/plans";
    }

    @PostMapping("/plans/{id}")
    public String updatePlan(
            @PathVariable Long id,
            @RequestParam String nameEn,
            @RequestParam String nameHi,
            @RequestParam BigDecimal indicativePriceInr,
            @RequestParam Integer approxMonthlyUnits,
            @RequestParam Integer roofAreaSqm,
            @RequestParam String suitsEn,
            @RequestParam String suitsHi,
            @RequestParam(required = false) BigDecimal panelsCost,
            @RequestParam(required = false) BigDecimal inverterCost,
            @RequestParam(required = false) BigDecimal structureCost,
            @RequestParam(required = false) BigDecimal wiringProtectionCost,
            @RequestParam(required = false) BigDecimal installationCost,
            @RequestParam(required = false) BigDecimal netMeteringCost,
            @RequestParam(required = false) String warrantySummaryEn,
            @RequestParam(required = false) String warrantySummaryHi,
            @RequestParam(defaultValue = "false") boolean active,
            RedirectAttributes redirectAttributes
    ) {
        SolarPlan plan = planRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + id));
        plan.setNameEn(nameEn.trim());
        plan.setNameHi(nameHi.trim());
        plan.setIndicativePriceInr(indicativePriceInr);
        plan.setApproxMonthlyUnits(approxMonthlyUnits);
        plan.setRoofAreaSqm(roofAreaSqm);
        plan.setSuitsEn(suitsEn.trim());
        plan.setSuitsHi(suitsHi.trim());
        plan.setPanelsCost(panelsCost);
        plan.setInverterCost(inverterCost);
        plan.setStructureCost(structureCost);
        plan.setWiringProtectionCost(wiringProtectionCost);
        plan.setInstallationCost(installationCost);
        plan.setNetMeteringCost(netMeteringCost);
        plan.setWarrantySummaryEn(blankToNull(warrantySummaryEn));
        plan.setWarrantySummaryHi(blankToNull(warrantySummaryHi));
        plan.setActive(active);
        planRepository.save(plan);
        redirectAttributes.addFlashAttribute("savedMsg", "Saved " + plan.getSizeKw() + " kW plan.");
        return "redirect:/admin/plans";
    }

    @GetMapping("/settings")
    public String manageSettings(Model model) {
        model.addAttribute("settings", siteSettingService.getAllSettings());
        return "admin/settings";
    }

    @PostMapping("/settings")
    public String updateSettings(
            @RequestParam Map<String, String> allParams,
            RedirectAttributes redirectAttributes
    ) {
        siteSettingService.updateSettings(allParams);
        redirectAttributes.addFlashAttribute("savedMsg", "Settings saved.");
        return "redirect:/admin/settings";
    }

    @GetMapping("/faqs")
    public String manageFaqs(Model model) {
        model.addAttribute("faqs", faqRepository.findAllByOrderByDisplayOrderAscIdAsc());
        return "admin/faqs";
    }

    @PostMapping("/faqs")
    public String saveFaq(
            @RequestParam(required = false) Long id,
            @RequestParam String questionEn,
            @RequestParam String questionHi,
            @RequestParam String answerEn,
            @RequestParam String answerHi,
            @RequestParam(defaultValue = "GENERAL") String category,
            @RequestParam(defaultValue = "0") Integer displayOrder,
            @RequestParam(defaultValue = "false") boolean active,
            RedirectAttributes redirectAttributes
    ) {
        Faq faq = (id != null) ? faqRepository.findById(id).orElse(new Faq()) : new Faq();
        faq.setQuestionEn(questionEn.trim());
        faq.setQuestionHi(questionHi.trim());
        faq.setAnswerEn(answerEn.trim());
        faq.setAnswerHi(answerHi.trim());
        faq.setCategory(category.trim());
        faq.setDisplayOrder(displayOrder);
        faq.setActive(active);
        faqRepository.save(faq);
        redirectAttributes.addFlashAttribute("savedMsg", "FAQ saved.");
        return "redirect:/admin/faqs";
    }

    @PostMapping("/faqs/{id}/delete")
    public String deleteFaq(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        faqRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("savedMsg", "FAQ deleted.");
        return "redirect:/admin/faqs";
    }

    @GetMapping("/gallery")
    public String manageGallery(Model model) {
        model.addAttribute("items", galleryRepository.findAllByOrderByDisplayOrderAscIdAsc());
        return "admin/gallery";
    }

    @PostMapping("/gallery")
    public String saveGalleryItem(
            @RequestParam(required = false) Long id,
            @RequestParam String titleEn,
            @RequestParam String titleHi,
            @RequestParam String captionEn,
            @RequestParam String captionHi,
            @RequestParam String locationDistrict,
            @RequestParam(required = false) Integer systemKw,
            @RequestParam String imageUrl,
            @RequestParam(defaultValue = "0") Integer displayOrder,
            @RequestParam(defaultValue = "false") boolean active,
            RedirectAttributes redirectAttributes
    ) {
        GalleryItem item = (id != null) ? galleryRepository.findById(id).orElse(new GalleryItem()) : new GalleryItem();
        item.setTitleEn(titleEn.trim());
        item.setTitleHi(titleHi.trim());
        item.setCaptionEn(captionEn.trim());
        item.setCaptionHi(captionHi.trim());
        item.setLocationDistrict(locationDistrict.trim());
        item.setSystemKw(systemKw);
        item.setImageUrl(imageUrl.trim());
        item.setDisplayOrder(displayOrder);
        item.setActive(active);
        galleryRepository.save(item);
        redirectAttributes.addFlashAttribute("savedMsg", "Gallery item saved.");
        return "redirect:/admin/gallery";
    }

    @PostMapping("/gallery/{id}/delete")
    public String deleteGalleryItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        galleryRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("savedMsg", "Gallery item deleted.");
        return "redirect:/admin/gallery";
    }

    private String blankToNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }

    private String csvCell(String value) {
        if (value == null) return "\"\"";
        String clean = value.replace("\r\n", " ").replace("\n", " ");
        // Guard against spreadsheet formula injection
        if (!clean.isEmpty() && (clean.charAt(0) == '=' || clean.charAt(0) == '+' || clean.charAt(0) == '-' || clean.charAt(0) == '@')) {
            clean = "'" + clean;
        }
        return "\"" + clean.replace("\"", "\"\"") + "\"";
    }
}
