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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Projects")
@RestController
@RequestMapping("/api/quoting/projects")
class ProjectController {

  private final ProjectService projects;

  ProjectController(ProjectService projects) {
    this.projects = projects;
  }

  @Operation(summary = "List all projects, newest first")
  @GetMapping
  List<ProjectSummary> list(@AuthenticationPrincipal(expression = "subject") String ownerId) {
    return projects.list(ownerId);
  }

  @Operation(summary = "The accepted quote and each later addition, separately")
  @GetMapping("/{id}")
  ProjectResponse get(
      @AuthenticationPrincipal(expression = "subject") String ownerId, @PathVariable UUID id) {
    return projects.get(ownerId, id);
  }

  @Operation(summary = "Add extra work, calculated with the current prices and dated now")
  @PostMapping("/{id}/additions")
  @ResponseStatus(HttpStatus.CREATED)
  ProjectResponse add(
      @AuthenticationPrincipal(expression = "subject") String ownerId,
      @PathVariable UUID id,
      @Valid @RequestBody AdditionRequest request) {
    return projects.add(ownerId, id, request);
  }
}
