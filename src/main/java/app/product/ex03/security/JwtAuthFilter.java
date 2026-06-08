package app.product.ex03.security;

import app.product.ex03.repository.AppUserRepository;
import app.product.ex03.repository.UserTokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;

    public JwtAuthFilter(JwtProvider jwtProvider, AppUserRepository appUserRepository, UserTokenRepository userTokenRepository) {
        this.jwtProvider = jwtProvider;
        this.appUserRepository = appUserRepository;
        this.userTokenRepository = userTokenRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = extractTokenFromRequest(request);

            if (StringUtils.hasText(jwt) && jwtProvider.validateToken(jwt)) {
                String username = jwtProvider.getUsernameFromToken(jwt);
                
                var userOpt = appUserRepository.findByUsername(username);
                if (userOpt.isPresent()) {
                    // Check if the token is not revoked
                    var userTokens = userTokenRepository.findByUserId(userOpt.get().getId());
                    boolean tokenIsValid = userTokens.stream()
                            .noneMatch(token -> jwtProvider.validateToken(jwt) && 
                                       !token.getIsRevoked() && 
                                       !token.getIsExpired() &&
                                       token.getExpiresAt().isAfter(LocalDateTime.now()));
                    
                    // If token is not in revoked list, proceed
                    if (!tokenIsValid || userTokens.isEmpty()) {
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(userOpt.get(), null, null);
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Could not set user authentication in security context", e);
        }

        filterChain.doFilter(request, response);
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring("Bearer ".length());
        }
        return null;
    }
}

