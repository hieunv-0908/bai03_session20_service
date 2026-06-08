package app.product.ex03.service;

import app.product.ex03.dto.LoginRequest;
import app.product.ex03.dto.LoginResponse;
import app.product.ex03.dto.RefreshTokenRequest;
import app.product.ex03.entity.AppUser;
import app.product.ex03.entity.UserToken;
import app.product.ex03.repository.AppUserRepository;
import app.product.ex03.repository.UserTokenRepository;
import app.product.ex03.security.JwtProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AppUserRepository appUserRepository, UserTokenRepository userTokenRepository,
                      JwtProvider jwtProvider, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.userTokenRepository = userTokenRepository;
        this.jwtProvider = jwtProvider;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String accessToken = jwtProvider.generateAccessToken(user.getUsername());
        String refreshToken = jwtProvider.generateRefreshToken(user.getUsername());

        // Save refresh token to database
        LocalDateTime now = LocalDateTime.now();
        UserToken userToken = UserToken.builder()
                .refreshToken(refreshToken)
                .isRevoked(false)
                .isExpired(false)
                .createdAt(now)
                .expiresAt(now.plusSeconds(jwtProvider.getRefreshTokenExpiration() / 1000))
                .user(user)
                .build();
        userTokenRepository.save(userToken);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtProvider.getAccessTokenExpiration() / 1000)
                .build();
    }

    @Transactional
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        UserToken userToken = userTokenRepository.findByRefreshToken(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (userToken.getIsRevoked()) {
            throw new RuntimeException("Refresh token has been revoked");
        }

        if (userToken.getIsExpired() || userToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            userToken.setIsExpired(true);
            userTokenRepository.save(userToken);
            throw new RuntimeException("Refresh token has expired");
        }

        String newAccessToken = jwtProvider.generateAccessToken(userToken.getUser().getUsername());

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .tokenType("Bearer")
                .expiresIn(jwtProvider.getAccessTokenExpiration() / 1000)
                .build();
    }

    @Transactional
    public void logout(Long userId) {
        var userTokens = userTokenRepository.findByUserId(userId);
        userTokens.forEach(token -> {
            token.setIsRevoked(true);
            userTokenRepository.save(token);
        });
    }
}

