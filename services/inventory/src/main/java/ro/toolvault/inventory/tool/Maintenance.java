package ro.toolvault.inventory.tool;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Whether a tool is at the service shop.
 *
 * @param dropOffDate when to take it to service. An available tool has one if service is planned.
 * @param pickUpDate when to pick it up
 */
@Embeddable
public record Maintenance(
    @NotNull @Enumerated(EnumType.STRING) @Column(name = "maintenance_status") Status status,
    @Column(name = "maintenance_drop_off") LocalDate dropOffDate,
    @Column(name = "maintenance_pick_up") LocalDate pickUpDate) {

  static final Maintenance NONE = new Maintenance(Status.AVAILABLE, null, null);

  public enum Status {
    @JsonProperty("available")
    AVAILABLE,
    @JsonProperty("inMaintenance")
    IN_MAINTENANCE
  }
}
