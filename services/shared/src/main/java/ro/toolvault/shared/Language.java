package ro.toolvault.shared;

import com.fasterxml.jackson.annotation.JsonProperty;

/** The languages of the interface, the catalogue and the documents. */
public enum Language {
  @JsonProperty("ro")
  RO,
  @JsonProperty("en")
  EN
}
