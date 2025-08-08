//package com.wincentive.user_panel.configurations;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.servlet.config.annotation.CorsRegistry;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//
//@Configuration
//public class WebConfig {
//
//    private static final String[] ALLOWED_ORIGINS = {
//            "https://benepik.in", "https://benepik.org", "https://benepik.co.in",
//            "http://localhost:4200", "http://localhost:8080"
//    };
//
//    @Bean
//    public WebMvcConfigurer corsConfigurer() {
//        return new WebMvcConfigurer() {
//            @Override
//            public void addCorsMappings(CorsRegistry registry) {
//                registry.addMapping("/**")
//                        .allowedOrigins(ALLOWED_ORIGINS)
//                        .allowedMethods("GET", "POST")
//                        .allowedHeaders("*")
//                        .exposedHeaders("Content-Security-Policy")
//                        .allowCredentials(true);
//            }
//        };
//    }
//}
