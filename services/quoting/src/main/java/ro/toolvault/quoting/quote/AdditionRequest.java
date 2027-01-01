package ro.toolvault.quoting.quote;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Map;

/**
 * @param jobType a code from the catalogue. It can differ from the one of the quote.
 * @param answers by question code: the code of a choice, or a number
 */
record AdditionRequest(
    @NotBlank @Size(max = 50) @Pattern(regexp = "[a-zA-Z0-9]*") String jobType,
    @NotNull Map<String, String> answers) {}
