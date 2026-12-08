package com.rupiksha.backend.security;

import com.rupiksha.backend.domain.UserStatus;
import com.rupiksha.backend.repository.UserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = auth.substring(7).trim();
            Claims claims = jwtService.parse(token);
            String subject = claims.getSubject();
            @SuppressWarnings("unchecked")
            List<String> roles = claims.get("roles", List.class);

            UUID userId = tryParseUuid(subject);
            if (userId != null) {
                userRepository.findById(userId).ifPresent(user -> {
                    if (user.getStatus() == UserStatus.INACTIVE || user.getStatus() == UserStatus.REJECTED) {
                        log.warn("Blocked request from deactivated or rejected user {}", subject);
                        throw new AccessDeniedException("Account is inactive or rejected");
                    }
                });
            }

            var authorities = roles == null ? List.<SimpleGrantedAuthority>of() :
                    roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
            var principal = new JwtPrincipal(subject, claims.get("username", String.class), roles);
            var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    private UUID tryParseUuid(String val) {
        if (val == null) return null;
        try {
            return UUID.fromString(val.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
