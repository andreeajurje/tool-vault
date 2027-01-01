package ro.toolvault.quoting.quote;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;
import ro.toolvault.quoting.external.CatalogueClient;
import ro.toolvault.quoting.external.InventoryClient;
import ro.toolvault.quoting.external.ToolAvailability;
import ro.toolvault.quoting.work.Work;
import ro.toolvault.quoting.work.WorkCalculator;
import ro.toolvault.shared.error.ApiException;

@Service
class ProjectService {

  private final ProjectRepository projects;
  private final CatalogueClient catalogue;
  private final InventoryClient inventory;
  private final TransactionOperations transaction;

  ProjectService(
      ProjectRepository projects,
      CatalogueClient catalogue,
      InventoryClient inventory,
      TransactionOperations transaction) {
    this.projects = projects;
    this.catalogue = catalogue;
    this.inventory = inventory;
    this.transaction = transaction;
  }

  List<ProjectSummary> list(String ownerId) {
    return transaction.execute(
        status -> projects.findByOwner(ownerId).stream().map(Project::toSummary).toList());
  }

  ProjectResponse get(String ownerId, UUID id) {
    ToolAvailability availability = inventory.toolAvailability();
    return transaction.execute(status -> find(ownerId, id).toResponse(availability));
  }

  ProjectResponse add(String ownerId, UUID id, AdditionRequest request) {
    transaction.executeWithoutResult(status -> find(ownerId, id)); // Before asking other services
    Work work = WorkCalculator.calculate(catalogue.jobType(request.jobType()), request.answers());
    ToolAvailability availability = inventory.toolAvailability();
    return transaction.execute(
        status -> {
          Project project = find(ownerId, id);
          project.add(new Addition(work));
          return projects.save(project).toResponse(availability);
        });
  }

  private Project find(String ownerId, UUID id) {
    return projects
        .findByIdAndOwnerId(id, ownerId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "project.notFound"));
  }
}
