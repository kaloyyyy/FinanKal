package com.finankal.api.security;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** After the token is verified: refuses unverified or disabled users, else exposes our user id as a request attribute. */
public class UserFilter extends OncePerRequestFilter {

    public static final String USER_ID = "finankal.userId";

    private static final Logger logger = LoggerFactory.getLogger(UserFilter.class);

    private final UserDirectory users;

    public UserFilter(UserDirectory users) {
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken token)) {
            chain.doFilter(request, response); // no token: the authorization filter answers 401
            return;
        }
        var jwt = token.getToken();
        String subject = jwt.getSubject();
        if (!Boolean.TRUE.equals(jwt.getClaimAsBoolean(Claims.EMAIL_VERIFIED))) {
            logger.warn("Refused unverified email for subject {}", subject);
            reject(response, 403, "email_not_verified", "Verify your email address, then sign in again.");
            return;
        }
        try {
            request.setAttribute(USER_ID, users.resolve(subject, jwt.getClaimAsString(Claims.EMAIL), jwt.getClaimAsString(Claims.NAME)));
        } catch (StatusRuntimeException e) {
            if (e.getStatus().getCode() == Status.Code.PERMISSION_DENIED) {
                logger.warn("Refused disabled account for subject {}", subject);
                reject(response, 403, "account_disabled", "This account is disabled.");
                return;
            }
            logger.error("Could not resolve user for subject {}: {}", subject, e.getStatus());
            reject(response, 500, "Internal Server Error", "Something went wrong.");
            return;
        }
        chain.doFilter(request, response);
    }

    private static void reject(HttpServletResponse response, int status, String error, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"status\":" + status + ",\"error\":\"" + error + "\",\"message\":\"" + message + "\"}");
    }
}
