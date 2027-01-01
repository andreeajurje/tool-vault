package ro.toolvault.quoting.quote;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import ro.toolvault.quoting.external.ToolAvailability;

/** An accepted quote and the extra work that was added later. */
@Entity
class Project {

  @Id @GeneratedValue private UUID id;
  private String ownerId;
  private Instant createdAt;

  @OneToOne(mappedBy = "project")
  private Quote quote;

  @OneToMany(cascade = CascadeType.ALL)
  @JoinColumn(name = "project_id", nullable = false)
  @OrderBy("createdAt")
  private List<Addition> additions = new ArrayList<>();

  protected Project() {}

  Project(String ownerId, Instant createdAt, Quote quote) {
    this.ownerId = ownerId;
    this.createdAt = createdAt;
    this.quote = quote;
  }

  UUID getId() {
    return id;
  }

  void add(Addition addition) {
    additions.add(addition);
  }

  ProjectSummary toSummary() {
    return new ProjectSummary(
        id,
        createdAt,
        quote.client().id(),
        quote.client().name(),
        quote.work().name(),
        additions.size(),
        total());
  }

  ProjectResponse toResponse(ToolAvailability availability) {
    return new ProjectResponse(
        id,
        createdAt,
        quote.toResponse(availability),
        additions.stream().map(addition -> addition.toResponse(availability)).toList(),
        total());
  }

  private BigDecimal total() {
    return additions.stream()
        .map(addition -> addition.work().total())
        .reduce(quote.work().total(), BigDecimal::add);
  }
}
