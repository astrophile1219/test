package in.dipak.money_manager.common.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Dev-friendly implementation - logs the activation link instead of requiring
 * a real SMTP server to be configured just to run/demo the project.
 *
 * Swap this out for a JavaMailSender or Brevo/SendGrid-backed implementation
 * (same pattern you used in Money Manager with Brevo SMTP) when you go to production.
 */
@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    @Override
    public void sendActivationEmail(String toEmail, String fullName, String activationLink) {
        log.info("""

                ================= ACTIVATION EMAIL =================
                To      : {} ({})
                Subject : Activate your Money Manager account
                Body    : Hi {}, click the link below to activate your account:
                          {}
                          This link expires in 24 hours.
                ======================================================
                """, fullName, toEmail, fullName, activationLink);
    }
}
