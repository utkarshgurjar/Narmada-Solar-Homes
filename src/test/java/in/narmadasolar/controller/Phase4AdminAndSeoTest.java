package in.narmadasolar.controller;

import in.narmadasolar.model.Enquiry;
import in.narmadasolar.model.EnquiryStatus;
import in.narmadasolar.repository.EnquiryRepository;
import in.narmadasolar.repository.SolarPlanRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class Phase4AdminAndSeoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EnquiryRepository enquiryRepository;

    @Autowired
    private SolarPlanRepository planRepository;

    @Test
    void adminRoutesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/admin/enquiries"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/admin/login"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanManageEnquiriesPlansSettingsAndExportCsv() throws Exception {
        Enquiry e = new Enquiry();
        e.setReferenceNumber("NSH-TEST-9001");
        e.setCustomerName("Anita Sharma");
        e.setMobile("9826090001");
        e.setCityOrVillage("Vidisha");
        e.setDistrict("Vidisha");
        e.setPincode("464001");
        e.setMonthlyBillInr(2200);
        e.setRoofType("RCC Flat Roof");
        e.setConsentGiven(true);
        e = enquiryRepository.save(e);

        mockMvc.perform(get("/admin/enquiries"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("NSH-TEST-9001")));

        mockMvc.perform(post("/admin/enquiries/" + e.getId())
                        .with(csrf())
                        .param("status", "VISIT_SCHEDULED")
                        .param("scheduledVisitDate", "2026-12-22")
                        .param("adminNotes", "Called customer"))
                .andExpect(status().is3xxRedirection());

        Enquiry updated = enquiryRepository.findById(e.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(EnquiryStatus.VISIT_SCHEDULED);
        assertThat(updated.getAdminNotes()).isEqualTo("Called customer");

        mockMvc.perform(get("/admin/enquiries/export"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("NSH-TEST-9001")));

        var plan3 = planRepository.findBySizeKw(3).orElseThrow();
        mockMvc.perform(post("/admin/plans/" + plan3.getId())
                        .with(csrf())
                        .param("nameEn", plan3.getNameEn())
                        .param("nameHi", plan3.getNameHi())
                        .param("indicativePriceInr", "190000.00")
                        .param("approxMonthlyUnits", "360")
                        .param("roofAreaSqm", "30")
                        .param("suitsEn", plan3.getSuitsEn())
                        .param("suitsHi", plan3.getSuitsHi())
                        .param("panelsCost", "105000")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/plans"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("₹1,05,000")));

        mockMvc.perform(post("/admin/settings")
                        .with(csrf())
                        .param("calc.tariff_per_unit", "7.50"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/calculator").param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("7.5")));
    }

    @Test
    void seoSitemapAndRobotsWork() throws Exception {
        mockMvc.perform(get("/robots.txt"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Disallow: /admin/")));

        mockMvc.perform(get("/sitemap.xml"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/plans")))
                .andExpect(content().string(containsString("/calculator")));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanManageFaqsAndGalleryAndHindiPagesRender() throws Exception {
        mockMvc.perform(post("/admin/faqs")
                        .with(csrf())
                        .param("questionEn", "Test FAQ Question?")
                        .param("questionHi", "परीक्षण प्रश्न?")
                        .param("answerEn", "Test FAQ Answer.")
                        .param("answerHi", "परीक्षण उत्तर।")
                        .param("category", "GENERAL")
                        .param("displayOrder", "99")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/eligibility"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Test FAQ Question?")));

        mockMvc.perform(post("/admin/gallery")
                        .with(csrf())
                        .param("titleEn", "Test Rooftop Array")
                        .param("titleHi", "परीक्षण छत सेटअप")
                        .param("captionEn", "Ganjbasoda sample layout")
                        .param("captionHi", "गंजबासौदा उदाहरण लेआउट")
                        .param("locationDistrict", "Vidisha")
                        .param("systemKw", "3")
                        .param("imageUrl", "/images/gallery-rcc.svg")
                        .param("displayOrder", "99")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Test Rooftop Array")));

        mockMvc.perform(get("/calculator").param("lang", "hi"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("सोलर सब्सिडी")));

        mockMvc.perform(get("/enquiry").param("lang", "hi"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("मुफ्त साइट विज़िट")));
    }
}
