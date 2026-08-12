package in.dipak.money_manager.modules.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Returned by GET /api/v1/auth/status
 * Tells the caller: is this token valid, who does it belong to, when does it expire.
 */
@Getter
@Builder
@AllArgsConstructor
public class AuthStatusResponse {

    private boolean authenticated;
    private UUID userId;
    private String email;
    private String role;
    private Instant tokenExpiresAt;
}
