package in.dipak.money_manager.common.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException of(String entity, String field, Object value) {
        return new ResourceNotFoundException(
                "%s not found with %s: '%s'".formatted(entity, field, value));
    }
}
