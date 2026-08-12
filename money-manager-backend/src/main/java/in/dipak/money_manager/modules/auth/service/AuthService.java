package in.dipak.money_manager.modules.auth.service;

import in.dipak.money_manager.modules.auth.dto.request.LoginRequest;
import in.dipak.money_manager.modules.auth.dto.request.RegisterRequest;
import in.dipak.money_manager.modules.auth.dto.request.ResendActivationRequest;
import in.dipak.money_manager.modules.auth.dto.response.AuthStatusResponse;
import in.dipak.money_manager.modules.auth.dto.response.JwtAuthResponse;
import in.dipak.money_manager.modules.auth.dto.response.RegisterResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    void activateAccount(String token);

    void resendActivation(ResendActivationRequest request);

    JwtAuthResponse login(LoginRequest request);

    AuthStatusResponse checkStatus(String bearerToken);
}
