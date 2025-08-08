//package com.wincentive.user_panel.configurations;
//
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//import java.io.IOException;
//import java.util.Set;
//
//@Component
//public class HostValidationFilter extends OncePerRequestFilter {
//
//    private static final Set<String> ALLOWED_HOSTS = Set.of(
//            "benepik.in", "benepik.org", "benepik.co.in",
//            "localhost:8080", "localhost:4200"
//    );
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
//            throws ServletException, IOException {
//
//        String hostHeader = request.getHeader("Host");
//        String originHeader = request.getHeader("Origin");
//
//        System.out.println("Origin: " + originHeader);
//        System.out.println("Host: " + hostHeader);
//
//        // ✅ Exact match only (no contains to avoid spoofing)
//        boolean validHost = hostHeader != null && ALLOWED_HOSTS.contains(hostHeader);
//
//        // ✅ Handle Origin: null only for localhost in dev
//        boolean isLocalhost = hostHeader != null && hostHeader.contains("localhost");
//        boolean validOrigin = originHeader == null ? isLocalhost :
//                ALLOWED_HOSTS.stream().anyMatch(originHeader::contains);
//
//        if (!validHost || !validOrigin) {
//            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden Host/Origin");
//            return;
//        }
//
//        // ✅ Only set CSP here (not CORS)
//        response.setHeader("Content-Security-Policy",
//                "default-src 'self'; " +
//                        "script-src 'self' 'unsafe-inline' https://benepik.in https://benepik.org; " +
//                        "style-src 'self' 'unsafe-inline'; " +
//                        "img-src 'self' data:; " +
//                        "connect-src 'self' https://benepik.in https://benepik.org http://localhost:4200; " +
//                        "frame-ancestors 'none'; " +
//                        "base-uri 'self';");
//
//        filterChain.doFilter(request, response);
//    }
//}
//
