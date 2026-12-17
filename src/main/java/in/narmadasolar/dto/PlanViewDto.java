package in.narmadasolar.dto;

import in.narmadasolar.model.SolarPlan;
import in.narmadasolar.service.IndianFormat;

import java.math.BigDecimal;

public record PlanViewDto(
        SolarPlan plan,
        long centralSubsidyInr,
        BigDecimal estimatedNetCostInr,
        String grossFormatted,
        String subsidyFormatted,
        String netFormatted,
        String panelsFormatted,
        String inverterFormatted,
        String structureFormatted,
        String wiringFormatted,
        String installationFormatted,
        String netMeteringFormatted
) {
    public static PlanViewDto from(SolarPlan plan, long subsidy, BigDecimal netCost, IndianFormat fmt) {
        return new PlanViewDto(
                plan,
                subsidy,
                netCost,
                fmt.inr(plan.getIndicativePriceInr()),
                fmt.inr(subsidy),
                fmt.inr(netCost),
                fmt.inr(plan.getPanelsCost()),
                fmt.inr(plan.getInverterCost()),
                fmt.inr(plan.getStructureCost()),
                fmt.inr(plan.getWiringProtectionCost()),
                fmt.inr(plan.getInstallationCost()),
                fmt.inr(plan.getNetMeteringCost())
        );
    }

    public String displayName(boolean hindi) {
        return hindi ? plan.getNameHi() : plan.getNameEn();
    }

    public String displaySuits(boolean hindi) {
        return hindi ? plan.getSuitsHi() : plan.getSuitsEn();
    }

    public String displayWarranty(boolean hindi) {
        String val = hindi ? plan.getWarrantySummaryHi() : plan.getWarrantySummaryEn();
        return (val == null || val.isBlank()) ? "" : val;
    }
}
