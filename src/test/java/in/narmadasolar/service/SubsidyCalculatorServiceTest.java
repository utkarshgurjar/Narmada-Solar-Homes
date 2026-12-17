package in.narmadasolar.service;

import in.narmadasolar.model.SolarPlan;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SubsidyCalculatorServiceTest {

    private final SubsidyCalculatorService service = new SubsidyCalculatorService();

    @Test
    void residentialSubsidyMatchesVerifiedFormula() {
        assertThat(service.calculateResidentialSubsidy(0)).isEqualTo(0L);
        assertThat(service.calculateResidentialSubsidy(-2)).isEqualTo(0L);
        assertThat(service.calculateResidentialSubsidy(1)).isEqualTo(30_000L);
        assertThat(service.calculateResidentialSubsidy(1.5)).isEqualTo(45_000L);
        assertThat(service.calculateResidentialSubsidy(2)).isEqualTo(60_000L);
        assertThat(service.calculateResidentialSubsidy(2.5)).isEqualTo(69_000L);
        assertThat(service.calculateResidentialSubsidy(3)).isEqualTo(78_000L);
        assertThat(service.calculateResidentialSubsidy(4)).isEqualTo(78_000L);
        assertThat(service.calculateResidentialSubsidy(5)).isEqualTo(78_000L);
        assertThat(service.calculateResidentialSubsidy(10)).isEqualTo(78_000L);
    }

    @Test
    void housingSocietySubsidyApplies18kPerKwCappedAt500Kw() {
        assertThat(service.calculateHousingSocietySubsidy(0)).isEqualTo(0L);
        assertThat(service.calculateHousingSocietySubsidy(10)).isEqualTo(180_000L);
        assertThat(service.calculateHousingSocietySubsidy(500)).isEqualTo(9_000_000L);
        assertThat(service.calculateHousingSocietySubsidy(600)).isEqualTo(9_000_000L);
    }

    @Test
    void calculateEstimateComputesRecommendationNetCostAndPayback() {
        SolarPlan plan3 = new SolarPlan();
        plan3.setSizeKw(3);
        plan3.setIndicativePriceInr(new BigDecimal("190000.00"));

        SubsidyCalculatorService.EstimateResult res = service.calculateEstimate(
                2500, null, 40, 3, 7.0, 120, List.of(plan3)
        );

        assertThat(res.recommendedKw()).isEqualTo(3);
        assertThat(res.roofConstrained()).isFalse();
        assertThat(res.centralSubsidyInr()).isEqualTo(78_000L);
        assertThat(res.indicativePriceInr()).isEqualByComparingTo("190000.00");
        assertThat(res.estimatedNetCostInr()).isEqualByComparingTo("112000.00");
        assertThat(res.estimatedMonthlyUnits()).isEqualTo(360);
        assertThat(res.estimatedMonthlySavingsInr()).isEqualTo(2520L);
        assertThat(res.estimatedPaybackYears()).isEqualByComparingTo("3.7");
    }

    @Test
    void calculateEstimateRespectsRoofAreaConstraintAndLeavesUnseededSizesWithoutPrice() {
        SubsidyCalculatorService.EstimateResult res = service.calculateEstimate(
                null, 500, 20, 6, 7.0, 120, List.of()
        );

        assertThat(res.recommendedKw()).isEqualTo(2);
        assertThat(res.roofConstrained()).isTrue();
        assertThat(res.selectedKw()).isEqualTo(6);
        assertThat(res.centralSubsidyInr()).isEqualTo(78_000L);
        assertThat(res.indicativePriceInr()).isNull();
        assertThat(res.estimatedNetCostInr()).isNull();
    }
}
