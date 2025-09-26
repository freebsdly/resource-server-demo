package com.example.resourceserverdemo.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "JWK Token Api")
public interface JwkTokenApiDoc
{
    @Operation(summary = "Generate JWK Token")
    ApiBody<String> generateJwkToken() throws Exception;

    @Operation(summary = "Get JWK Set")
    String getJwkSet();
}
