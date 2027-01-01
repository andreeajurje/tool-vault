package ro.toolvault.quoting.quote;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;
import ro.toolvault.quoting.external.CatalogueClient;
import ro.toolvault.quoting.external.InterventionsClient;
import ro.toolvault.quoting.external.InterventionsClient.ClientDetails;
import ro.toolvault.quoting.external.InventoryClient;
import ro.toolvault.quoting.external.ToolAvailability;
import ro.toolvault.quoting.work.Work;
import ro.toolvault.quoting.work.WorkCalculator;
import ro.toolvault.shared.Language;
import ro.toolvault.shared.error.ApiException;

/** Asks the other services before each transaction, so a slow one doesn't keep the database busy. */
@Service
class QuoteService {

  private final QuoteRepository quotes;
  private final ProjectRepository projects;
  private final CatalogueClient catalogue;
  private final InterventionsClient interventions;
  private final InventoryClient inventory;
  private final TransactionOperations transaction;

  QuoteService(
      QuoteRepository quotes,
      ProjectRepository projects,
      CatalogueClient catalogue,
      InterventionsClient interventions,
      InventoryClient inventory,
      TransactionOperations transaction) {
    this.quotes = quotes;
    this.projects = projects;
    this.catalogue = catalogue;
    this.interventions = interventions;
    this.inventory = inventory;
    this.transaction = transaction;
  }

  List<QuoteSummary> list(String ownerId) {
    return transaction.execute(
        status ->
            quotes.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(Quote::toSummary)
                .toList());
  }

  QuoteResponse get(String ownerId, UUID id) {
    ToolAvailability availability = inventory.toolAvailability();
    return transaction.execute(
        status ->
            quotes
                .findByIdAndOwnerId(id, ownerId)
                .orElseThrow(QuoteService::notFound)
                .toResponse(availability));
  }

  QuoteResponse create(String ownerId, QuoteRequest request) {
    ClientDetails client = interventions.client(request.clientId());
    Work work = WorkCalculator.calculate(catalogue.jobType(request.jobType()), request.answers());
    ToolAvailability availability = inventory.toolAvailability();
    return transaction.execute(
        status ->
            quotes
                .save(
                    new Quote(ownerId, QuoteClient.of(client), languageOf(request, client), work))
                .toResponse(availability));
  }

  /** Calculates the draft again with the current catalogue. */
  QuoteResponse update(String ownerId, UUID id, QuoteRequest request) {
    transaction.executeWithoutResult(
        status ->
            quotes
                .findByIdAndOwnerId(id, ownerId)
                .orElseThrow(QuoteService::notFound)
                .requireDraft());
    ClientDetails client = interventions.client(request.clientId());
    Work work = WorkCalculator.calculate(catalogue.jobType(request.jobType()), request.answers());
    ToolAvailability availability = inventory.toolAvailability();
    return transaction.execute(
        status -> {
          Quote quote = findForUpdate(ownerId, id);
          quote.edit(QuoteClient.of(client), languageOf(request, client), work);
          return quote.toResponse(availability);
        });
  }

  /** Accepts exactly what was saved, even if the catalogue has changed since. */
  ProjectResponse accept(String ownerId, UUID id) {
    ToolAvailability availability = inventory.toolAvailability();
    return transaction.execute(
        status ->
            projects.save(findForUpdate(ownerId, id).accept()).toResponse(availability));
  }

  private Quote findForUpdate(String ownerId, UUID id) {
    return quotes.findForUpdate(id, ownerId).orElseThrow(QuoteService::notFound);
  }

  private static Language languageOf(QuoteRequest request, ClientDetails client) {
    return request.documentLanguage() == null
        ? client.documentLanguage()
        : request.documentLanguage();
  }

  private static ApiException notFound() {
    return new ApiException(HttpStatus.NOT_FOUND, "quote.notFound");
  }
}
