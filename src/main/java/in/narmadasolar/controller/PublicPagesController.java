package in.narmadasolar.controller;

import in.narmadasolar.dto.PlanViewDto;
import in.narmadasolar.model.SolarPlan;
import in.narmadasolar.repository.FaqRepository;
import in.narmadasolar.repository.GalleryItemRepository;
import in.narmadasolar.repository.SolarPlanRepository;
import in.narmadasolar.service.IndianFormat;
import in.narmadasolar.service.SubsidyCalculatorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class PublicPagesController {

    private final SolarPlanRepository planRepository;
    private final FaqRepository faqRepository;
    private final GalleryItemRepository galleryRepository;
    private final SubsidyCalculatorService calculatorService;
    private final IndianFormat indianFormat;

    public PublicPagesController(
            SolarPlanRepository planRepository,
            FaqRepository faqRepository,
            GalleryItemRepository galleryRepository,
            SubsidyCalculatorService calculatorService,
            IndianFormat indianFormat
    ) {
        this.planRepository = planRepository;
        this.faqRepository = faqRepository;
        this.galleryRepository = galleryRepository;
        this.calculatorService = calculatorService;
        this.indianFormat = indianFormat;
    }

    private List<PlanViewDto> loadActivePlanViews() {
        List<SolarPlan> plans = planRepository.findByActiveTrueOrderByDisplayOrderAscSizeKwAsc();
        return plans.stream().map(plan -> {
            long subsidy = calculatorService.calculateResidentialSubsidy(plan.getSizeKw());
            BigDecimal net = plan.getIndicativePriceInr()
                    .subtract(BigDecimal.valueOf(subsidy))
                    .max(BigDecimal.ZERO);
            return PlanViewDto.from(plan, subsidy, net, indianFormat);
        }).toList();
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("plans", loadActivePlanViews());
        model.addAttribute("galleryItems", galleryRepository.findByActiveTrueOrderByDisplayOrderAscIdAsc());
        return "index";
    }

    @GetMapping("/plans")
    public String plans(Model model) {
        model.addAttribute("plans", loadActivePlanViews());
        return "plans";
    }

    @GetMapping("/how-it-works")
    public String howItWorks() {
        return "how-it-works";
    }

    @GetMapping("/eligibility")
    public String eligibility(Model model) {
        model.addAttribute("faqs", faqRepository.findByActiveTrueOrderByDisplayOrderAscIdAsc());
        return "eligibility";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("galleryItems", galleryRepository.findByActiveTrueOrderByDisplayOrderAscIdAsc());
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    @GetMapping("/privacy")
    public String privacy() {
        return "privacy";
    }
}
