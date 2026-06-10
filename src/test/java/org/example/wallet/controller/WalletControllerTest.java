package org.example.wallet.controller;

import org.example.wallet.entity.Wallet;
import org.example.wallet.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WalletControllerTest {

    private static final UUID WALLET_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID MISSING_WALLET_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final String INITIAL_BALANCE = "1000.00";
    private static final String DEPOSIT = "DEPOSIT";
    private static final String WITHDRAW = "WITHDRAW";

    private final MockMvc mockMvc;
    private final WalletRepository walletRepository;

    @Autowired
    WalletControllerTest(MockMvc mockMvc, WalletRepository walletRepository) {
        this.mockMvc = mockMvc;
        this.walletRepository = walletRepository;
    }

    @BeforeEach
    void setUp() {
        walletRepository.deleteAll();
        walletRepository.save(new Wallet(WALLET_ID, new BigDecimal(INITIAL_BALANCE)));
    }

    // OK

    @Test
    void wallet_OK() throws Exception {
        mockMvc.perform(get("/api/v1/wallets/{walletId}", WALLET_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(WALLET_ID.toString()))
                .andExpect(jsonPath("$.balance").value(1000.00));
    }

    @Test
    void deposit_OK() throws Exception {
        performWalletOperation(DEPOSIT, "100")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(WALLET_ID.toString()))
                .andExpect(jsonPath("$.balance").value(1100));
    }

    @Test
    void withdraw_OK() throws Exception {
        performWalletOperation(WITHDRAW, "100")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(900.00));
    }

    // BAD REQUEST

    @Test
    void withdraw_BAD_REQUEST() throws Exception {
        mockMvc.perform(walletPost("foo bar"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(this::expectCompactErrorResponse);
    }

    @Test
    void deposit_BAD_REQUEST() throws Exception {
        performWalletOperation(DEPOSIT, "-1")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    // NOT FOUND

    @Test
    void wallet_NOT_FOUND() throws Exception {
        mockMvc.perform(get("/api/v1/wallets/{walletId}", MISSING_WALLET_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("WALLET_NOT_FOUND"))
                .andExpect(jsonPath("$.message", containsString(MISSING_WALLET_ID.toString())))
                .andExpect(this::expectCompactErrorResponse);
    }

    // CONFLICT

    @Test
    void withdraw_CONFLICT_insufficientFunds() throws Exception {
        performWalletOperation(WITHDRAW, "9999999")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_FUNDS"))
                .andExpect(this::expectCompactErrorResponse);
    }

    private ResultActions performWalletOperation(String operationType, String amount) throws Exception {
        return mockMvc.perform(walletPost(operationJson(operationType, amount)));
    }

    private MockHttpServletRequestBuilder walletPost(String body) {
        return post("/api/v1/wallet")
                .contentType(APPLICATION_JSON)
                .content(body);
    }

    private String operationJson(String operationType, String amount) {
        return """
                {
                  "walletId": "%s",
                  "operationType": "%s",
                  "amount": %s
                }
                """.formatted(WALLET_ID, operationType, amount);
    }

    private void expectCompactErrorResponse(MvcResult result) throws Exception {
        jsonPath("$.path").doesNotExist().match(result);
        jsonPath("$.error").doesNotExist().match(result);
        jsonPath("$.timestamp").doesNotExist().match(result);
    }
}
