package ro.toolvault.quoting.quote;

import java.time.Instant;
import java.util.UUID;
import ro.toolvault.quoting.work.WorkResponse;
import ro.toolvault.shared.Language;

/**
 * @param acceptedAt null for a draft
 * @param projectId null for a draft
 */
record QuoteResponse(
    UUID id,
    QuoteStatus status,
    Instant createdAt,
    Instant acceptedAt,
    UUID projectId,
    QuoteClient client,
    Language documentLanguage,
    WorkResponse work) {}
