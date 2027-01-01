package ro.toolvault.quoting.quote;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Map;
import java.util.UUID;
import ro.toolvault.shared.Language;

/**
 * @param documentLanguage the client's preferred language if it is missing
 * @param jobType a code from the catalogue
 * @param answers by question code: the code of a choice, or a number
 */
record QuoteRequest(
    @NotNull UUID clientId,
    Language documentLanguage,
    @NotBlank @Size(max = 50) @Pattern(regexp = "[a-zA-Z0-9]*") String jobType,
    @NotNull Map<String, String> answers) {}
