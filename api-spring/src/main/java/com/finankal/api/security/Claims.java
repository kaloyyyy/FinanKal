package com.finankal.api.security;

/** Custom claims Auth0 adds to the access token, under our namespace. */
public final class Claims {
    public static final String NS = "https://finankal/";
    public static final String EMAIL = NS + "email";
    public static final String EMAIL_VERIFIED = NS + "email_verified";
    public static final String NAME = NS + "name";

    private Claims() {}
}
