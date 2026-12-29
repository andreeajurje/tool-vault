package ro.toolvault.inventory.tool;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.toolvault.shared.error.ApiException;

@Service
@Transactional
class ToolService {

  private final ToolRepository tools;

  ToolService(ToolRepository tools) {
    this.tools = tools;
  }

  @Transactional(readOnly = true)
  public List<ToolResponse> list(String ownerId) {
    return tools.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
        .map(Tool::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public ToolResponse get(String ownerId, UUID id) {
    return tools.findByIdAndOwnerId(id, ownerId).orElseThrow(ToolService::notFound).toResponse();
  }

  public ToolResponse create(String ownerId, ToolRequest request) {
    return tools.save(new Tool(ownerId, request)).toResponse();
  }

  public ToolResponse update(String ownerId, UUID id, ToolRequest request) {
    Tool tool = tools.findForUpdate(id, ownerId).orElseThrow(ToolService::notFound);
    tool.update(request);
    return tool.toResponse();
  }

  public ToolResponse setMaintenance(String ownerId, UUID id, Maintenance maintenance) {
    if (maintenance.dropOffDate() != null
        && maintenance.pickUpDate() != null
        && maintenance.pickUpDate().isBefore(maintenance.dropOffDate())) {
      throw ApiException.invalidField("pickUpDate", "beforeDropOffDate");
    }
    Tool tool = tools.findForUpdate(id, ownerId).orElseThrow(ToolService::notFound);
    tool.setMaintenance(maintenance);
    return tool.toResponse();
  }

  private static ApiException notFound() {
    return new ApiException(HttpStatus.NOT_FOUND, "tool.notFound");
  }
}
