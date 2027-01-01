package ro.toolvault.catalogue;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.toolvault.shared.error.ApiException;

/** The catalogue is read-only here. It changes through catalogue.yaml. */
@Tag(name = "Job types")
@RestController
@RequestMapping("/api/catalogue/job-types")
@Transactional(readOnly = true)
public class JobTypeController {

  private final JobTypeRepository jobTypes;

  JobTypeController(JobTypeRepository jobTypes) {
    this.jobTypes = jobTypes;
  }

  @Operation(summary = "List the job types")
  @GetMapping
  public List<JobTypeSummary> list(
      @AuthenticationPrincipal(expression = "subject") String ownerId) {
    return jobTypes.findByOwnerIdOrderByPosition(ownerId).stream()
        .map(JobType::toSummary)
        .toList();
  }

  @Operation(summary = "The questions of a job type and the operations their answers can add")
  @GetMapping("/{code}")
  public JobTypeResponse get(
      @AuthenticationPrincipal(expression = "subject") String ownerId, @PathVariable String code) {
    return jobTypes
        .findByOwnerIdAndCode(ownerId, code)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "jobType.notFound"))
        .toResponse();
  }
}
