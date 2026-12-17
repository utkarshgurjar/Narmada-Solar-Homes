package in.narmadasolar.controller;

import in.narmadasolar.model.SolarPlan;
import in.narmadasolar.repository.SolarPlanRepository;
import in.narmadasolar.service.IndianFormat;
import in.narmadasolar.service.SiteSettingService;
import in.narmadasolar.service.SubsidyCalculatorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CalculatorController {

    private final SubsidyCalculatorService calculatorService;
    private final SiteSettingService settingService;
    private final SolarPlanRepository planRepository;
    private final IndianFormat indianFormat;

    public CalculatorController(
            SubsidyCalculatorService calculatorService,
            SiteSettingService settingService,
            SolarPlanRepository planRepository,
            IndianFormat indianFormat
    ) {
        this.calculatorService = calculatorService;
        this.settingService = settingService;
        this.planRepository = planRepository;
        this.indianFormat = indianFormat;
    }

    @GetMapping("/calculator")
    public String calculator(
            @RequestParam(required = false) Integer bill,
            @RequestParam(required = false) Integer units,
            @RequestParam(required = false) Integer roof,
            @RequestParam(required = false) Integer size,
            Model model
    ) {
        double tariff = settingService.getTariffPerUnit();
        int unitsPerKw = settingService.getUnitsPerKwMonth();
        List<SolarPlan> plans = planRepository.findByActiveTrueOrderByDisplayOrderAscSizeKwAsc();

        SubsidyCalculatorService.EstimateResult result = calculatorService.calculateEstimate(
                bill, units, roof, size, tariff, unitsPerKw, plans
        );

        Map<Integer, BigDecimal> planPrices = new LinkedHashMap<>();
        for (SolarPlan p : plans) {
            planPrices.put(p.getSizeKw(), p.getIndicativePriceInr());
        }

        model.addAttribute("bill", bill);
        model.addAttribute("units", units);
        model.addAttribute("roof", roof);
        model.addAttribute("result", result);
        model.addAttribute("tariff", tariff);
        model.addAttribute("unitsPerKw", unitsPerKw);
        model.addAttribute("planPrices", planPrices);
        model.addAttribute("subsidyFormatted", indianFormat.inr(result.centralSubsidyInr()));
        model.addAttribute("indicativeFormatted", indianFormat.inr(result.indicativePriceInr()));
        model.addAttribute("netCostFormatted", indianFormat.inr(result.estimatedNetCostInr()));
        model.addAttribute("savingsFormatted", indianFormat.inr(result.estimatedMonthlySavingsInr()));
        return "calculator";
    }
}
