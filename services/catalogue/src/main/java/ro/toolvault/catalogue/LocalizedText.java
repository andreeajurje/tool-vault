package ro.toolvault.catalogue;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A name in both languages. */
@Embeddable
public record LocalizedText(
    @NotBlank @Size(max = 200) @Column(name = "name_ro") String ro,
    @NotBlank @Size(max = 200) @Column(name = "name_en") String en) {}
