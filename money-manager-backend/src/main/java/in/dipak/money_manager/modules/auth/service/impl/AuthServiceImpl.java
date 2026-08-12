package in.dipak.money_manager.modules.auth.service.impl;

import in.dipak.money_manager.common.exception.*;
import in.dipak.money_manager.common.mail.EmailService;
import in.dipak.money_manager.modules.auth.dto.request.LoginRequest;
import in.dipak.money_manager.modules.auth.dto.request.RegisterRequest;
import in.dipak.money_manager.modules.auth.dto.request.ResendActivationRequest;
import in.dipak.money_manager.modules.auth.dto.response.AuthStatusResponse;
import in.dipak.money_manager.modules.auth.dto.response.JwtAuthResponse;
import in.dipak.money_manager.modules.auth.dto.response.RegisterResponse;
import in.dipak.money_manager.modules.auth.entity.ActivationToken;
import in.dipak.money_manager.modules.auth.repository.ActivationTokenRepository;
import in.dipak.money_manager.modules.auth.service.AuthService;
import in.dipak.money_manager.modules.user.entity.User;
import in.dipak.money_manager.modules.user.enums.RoleType;
import in.dipak.money_manager.modules.user.repository.UserRepository;
import in.dipak.money_manager.security.CustomUserDetails;
import in.dipak.money_manager.security.jwt.JwtProperties;
import in.dipak.money_manager.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final long ACTIVATION_TOKEN_VALIDITY_HOURS = 24;

    private final UserRepository userRepository;
    private final ActivationTokenRepository activationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final EmailService emailService;

    // ---------------------------------------------------------------
    // REGISTER
    // ---------------------------------------------------------------
    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(RoleType.ROLE_USER)
                .enabled(false)
                .build();

        User savedUser = userRepository.save(user);

        issueActivationToken(savedUser);

        log.info("New user registered (pending activation): {}", savedUser.getEmail());

        return RegisterResponse.builder()
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .message("Registration successful. Please check your email to activate your account.")
                .build();
    }

    // ---------------------------------------------------------------
    // ACTIVATE
    // ---------------------------------------------------------------
    @Override
    @Transactional
    public void activateAccount(String token) {
        ActivationToken activationToken = activationTokenRepository.findByToken(token)
                .orElseThrow(() -> new InvalidTokenException("Activation link is invalid"));

        if (activationToken.isUsed()) {
            throw new InvalidTokenException("This activation link has already been used");
        }

        if (activationToken.isExpired()) {
            throw new TokenExpiredException("This activation link has expired. Please request a new one.");
        }

        User user = activationToken.getUser();
        user.setEnabled(true);
        userRepository.save(user);

        activationToken.setUsed(true);
        activationTokenRepository.save(activationToken);

        log.info("Account activated: {}", user.getEmail());
    }

    // ---------------------------------------------------------------
    // RESEND ACTIVATION
    // ---------------------------------------------------------------
    @Override
    @Transactional
    public void resendActivation(ResendActivationRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> ResourceNotFoundException.of("User", "email", request.getEmail()));

        if (user.isEnabled()) {
            throw new DuplicateResourceException("This account is already activated");
        }

        // invalidate any previous token, then issue a fresh one
        activationTokenRepository.deleteByUser_Id(user.getId());
        issueActivationToken(user);
    }

    private void issueActivationToken(User user) {
        ActivationToken token = ActivationToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiryDate(LocalDateTime.now().plusHours(ACTIVATION_TOKEN_VALIDITY_HOURS))
                .used(false)
                .build();

        activationTokenRepository.save(token);

        // Frontend should own this route; backend just builds the link it will call the /activate API from
        String activationLink = "https://your-frontend-domain.com/activate?token=" + token.getToken();
        emailService.sendActivationEmail(user.getEmail(), user.getFullName(), activationLink);
    }

    // ---------------------------------------------------------------
    // LOGIN
    // ---------------------------------------------------------------
    @Override
    public JwtAuthResponse login(LoginRequest request) {
        // AuthenticationManager -> DaoAuthenticationProvider -> CustomUserDetailsService
        // Throws BadCredentialsException (wrong password) or DisabledException (not activated)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();

        String accessToken = jwtTokenProvider.generateAccessToken(principal.getUsername());
        String refreshToken = jwtTokenProvider.generateRefreshToken(principal.getUsername());

        log.info("User logged in: {}", principal.getUsername());

        return JwtAuthResponse.builder()
                .userId(principal.getId())
                .fullName(principal.getFullName())
                .email(principal.getUsername())
                .role(principal.getAuthorities().iterator().next().getAuthority())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresInMs(jwtProperties.getAccessTokenExpirationMs())
                .build();
    }

    // ---------------------------------------------------------------
    // STATUS CHECK
    // ---------------------------------------------------------------
    @Override
    public AuthStatusResponse checkStatus(String bearerToken) {
        if (!StringUtils.hasText(bearerToken) || !bearerToken.startsWith("Bearer ")) {
            return AuthStatusResponse.builder().authenticated(false).build();
        }

        String token = bearerToken.substring(7);

        if (!jwtTokenProvider.validateToken(token)) {
            return AuthStatusResponse.builder().authenticated(false).build();
        }

        String email = jwtTokenProvider.getEmailFromToken(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> ResourceNotFoundException.of("User", "email", email));

        Instant expiresAt = jwtTokenProvider.getExpiryFromToken(token)
                .toInstant();

        return AuthStatusResponse.builder()
                .authenticated(true)
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().name())
                .tokenExpiresAt(expiresAt)
                .build();
    }
}
