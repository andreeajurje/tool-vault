package ro.toolvault.shared;

import com.fasterxml.jackson.annotation.JsonProperty;

/** What a quantity counts. The web app translates these codes. */
public enum Unit {
  @JsonProperty("piece")
  PIECE,
  @JsonProperty("set")
  SET,
  @JsonProperty("metre")
  METRE,
  @JsonProperty("centimetre")
  CENTIMETRE,
  @JsonProperty("squareMetre")
  SQUARE_METRE,
  @JsonProperty("kilogram")
  KILOGRAM,
  @JsonProperty("hour")
  HOUR
}
