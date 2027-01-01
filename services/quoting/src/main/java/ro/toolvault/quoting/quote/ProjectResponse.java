package ro.toolvault.quoting.quote;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import ro.toolvault.quoting.work.WorkResponse;

/**
 * @param quote the accepted quote, without the additions
 * @param additions oldest first
 * @param total of the quote and all additions, in RON
 */
record ProjectResponse(
    UUID id, Instant createdAt, QuoteResponse quote, List<Addition> additions, BigDecimal total) {

  record Addition(UUID id, Instant createdAt, WorkResponse work) {}
}
