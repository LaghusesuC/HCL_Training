package com.hcl.day34.dto;

import java.math.BigDecimal;

// Fixed Issue #1: Response DTO instead of returning JPA entity
public record ProductResponse(Long id, String name, BigDecimal price) {}
