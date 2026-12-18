package in.narmadasolar.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class Phase3ControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getTrackAndEnquiryPagesRenderCleanly() throws Exception {
        mockMvc.perform(get("/enquiry"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Get Your Free Site Visit")));

        mockMvc.perform(get("/track"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Track Your Enquiry")));
    }

    @Test
    void calculatorRendersEstimateForParams() throws Exception {
        mockMvc.perform(get("/calculator")
                        .param("bill", "2500")
                        .param("roof", "40")
                        .param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("₹78,000")))
                .andExpect(content().string(containsString("₹1,12,000")));
    }

    @Test
    void enquirySubmitGeneratesReferenceAndTrackFindsIt() throws Exception {
        long loadedAt = System.currentTimeMillis() - 5000L;

        MvcResult postResult = mockMvc.perform(post("/enquiry")
                        .with(csrf())
                        .param("customerName", "Ramesh Verma")
                        .param("mobile", "+91 98260 12345")
                        .param("cityOrVillage", "Ganjbasoda")
                        .param("district", "Vidisha")
                        .param("pincode", "464221")
                        .param("monthlyBillInr", "2400")
                        .param("roofType", "RCC Flat Roof")
                        .param("consentGiven", "true")
                        .param("formLoadedAt", String.valueOf(loadedAt))
                        .header("X-Forwarded-For", "10.10.10.1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/enquiry"))
                .andExpect(flash().attributeExists("submittedRef"))
                .andReturn();

        String ref = (String) postResult.getFlashMap().get("submittedRef");
        assertThat(ref).startsWith("NSH-");

        mockMvc.perform(post("/track")
                        .with(csrf())
                        .param("ref", ref)
                        .param("mobile", "9826012345")
                        .header("X-Forwarded-For", "10.10.10.2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(ref)))
                .andExpect(content().string(containsString("Ramesh Verma")));

        mockMvc.perform(post("/track")
                        .with(csrf())
                        .param("ref", ref)
                        .param("mobile", "9999999999")
                        .header("X-Forwarded-For", "10.10.10.3"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No matching enquiry found")));
    }

    @Test
    void enquiryRejectsHoneypotAndInvalidMobile() throws Exception {
        long loadedAt = System.currentTimeMillis() - 5000L;

        mockMvc.perform(post("/enquiry")
                        .with(csrf())
                        .param("customerName", "Bot User")
                        .param("mobile", "9826012345")
                        .param("cityOrVillage", "Bhopal")
                        .param("district", "Bhopal")
                        .param("pincode", "462001")
                        .param("roofType", "RCC Flat Roof")
                        .param("consentGiven", "true")
                        .param("website", "http://spam.example")
                        .param("formLoadedAt", String.valueOf(loadedAt))
                        .header("X-Forwarded-For", "10.10.10.4"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Submission could not be verified")));

        mockMvc.perform(post("/enquiry")
                        .with(csrf())
                        .param("customerName", "Bad Mobile")
                        .param("mobile", "12345")
                        .param("cityOrVillage", "Bhopal")
                        .param("district", "Bhopal")
                        .param("pincode", "462001")
                        .param("roofType", "RCC Flat Roof")
                        .param("consentGiven", "true")
                        .param("formLoadedAt", String.valueOf(loadedAt))
                        .header("X-Forwarded-For", "10.10.10.5"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("enquiryForm", "mobile"));
    }
}
