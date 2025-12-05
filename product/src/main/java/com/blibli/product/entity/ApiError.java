package com.blibli.product.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApiError {

    private String code;
    private String message;
    private String path;
    private String traceId;
    private Instant timestamp;
}
