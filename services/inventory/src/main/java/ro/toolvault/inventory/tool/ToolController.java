package ro.toolvault.inventory.tool;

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

@Tag(name = "Tools")
@RestController
@RequestMapping("/api/inventory/tools")
class ToolController {

  private final ToolService tools;

  ToolController(ToolService tools) {
    this.tools = tools;
  }

  @Operation(summary = "List all tools, newest first")
  @GetMapping
  List<ToolResponse> list(@AuthenticationPrincipal(expression = "subject") String ownerId) {
    return tools.list(ownerId);
  }

  @GetMapping("/{id}")
  ToolResponse get(
      @AuthenticationPrincipal(expression = "subject") String ownerId, @PathVariable UUID id) {
    return tools.get(ownerId, id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  ToolResponse create(
      @AuthenticationPrincipal(expression = "subject") String ownerId,
      @Valid @RequestBody ToolRequest request) {
    return tools.create(ownerId, request);
  }

  @Operation(summary = "Replace the details of a tool, except its maintenance")
  @PutMapping("/{id}")
  ToolResponse update(
      @AuthenticationPrincipal(expression = "subject") String ownerId,
      @PathVariable UUID id,
      @Valid @RequestBody ToolRequest request) {
    return tools.update(ownerId, id, request);
  }

  @Operation(summary = "Plan maintenance, send a tool to maintenance or bring it back")
  @PutMapping("/{id}/maintenance")
  ToolResponse setMaintenance(
      @AuthenticationPrincipal(expression = "subject") String ownerId,
      @PathVariable UUID id,
      @Valid @RequestBody Maintenance maintenance) {
    return tools.setMaintenance(ownerId, id, maintenance);
  }
}
