package ro.toolvault.quoting.external;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import ro.toolvault.shared.error.ApiException;

@Component
public class InventoryClient {

  private static final String AVAILABLE = "available";

  private record Tool(String toolType, Maintenance maintenance) {}

  private record Maintenance(String status) {}

  private final ServiceCaller services;
  private final ServiceAddresses addresses;

  InventoryClient(ServiceCaller services, ServiceAddresses addresses) {
    this.services = services;
    this.addresses = addresses;
  }

  /**
   * Which tool types the user has right now. If the inventory can't answer, every tool is unknown,
   * because quotes must stay usable without it.
   */
  public ToolAvailability toolAvailability() {
    Tool[] tools;
    try {
      tools =
          services
              .get(addresses.inventory(), "/api/inventory/tools", Tool[].class)
              .orElse(null);
    } catch (ApiException unavailable) { // Already logged
      tools = null;
    }
    if (tools == null) {
      return code -> ToolAvailability.Status.UNKNOWN;
    }
    Map<String, ToolAvailability.Status> types = new HashMap<>();
    for (Tool tool : tools) {
      if (AVAILABLE.equals(tool.maintenance().status())) {
        types.put(tool.toolType(), ToolAvailability.Status.AVAILABLE);
      } else { // Another tool of this type can still be available
        types.putIfAbsent(tool.toolType(), ToolAvailability.Status.IN_MAINTENANCE);
      }
    }
    return code -> types.getOrDefault(code, ToolAvailability.Status.MISSING);
  }
}
