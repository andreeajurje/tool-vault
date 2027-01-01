package ro.toolvault.quoting.quote;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import ro.toolvault.quoting.external.ToolAvailability;
import ro.toolvault.quoting.work.Work;
import ro.toolvault.shared.Language;
import ro.toolvault.shared.error.ApiException;

/** A draft until it is accepted. After that it never changes. */
@Entity
class Quote {

  @Id @GeneratedValue private UUID id;
  private String ownerId;
  private Instant createdAt;
  private QuoteClient client;

  @Enumerated(EnumType.STRING)
  private Language documentLanguage;

  @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
  private Work work;

  private Instant acceptedAt;

  @OneToOne(fetch = FetchType.LAZY)
  private Project project;

  protected Quote() {}

  Quote(String ownerId, QuoteClient client, Language documentLanguage, Work work) {
    this.ownerId = ownerId;
    this.createdAt = Instant.now();
    edit(client, documentLanguage, work);
  }

  final void edit(QuoteClient client, Language documentLanguage, Work work) {
    requireDraft();
    this.client = client;
    this.documentLanguage = documentLanguage;
    this.work = work;
  }

  Project accept() {
    requireDraft();
    acceptedAt = Instant.now();
    project = new Project(ownerId, acceptedAt, this);
    return project;
  }

  void requireDraft() {
    if (acceptedAt != null) {
      throw new ApiException(HttpStatus.CONFLICT, "quote.accepted");
    }
  }

  QuoteClient client() {
    return client;
  }

  Work work() {
    return work;
  }

  QuoteSummary toSummary() {
    return new QuoteSummary(
        id, status(), createdAt, client.id(), client.name(), work.name(), work.total(), projectId());
  }

  QuoteResponse toResponse(ToolAvailability availability) {
    return new QuoteResponse(
        id,
        status(),
        createdAt,
        acceptedAt,
        projectId(),
        client,
        documentLanguage,
        work.toResponse(availability));
  }

  private QuoteStatus status() {
    return acceptedAt == null ? QuoteStatus.DRAFT : QuoteStatus.ACCEPTED;
  }

  private UUID projectId() {
    return project == null ? null : project.getId();
  }
}
