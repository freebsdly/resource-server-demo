package com.example.resourceserverdemo.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class DemoApi implements DemoApiDoc
{
    @GetMapping
    @Override
    public String queryDemoList()
    {
        return "1,2,3";
    }
}
