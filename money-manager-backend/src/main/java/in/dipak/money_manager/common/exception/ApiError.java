package in.dipak.money_manager.common.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {
    private final boolean success;
    private final int status;
    private final String error;
    private final String message;
    private final String path;
    private final List<String> details;

    @Builder.Default
    private final Instant timestamp = Instant.now();
}
