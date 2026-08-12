package in.dipak.money_manager.common.mail;

public interface EmailService {

    void sendActivationEmail(String toEmail, String fullName, String activationLink);
}
