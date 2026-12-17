package in.narmadasolar.service;

import in.narmadasolar.model.SolarPlan;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class SubsidyCalculatorService {

    public static final long FIRST_TWO_KW_RATE_INR = 30_000L;
    public static final long THIRD_KW_RATE_INR = 18_000L;
    public static final long MAX_RESIDENTIAL_SUBSIDY_INR = 78_000L;
    public static final long HOUSING_SOCIETY_RATE_PER_KW_INR = 18_000L;
    public static final int HOUSING_SOCIETY_MAX_KW = 500;
    public static final int ROOF_SQM_PER_KW = 10;

    /**
     * Verified PM Surya Ghar residential central subsidy formula:
     * min(kW, 2) * 30000 + min(max(kW - 2, 0), 1) * 18000
     */
    public long calculateResidentialSubsidy(double kw) {
        if (kw <= 0) {
            return 0L;
        }
        double firstTwoKw = Math.min(kw, 2.0) * FIRST_TWO_KW_RATE_INR;
        double thirdKw = Math.min(Math.max(kw - 2.0, 0.0), 1.0) * THIRD_KW_RATE_INR;
        long total = Math.round(firstTwoKw + thirdKw);
        return Math.min(total, MAX_RESIDENTIAL_SUBSIDY_INR);
    }

    public long calculateResidentialSubsidy(int kw) {
        return calculateResidentialSubsidy((double) kw);
    }

    /**
     * Housing societies / RWAs (common facilities): ₹18,000 per kW up to 500 kW.
     */
    public long calculateHousingSocietySubsidy(int kw) {
        if (kw <= 0) {
            return 0L;
        }
        int eligibleKw = Math.min(kw, HOUSING_SOCIETY_MAX_KW);
        return (long) eligibleKw * HOUSING_SOCIETY_RATE_PER_KW_INR;
    }

    public int requiredRoofAreaSqm(int kw) {
        if (kw <= 0) {
            return 0;
        }
        return kw * ROOF_SQM_PER_KW;
    }

    public record EstimateResult(
            int recommendedKw,
            int selectedKw,
            int roofCapacityKw,
            boolean roofConstrained,
            long centralSubsidyInr,
            BigDecimal indicativePriceInr,
            BigDecimal estimatedNetCostInr,
            int estimatedMonthlyUnits,
            long estimatedMonthlySavingsInr,
            long estimatedAnnualSavingsInr,
            BigDecimal estimatedPaybackYears,
            double tariffPerUnit,
            int unitsPerKwMonth
    ) {}

    public EstimateResult calculateEstimate(
            Integer monthlyBillInr,
            Integer monthlyUnits,
            Integer roofAreaSqm,
            Integer selectedKwInput,
            double tariffPerUnit,
            int unitsPerKwMonth,
            List<SolarPlan> plans
    ) {
        double safeTariff = tariffPerUnit > 0 ? tariffPerUnit : 7.0;
        int safeUnitsPerKw = unitsPerKwMonth > 0 ? unitsPerKwMonth : 120;

        int inferredUnits = 0;
        if (monthlyUnits != null && monthlyUnits > 0) {
            inferredUnits = monthlyUnits;
        } else if (monthlyBillInr != null && monthlyBillInr > 0) {
            inferredUnits = (int) Math.round(monthlyBillInr / safeTariff);
        }

        int consumptionKw = inferredUnits > 0
                ? Math.max(1, (int) Math.ceil((double) inferredUnits / safeUnitsPerKw))
                : 3;

        int roofCapacityKw = (roofAreaSqm != null && roofAreaSqm > 0)
                ? Math.max(0, roofAreaSqm / ROOF_SQM_PER_KW)
                : 10;

        int recommendedKw;
        boolean roofConstrained = false;
        if (roofAreaSqm != null && roofAreaSqm > 0) {
            if (roofCapacityKw == 0) {
                recommendedKw = 1;
                roofConstrained = true;
            } else if (consumptionKw > roofCapacityKw) {
                recommendedKw = roofCapacityKw;
                roofConstrained = true;
            } else {
                recommendedKw = consumptionKw;
            }
        } else {
            recommendedKw = Math.min(consumptionKw, 10);
        }

        int selectedKw = (selectedKwInput != null && selectedKwInput >= 1 && selectedKwInput <= 10)
                ? selectedKwInput
                : Math.min(Math.max(recommendedKw, 1), 5);

        long subsidy = calculateResidentialSubsidy(selectedKw);

        Optional<SolarPlan> matchingPlan = plans == null ? Optional.empty() :
                plans.stream().filter(p -> p.getSizeKw() != null && p.getSizeKw() == selectedKw).findFirst();

        BigDecimal indicativePrice = matchingPlan.map(SolarPlan::getIndicativePriceInr).orElse(null);
        BigDecimal netCost = indicativePrice != null
                ? indicativePrice.subtract(BigDecimal.valueOf(subsidy)).max(BigDecimal.ZERO)
                : null;

        int estMonthlyUnits = selectedKw * safeUnitsPerKw;
        long estMonthlySavings = Math.round(estMonthlyUnits * safeTariff);
        long estAnnualSavings = estMonthlySavings * 12L;

        BigDecimal paybackYears = null;
        if (netCost != null && estAnnualSavings > 0) {
            paybackYears = netCost.divide(BigDecimal.valueOf(estAnnualSavings), 1, RoundingMode.HALF_UP);
        }

        return new EstimateResult(
                recommendedKw,
                selectedKw,
                roofCapacityKw,
                roofConstrained,
                subsidy,
                indicativePrice,
                netCost,
                estMonthlyUnits,
                estMonthlySavings,
                estAnnualSavings,
                paybackYears,
                safeTariff,
                safeUnitsPerKw
        );
    }
}
