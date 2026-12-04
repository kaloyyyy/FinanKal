package com.finankal.api.security;

import com.finankal.api.finance.FinanceEngineGrpc.FinanceEngineBlockingStub;
import com.finankal.api.finance.FinanceProtos.GetUserAccountsRequest;
import com.finankal.api.finance.FinanceProtos.GetUserAccountsResponse;
import com.finankal.api.finance.FinanceProtos.ResolveUserResponse;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.UUID;

import static com.finankal.api.security.Claims.EMAIL;
import static com.finankal.api.security.Claims.EMAIL_VERIFIED;
import static com.finankal.api.security.Claims.NAME;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "grpc.client.host=localhost",
        "AUTH0_DOMAIN=login.example.test",
        "AUTH0_AUDIENCE=https://api.example.test"})
@AutoConfigureMockMvc
class ApiSecurityTest {

    private static final String SUBJECT = "auth0|tester";
    private static final UUID U = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Autowired MockMvc mvc;
    @Autowired UserDirectory directory;
    @MockitoBean FinanceEngineBlockingStub stub;

    @BeforeEach
    void resolvesToU() {
        directory.evict(SUBJECT);
        when(stub.resolveUser(any())).thenReturn(ResolveUserResponse.newBuilder().setUserId(U.toString()).build());
    }

    private static RequestPostProcessor token(boolean verified) {
        return jwt().jwt(j -> j.subject(SUBJECT).claim(EMAIL, "t@example.com").claim(NAME, "Tester").claim(EMAIL_VERIFIED, verified));
    }

    @Test
    void noTokenGives401() throws Exception {
        mvc.perform(get("/api/me/accounts")).andExpect(status().isUnauthorized());
    }

    @Test
    void unverifiedEmailGives403() throws Exception {
        mvc.perform(get("/api/me/accounts").with(token(false)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("email_not_verified"));
        verifyNoInteractions(stub);
    }

    @Test
    void unverifiedImportGives403BeforeParsing() throws Exception {
        mvc.perform(multipart("/api/bank-statements/import")
                        .file(new MockMultipartFile("files", "a.pdf", "application/pdf", "not a pdf".getBytes()))
                        .with(token(false)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("email_not_verified"));
        verifyNoInteractions(stub);
    }

    @Test
    void disabledUserGives403() throws Exception {
        when(stub.resolveUser(any())).thenThrow(new StatusRuntimeException(Status.PERMISSION_DENIED));
        mvc.perform(get("/api/me/accounts").with(token(true)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("account_disabled"));
    }

    @Test
    void userIdComesFromToken() throws Exception {
        when(stub.getUserAccounts(any())).thenReturn(GetUserAccountsResponse.getDefaultInstance());
        UUID other = UUID.randomUUID();
        mvc.perform(get("/api/me/accounts").param("userId", other.toString()).with(token(true)))
                .andExpect(status().isOk());
        ArgumentCaptor<GetUserAccountsRequest> sent = ArgumentCaptor.forClass(GetUserAccountsRequest.class);
        verify(stub).getUserAccounts(sent.capture());
        assertEquals(U.toString(), sent.getValue().getUserId());
    }

    @Test
    void meReturnsUserId() throws Exception {
        mvc.perform(get("/api/me").with(token(true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(U.toString()));
    }

    @Test
    void otherUsersIdGives404() throws Exception {
        when(stub.getBalance(any())).thenThrow(new StatusRuntimeException(Status.NOT_FOUND.withDescription("account abc")));
        mvc.perform(get("/api/accounts/{id}/balance", UUID.randomUUID()).with(token(true)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Not found"));
    }

    @Test
    void unexpectedErrorHidesMessage() throws Exception {
        when(stub.getUserAccounts(any())).thenThrow(new RuntimeException("secret detail"));
        String body = mvc.perform(get("/api/me/accounts").with(token(true)))
                .andExpect(status().isInternalServerError())
                .andReturn().getResponse().getContentAsString();
        assertFalse(body.contains("secret detail"));
    }

    @Test
    void healthIsOpen() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }
}
