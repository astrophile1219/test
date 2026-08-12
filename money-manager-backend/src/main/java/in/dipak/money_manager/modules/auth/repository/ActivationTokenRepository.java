package in.dipak.money_manager.modules.auth.repository;

import in.dipak.money_manager.modules.auth.entity.ActivationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ActivationTokenRepository extends JpaRepository<ActivationToken, UUID> {

    Optional<ActivationToken> findByToken(String token);

    Optional<ActivationToken> findByUser_Id(UUID userId);

    void deleteByUser_Id(UUID userId);
}
