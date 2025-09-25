package com.example.resourceserverdemo.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Demo Api")
public interface DemoApiDoc
{

    @Operation(summary = "Query demo list")
    public String queryDemoList();
}
