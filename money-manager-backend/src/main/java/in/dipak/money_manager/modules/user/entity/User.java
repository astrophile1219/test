package in.dipak.money_manager.modules.user.entity;

import in.dipak.money_manager.common.audit.Auditable;
import in.dipak.money_manager.modules.user.enums.RoleType;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String password; // BCrypt hash - never expose via DTO

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RoleType role = RoleType.ROLE_USER;

    /**
     * false until the user clicks the activation link sent to their email.
     * Spring Security's UserDetails#isEnabled() reads this - a disabled
     * account cannot authenticate even with correct credentials.
     */
    @Builder.Default
    @Column(nullable = false)
    private boolean enabled = false;
}
