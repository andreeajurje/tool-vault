package ro.toolvault.quoting.quote;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import java.time.Instant;
import java.util.UUID;
import ro.toolvault.quoting.external.ToolAvailability;
import ro.toolvault.quoting.work.Work;

/** Extra work on a project. The accepted quote stays as it was. */
@Entity
class Addition {

  @Id @GeneratedValue private UUID id;
  private Instant createdAt;

  @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Work work;

  protected Addition() {}

  Addition(Work work) {
    this.createdAt = Instant.now();
    this.work = work;
  }

  Work work() {
    return work;
  }

  ProjectResponse.Addition toResponse(ToolAvailability availability) {
    return new ProjectResponse.Addition(id, createdAt, work.toResponse(availability));
  }
}
