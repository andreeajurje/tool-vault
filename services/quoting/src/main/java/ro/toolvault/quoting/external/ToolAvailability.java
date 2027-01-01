package ro.toolvault.quoting.external;

import com.fasterxml.jackson.annotation.JsonProperty;

@FunctionalInterface
public interface ToolAvailability {

  enum Status {
    /** At least one tool of this type can be used. */
    @JsonProperty("available")
    AVAILABLE,
    /** Every tool of this type is in maintenance. */
    @JsonProperty("inMaintenance")
    IN_MAINTENANCE,
    /** The user has no tool of this type. */
    @JsonProperty("missing")
    MISSING,
    /** The inventory service couldn't be asked. */
    @JsonProperty("unknown")
    UNKNOWN
  }

  Status of(String toolType);
}
