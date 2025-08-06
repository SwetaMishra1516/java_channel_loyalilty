package com.wincentive.user_panel.controllers;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "*")
@RestController
public class HealthCheck {
    @GetMapping("channelLoyality/healthcheck")
    public String healthCheck() {
        return "I'm healthy project \uD83C\uDF89 \uD83C\uDF8A \uD83E\uDD73 ";
    }
}