package com.finankal.api.dto;

import java.util.UUID;

public record ProfileDto(UUID userId, String name, String email, String statementName) {}
