package ro.toolvault.quoting.quote;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import ro.toolvault.quoting.work.LocalizedText;

/**
 * @param jobTypeName of the original quote
 * @param total in RON, with the additions
 */
record ProjectSummary(
    UUID id,
    Instant createdAt,
    UUID clientId,
    String clientName,
    LocalizedText jobTypeName,
    int additions,
    BigDecimal total) {}
