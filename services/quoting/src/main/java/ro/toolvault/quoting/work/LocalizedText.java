package ro.toolvault.quoting.work;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** A name in both languages, copied from the catalogue. */
@Embeddable
public record LocalizedText(
    @Column(name = "name_ro") String ro, @Column(name = "name_en") String en) {}
