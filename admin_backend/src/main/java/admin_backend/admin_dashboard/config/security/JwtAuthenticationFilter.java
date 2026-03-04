package admin_backend.admin_dashboard.config.security;

import admin_backend.admin_dashboard.config.security.domain.SecurityProfileEntity;
import admin_backend.admin_dashboard.config.security.repository.SecurityProfileRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final SecurityProfileRepository securityProfileRepository;

    public JwtAuthenticationFilter(JwtUtils jwtUtils, SecurityProfileRepository securityProfileRepository) {
        this.jwtUtils = jwtUtils;
        this.securityProfileRepository = securityProfileRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        try {
            final String authHeader = request.getHeader("Authorization");
            String email = null;
            String uid = null;
            String token = null;

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
                email = jwtUtils.extractEmail(token);
                uid = jwtUtils.extractUid(token);
            }

            if (email != null && uid != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // If authorized, validate token cryptographic signature & expiration first
                if (jwtUtils.validateToken(token)) {

                    // Query the database to ensure this user has actual Admin privileges
                    Optional<SecurityProfileEntity> profileOpt = securityProfileRepository.findById(uid);

                    if (profileOpt.isEmpty()) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.getWriter().write(
                                "{\"error\": \"Unauthorized: Profile not found.\"}");
                        return;
                    }

                    SecurityProfileEntity profile = profileOpt.get();
                    boolean isAdmin = (profile.getUserType() != null && profile.getUserType().equalsIgnoreCase("ADMIN"))
                            ||
                            (profile.getRoles() != null && profile.getRoles().contains("ADMIN"));

                    if (!isAdmin) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.getWriter().write(
                                "{\"error\": \"Unauthorized: User does not possess Admin privileges.\"}");
                        return;
                    }

                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            email, null, Collections.emptyList());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Spring Security Context will now recognize the user as authenticated for this
                    // stateless request
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

            filterChain.doFilter(request, response);

        } catch (Exception e) {
            System.err.println("Error in JwtAuthenticationFilter: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Invalid or expired token.\"}");
            return;
        }
    }
}
