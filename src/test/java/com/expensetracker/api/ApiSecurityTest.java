package com.expensetracker.api;

import com.expensetracker.model.FinancialRecord;
import com.expensetracker.repository.FinancialRecordRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FinancialRecordRepository recordRepository;

    private Long firstRecordIdOf(String clientName) {
        return recordRepository.findAll().stream()
                .filter(r -> r.getClient().getName().equals(clientName))
                .map(FinancialRecord::getId)
                .min(Long::compare)
                .orElseThrow();
    }

    private String expenseJson(String amount, String category) {
        return """
                {"type": "EXPENSE", "amount": "%s", "date": "%s", "category": "%s"}
                """.formatted(amount, LocalDate.now(), category);
    }

    @Test
    void withoutLogin_apiReturns401() throws Exception {
        mockMvc.perform(get("/api/report"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPassword_apiReturns401() throws Exception {
        mockMvc.perform(get("/api/report").with(httpBasic("ona", "blogas")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ona_seesOwnReport_andNoSessionIsCreated() throws Exception {
        mockMvc.perform(get("/api/report").with(httpBasic("ona", "ona123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balanceCents").value(83000))
                .andExpect(header().doesNotExist("Set-Cookie"));

        mockMvc.perform(get("/api/report"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ona_cannotReadChangeOrDeleteRecordOfPetrasFamily() throws Exception {
        Long petrasRecord = firstRecordIdOf("Petraičių šeima");

        mockMvc.perform(get("/api/records/" + petrasRecord).with(httpBasic("ona", "ona123")))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/records/" + petrasRecord).with(httpBasic("ona", "ona123"))
                        .contentType(MediaType.APPLICATION_JSON).content(expenseJson("1", "FOOD")))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/records/" + petrasRecord).with(httpBasic("ona", "ona123")))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/records/" + petrasRecord).with(httpBasic("petras", "petras123")))
                .andExpect(status().isOk());
    }

    @Test
    void member_cannotSetLimit_butOwnerCan() throws Exception {
        String body = """
                {"category": "FOOD", "limit": "300"}
                """;

        mockMvc.perform(put("/api/limits").with(httpBasic("jonas", "jonas123"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/limits").with(httpBasic("ona", "ona123"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.limitCents").value(30000));
    }

    @Test
    void member_cannotDeleteRecord() throws Exception {
        Long onaRecord = firstRecordIdOf("Onaičių šeima");

        mockMvc.perform(delete("/api/records/" + onaRecord).with(httpBasic("jonas", "jonas123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void strictModeOfOnaFamily_rejectsOverLimitExpense_petrasFamilyStillAccepts() throws Exception {
        mockMvc.perform(put("/api/settings").with(httpBasic("ona", "ona123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"warningThresholdPercent": 80, "strictMode": true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.strictMode").value(true));

        mockMvc.perform(post("/api/records").with(httpBasic("ona", "ona123"))
                        .contentType(MediaType.APPLICATION_JSON).content(expenseJson("50", "FOOD")))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/records").with(httpBasic("petras", "petras123"))
                        .contentType(MediaType.APPLICATION_JSON).content(expenseJson("10", "TRANSPORT")))
                .andExpect(status().isCreated());
    }

    @Test
    void negativeAmount_returns400_withMessage() throws Exception {
        mockMvc.perform(post("/api/records").with(httpBasic("ona", "ona123"))
                        .contentType(MediaType.APPLICATION_JSON).content(expenseJson("-20", "FOOD")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Suma turi būti didesnė už 0."));
    }
}
