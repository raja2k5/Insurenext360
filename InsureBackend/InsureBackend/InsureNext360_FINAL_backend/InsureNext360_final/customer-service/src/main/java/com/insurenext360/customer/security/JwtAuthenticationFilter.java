package com.insurenext360.customer.security;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.security.Key;
import java.util.Base64;
import java.util.List;
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Value("${jwt.secret}")
    private String secret;
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(getSigningKey())
                        .build()
                        .parseClaimsJws(token)
                        .getBody();
                String username = claims.getSubject();
                String role     = claims.get("role", String.class);
                Long userId = null;
                Object userIdClaim = claims.get("userId");
                if (userIdClaim instanceof Number) {
                    userId = ((Number) userIdClaim).longValue();
                } else if (userIdClaim instanceof String) {
                    try { userId = Long.parseLong((String) userIdClaim); } catch (NumberFormatException ignored) {}
                }
                if (userId == null) {
                    String headerUserId = request.getHeader("X-User-Id");
                    if (headerUserId != null && !headerUserId.isBlank()) {
                        try { userId = Long.parseLong(headerUserId); } catch (NumberFormatException ignored) {}
                    }
                }
                if (username != null &&
                        SecurityContextHolder.getContext().getAuthentication() == null) {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    username,
                                    userId,   
                                    List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            } catch (Exception e) {
                logger.error("JWT error in customer-service: " + e.getMessage());
            }
        }
        chain.doFilter(request, response);
    }
}
