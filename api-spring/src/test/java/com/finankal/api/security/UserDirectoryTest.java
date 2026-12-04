package com.finankal.api.security;

import com.finankal.api.finance.FinanceEngineGrpc.FinanceEngineBlockingStub;
import com.finankal.api.finance.FinanceProtos.ResolveUserRequest;
import com.finankal.api.finance.FinanceProtos.ResolveUserResponse;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserDirectoryTest {

    /** A clock the test can move. */
    static class MovableClock extends Clock {
        Instant now = Instant.parse("2026-12-04T00:00:00Z");
        public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(java.time.ZoneId zone) { return this; }
        public Instant instant() { return now; }
    }

    @Test
    void cachesFiveMinutes() {
        UUID id = UUID.randomUUID();
        FinanceEngineBlockingStub stub = mock(FinanceEngineBlockingStub.class);
        when(stub.resolveUser(any(ResolveUserRequest.class)))
                .thenReturn(ResolveUserResponse.newBuilder().setUserId(id.toString()).build());
        MovableClock clock = new MovableClock();
        UserDirectory directory = new UserDirectory(stub, clock);

        assertEquals(id, directory.resolve("auth0|a", "a@example.com", "A"));
        assertEquals(id, directory.resolve("auth0|a", "a@example.com", "A"));
        verify(stub, times(1)).resolveUser(any(ResolveUserRequest.class));

        clock.now = clock.now.plus(Duration.ofMinutes(5)).plusSeconds(1);
        directory.resolve("auth0|a", "a@example.com", "A");
        verify(stub, times(2)).resolveUser(any(ResolveUserRequest.class));

        directory.evict("auth0|a");
        directory.resolve("auth0|a", "a@example.com", "A");
        verify(stub, times(3)).resolveUser(any(ResolveUserRequest.class));
    }
}
