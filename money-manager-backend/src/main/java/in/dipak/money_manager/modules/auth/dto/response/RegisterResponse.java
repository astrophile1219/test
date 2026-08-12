package in.dipak.money_manager.modules.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
public class RegisterResponse {
    private UUID userId;
    private String email;
    private String message;
}
