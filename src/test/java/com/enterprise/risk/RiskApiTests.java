package com.enterprise.risk;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class RiskApiTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private ResultActions postTransaction(String amount) throws Exception {
        return mvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content("""
                {"customerId": 1, "amount": %s, "transactionType": "TRANSFER"}
                """.formatted(amount)));
    }

    private int idOf(ResultActions result) throws Exception {
        return ((Number) JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.id")).intValue();
    }

    @Test
    void highValueTransactionIsFlaggedAndRaisesAnAlert() throws Exception {
        ResultActions result = postTransaction("15000")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("FLAGGED"));
        int id = idOf(result);
        mvc.perform(get("/fraud/alerts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].transactionId", hasItem(id)));
    }

    @Test
    void ordinaryTransactionIsCompletedWithoutAnAlert() throws Exception {
        ResultActions result = postTransaction("250.75")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
        int id = idOf(result);
        mvc.perform(get("/fraud/alerts")).andExpect(jsonPath("$[*].transactionId", not(hasItem(id))));
    }

    @Test
    void invalidTransactionIsRejected() throws Exception {
        mvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content("""
                        {"amount": -5}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").exists())
                .andExpect(jsonPath("$.errors.customerId").exists())
                .andExpect(jsonPath("$.errors.transactionType").exists());
    }

    @Test
    void riskAnalysisUsesTheHighValueRuleWhenNoScriptIsInstalled() throws Exception {
        mvc.perform(get("/risk/analyze/15000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.source").value("rules"));
        mvc.perform(get("/risk/analyze/500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskLevel").value("LOW"));
        mvc.perform(get("/risk/analyze/-1")).andExpect(status().isBadRequest());
    }

    @Test
    void complianceReportIsStored() throws Exception {
        mvc.perform(post("/compliance/report").contentType(MediaType.TEXT_PLAIN).content("Monthly AML review"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportType").value("AML REPORT"))
                .andExpect(jsonPath("$.details").value("Monthly AML review"));
    }

    @Test
    void riskAnalysisRejectsOverPreciseAndHugeAmounts() throws Exception {
        mvc.perform(get("/risk/analyze/10000.001")).andExpect(status().isBadRequest());
        // 1E400 would expand to 401 digits; a larger exponent could exhaust memory.
        mvc.perform(get("/risk/analyze/1E400")).andExpect(status().isBadRequest());
        mvc.perform(get("/risk/analyze/10000.00")).andExpect(status().isOk());
    }

    @Test
    void transactionAmountsFinerThanACentAreRejectedWithoutAnAlert() throws Exception {
        postTransaction("10000.001")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").exists());
    }

    @Test
    void createRequestsCannotOverwriteAnExistingTransaction() throws Exception {
        int id = idOf(postTransaction("120.00").andExpect(status().isCreated()));
        ResultActions second = mvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content("""
                {"id": %d, "customerId": 2, "amount": 99999, "transactionType": "TRANSFER"}
                """.formatted(id))).andExpect(status().isCreated());
        org.assertj.core.api.Assertions.assertThat(idOf(second)).isNotEqualTo(id);
        mvc.perform(get("/transactions"))
                .andExpect(jsonPath("$[?(@.id == %d)].amount".formatted(id), hasItem(120.0)));
    }

    @Test
    void overlongComplianceReportIsRejected() throws Exception {
        mvc.perform(post("/compliance/report").contentType(MediaType.TEXT_PLAIN).content("x".repeat(256)))
                .andExpect(status().isBadRequest());
    }
}

