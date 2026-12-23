package in.narmadasolar.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PublicPagesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void allPhase2PagesRenderSuccessfully() throws Exception {
        for (String path : new String[]{"/", "/plans", "/how-it-works", "/eligibility", "/about", "/contact", "/privacy"}) {
            mockMvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Subsidy rules last checked: December 2026")))
                    .andExpect(content().string(containsString("Aditya Pratap Singh Gurjar (Kirwaya)")))
                    .andExpect(content().string(containsString("+91 95214 08939")))
                    .andExpect(content().string(containsString("https://wa.me/919521408939")));
        }
    }

    @Test
    void hindiLanguageToggleRendersHindiText() throws Exception {
        mockMvc.perform(get("/").param("lang", "hi"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("नर्मदा सोलर होम्स")))
                .andExpect(content().string(containsString("दिसंबर 2026")));
    }

    @Test
    void pwaManifestAndIconsAreServed() throws Exception {
        mockMvc.perform(get("/manifest.json"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/images/icon-192.png")))
                .andExpect(content().string(containsString("/images/icon-512.png")));

        mockMvc.perform(get("/images/icon-192.png"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/images/icon-512.png"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/.well-known/assetlinks.json"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("com.onrender.narmada_solar_homes_4.twa")))
                .andExpect(content().string(containsString("B0:22:56:68:")));
    }
}
