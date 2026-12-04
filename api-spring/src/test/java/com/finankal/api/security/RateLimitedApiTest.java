package com.finankal.api.security;

import com.finankal.api.finance.FinanceEngineGrpc.FinanceEngineBlockingStub;
import com.finankal.api.finance.FinanceProtos.ResolveUserResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.finankal.api.security.Claims.EMAIL_VERIFIED;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Own class: the limit is a property, so it needs its own application context.
@SpringBootTest(properties = {
        "grpc.client.host=localhost",
        "AUTH0_DOMAIN=login.example.test",
        "AUTH0_AUDIENCE=https://api.example.test",
        "finankal.rate-limit.requests-per-minute=1"})
@AutoConfigureMockMvc
class RateLimitedApiTest {

    @Autowired MockMvc mvc;
    @MockitoBean FinanceEngineBlockingStub stub;

    @Test
    void overLimitGives429() throws Exception {
        when(stub.resolveUser(any())).thenReturn(ResolveUserResponse.newBuilder().setUserId("22222222-2222-2222-2222-222222222222").build());
        when(stub.getProfile(any())).thenReturn(com.finankal.api.finance.FinanceProtos.Profile.getDefaultInstance());
        var token = jwt().jwt(j -> j.subject("auth0|limited").claim(EMAIL_VERIFIED, true));
        mvc.perform(get("/api/me").with(token)).andExpect(status().isOk());
        mvc.perform(get("/api/me").with(token))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.error").value("rate_limited"));
    }
}
