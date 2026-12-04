package com.finankal.api.security;

import com.finankal.api.finance.FinanceEngineGrpc;
import com.finankal.api.finance.FinanceProtos;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Turns a token subject into our user id through the engine, remembering the answer for 5 minutes. */
@Component
public class UserDirectory {

    private static final Duration TTL = Duration.ofMinutes(5);

    private record Entry(UUID userId, Instant expires) {}

    private final FinanceEngineGrpc.FinanceEngineBlockingStub stub;
    private final Clock clock;
    // shortcut: entries never evicted, grows by one per user seen; prune or use Caffeine when users reach thousands
    private final Map<String, Entry> cache = new ConcurrentHashMap<>();

    public UserDirectory(FinanceEngineGrpc.FinanceEngineBlockingStub stub, Clock clock) {
        this.stub = stub;
        this.clock = clock;
    }

    /** A PERMISSION_DENIED (disabled user) from the engine propagates and is not cached. */
    public UUID resolve(String subject, String email, String name) {
        Entry hit = cache.get(subject);
        if (hit != null && clock.instant().isBefore(hit.expires())) {
            return hit.userId();
        }
        var response = stub.resolveUser(FinanceProtos.ResolveUserRequest.newBuilder()
                .setAuthSubject(subject)
                .setEmail(email == null ? "" : email)
                .setName(name == null ? "" : name)
                .build());
        UUID userId = UUID.fromString(response.getUserId());
        cache.put(subject, new Entry(userId, clock.instant().plus(TTL)));
        return userId;
    }

    public void evict(String subject) {
        cache.remove(subject);
    }
}
