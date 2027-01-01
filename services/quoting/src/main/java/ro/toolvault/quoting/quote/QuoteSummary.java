package ro.toolvault.quoting.quote;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import ro.toolvault.quoting.work.LocalizedText;

/**
 * @param total in RON
 * @param projectId null for a draft
 */
record QuoteSummary(
    UUID id,
    QuoteStatus status,
    Instant createdAt,
    UUID clientId,
    String clientName,
    LocalizedText jobTypeName,
    BigDecimal total,
    UUID projectId) {}
