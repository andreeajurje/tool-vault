package ro.toolvault.quoting.quote;

import com.fasterxml.jackson.annotation.JsonProperty;

enum QuoteStatus {
  @JsonProperty("draft")
  DRAFT,
  @JsonProperty("accepted")
  ACCEPTED
}
