package in.narmadasolar;

import in.narmadasolar.model.SolarPlan;
import in.narmadasolar.repository.FaqRepository;
import in.narmadasolar.repository.SolarPlanRepository;
import in.narmadasolar.service.SiteSettingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class NarmadaSolarApplicationTests {

    @Autowired
    private SolarPlanRepository planRepository;

    @Autowired
    private FaqRepository faqRepository;

    @Autowired
    private SiteSettingService siteSettingService;

    @Test
    void flywaySeedsFiveSamplePlansAndSettings() {
        List<SolarPlan> plans = planRepository.findByActiveTrueOrderByDisplayOrderAscSizeKwAsc();
        assertThat(plans).hasSize(5);
        assertThat(plans.get(0).getIndicativePriceInr()).isEqualByComparingTo("65000.00");
        assertThat(plans.get(1).getIndicativePriceInr()).isEqualByComparingTo("130000.00");
        assertThat(plans.get(2).getIndicativePriceInr()).isEqualByComparingTo("190000.00");
        assertThat(plans.get(3).getIndicativePriceInr()).isEqualByComparingTo("250000.00");
        assertThat(plans.get(4).getIndicativePriceInr()).isEqualByComparingTo("310000.00");

        assertThat(siteSettingService.getUnitsPerKwMonth()).isEqualTo(120);
        assertThat(faqRepository.findByActiveTrueOrderByDisplayOrderAscIdAsc()).hasSizeGreaterThanOrEqualTo(5);
    }
}
