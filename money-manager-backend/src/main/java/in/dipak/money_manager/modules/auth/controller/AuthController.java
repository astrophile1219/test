package in.dipak.money_manager.modules.auth.controller;

import in.dipak.money_manager.common.response.ApiResponse;
import in.dipak.money_manager.modules.auth.dto.request.LoginRequest;
import in.dipak.money_manager.modules.auth.dto.request.RegisterRequest;
import in.dipak.money_manager.modules.auth.dto.request.ResendActivationRequest;
import in.dipak.money_manager.modules.auth.dto.response.AuthStatusResponse;
import in.dipak.money_manager.modules.auth.dto.response.JwtAuthResponse;
import in.dipak.money_manager.modules.auth.dto.response.RegisterResponse;
import in.dipak.money_manager.modules.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register, login, activation and session status endpoints")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Register a new user account (inactive until email activation)")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    @Operation(summary = "Activate an account using the token emailed after registration")
    @GetMapping("/activate")
    public ResponseEntity<ApiResponse<Void>> activate(@RequestParam("token") String token) {
        authService.activateAccount(token);
        return ResponseEntity.ok(ApiResponse.success("Account activated successfully. You can now log in.", null));
    }

    @Operation(summary = "Resend the activation email if the previous link expired")
    @PostMapping("/resend-activation")
    public ResponseEntity<ApiResponse<Void>> resendActivation(
            @Valid @RequestBody ResendActivationRequest request) {

        authService.resendActivation(request);
        return ResponseEntity.ok(ApiResponse.success("Activation email resent. Please check your inbox.", null));
    }

    @Operation(summary = "Authenticate and receive an access + refresh JWT pair")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtAuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        JwtAuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @Operation(summary = "Check whether the current Bearer token is valid and who it belongs to")
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<AuthStatusResponse>> status(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        AuthStatusResponse response = authService.checkStatus(bearerToken);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
