package ro.toolvault.catalogue;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import java.util.List;
import java.util.UUID;

@Entity
class JobType {

  @Id @GeneratedValue private UUID id;
  private String ownerId;
  private int position;
  private String code;
  private LocalizedText name;

  @OneToMany(cascade = CascadeType.ALL)
  @JoinColumn(name = "job_type_id", nullable = false)
  @OrderColumn(name = "position")
  private List<Question> questions;

  protected JobType() {}

  JobType(
      String ownerId, int position, String code, LocalizedText name, List<Question> questions) {
    this.ownerId = ownerId;
    this.position = position;
    this.code = code;
    this.name = name;
    this.questions = questions;
  }

  JobTypeSummary toSummary() {
    return new JobTypeSummary(code, name);
  }

  JobTypeResponse toResponse() {
    return new JobTypeResponse(
        code,
        name,
        questions.stream().map(Question::toDetails).toList(),
        questions.stream()
            .flatMap(Question::operations)
            .distinct()
            .map(Operation::toResponse)
            .toList());
  }
}
