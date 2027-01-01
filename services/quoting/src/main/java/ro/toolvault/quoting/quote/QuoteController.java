package ro.toolvault.quoting.quote;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Quotes")
@RestController
@RequestMapping("/api/quoting/quotes")
class QuoteController {

  private final QuoteService quotes;

  QuoteController(QuoteService quotes) {
    this.quotes = quotes;
  }

  @Operation(summary = "List all quotes, newest first")
  @GetMapping
  List<QuoteSummary> list(@AuthenticationPrincipal(expression = "subject") String ownerId) {
    return quotes.list(ownerId);
  }

  @Operation(summary = "A quote, with the current availability of the tools it needs")
  @GetMapping("/{id}")
  QuoteResponse get(
      @AuthenticationPrincipal(expression = "subject") String ownerId, @PathVariable UUID id) {
    return quotes.get(ownerId, id);
  }

  @Operation(summary = "Calculate a quote and save it as a draft")
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  QuoteResponse create(
      @AuthenticationPrincipal(expression = "subject") String ownerId,
      @Valid @RequestBody QuoteRequest request) {
    return quotes.create(ownerId, request);
  }

  @Operation(summary = "Replace a draft and calculate it again with the current prices")
  @PutMapping("/{id}")
  QuoteResponse update(
      @AuthenticationPrincipal(expression = "subject") String ownerId,
      @PathVariable UUID id,
      @Valid @RequestBody QuoteRequest request) {
    return quotes.update(ownerId, id, request);
  }

  @Operation(summary = "Accept a draft, which creates a project. The quote can't change after this")
  @PostMapping("/{id}/accept")
  @ResponseStatus(HttpStatus.CREATED)
  ProjectResponse accept(
      @AuthenticationPrincipal(expression = "subject") String ownerId, @PathVariable UUID id) {
    return quotes.accept(ownerId, id);
  }
}
