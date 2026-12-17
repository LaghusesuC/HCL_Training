package com.hcl.day26.controller;

import com.hcl.day26.config.AppInfoProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InfoController {

    private final AppInfoProperties appInfo;

    public InfoController(AppInfoProperties appInfo) {
        this.appInfo = appInfo;
    }

    @GetMapping("/api/info")
    public AppInfoProperties getInfo() {
        return appInfo;
    }
}
