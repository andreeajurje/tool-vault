package ro.toolvault.interventions.client;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ro.toolvault.shared.Language;

/**
 * The fields of a client that the user can edit.
 *
 * @param documentLanguage the language of new quotes and other documents for this client
 */
record ClientRequest(
    @NotBlank @Size(max = 200) String name,
    @Size(max = 50) String phone,
    @Email @Size(max = 200) String email,
    @Size(max = 500) String address,
    @NotNull Language documentLanguage) {}
