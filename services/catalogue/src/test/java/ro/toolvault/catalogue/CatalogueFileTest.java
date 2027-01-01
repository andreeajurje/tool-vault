package ro.toolvault.catalogue;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import tools.jackson.dataformat.yaml.YAMLMapper;

/** Editing catalogue.yaml: changes are loaded, and mistakes are found. */
class CatalogueFileTest extends CatalogueTest {

  private static final String SMALL =
      """
      toolTypes:
        - { code: ladder, name: { ro: Scară, en: Ladder } }
      materials:
        - { code: cable, unit: metre, name: { ro: Cablu, en: Cable } }
      operations:
        - code: layCable
          name: { ro: Pozare cablu, en: Laying cable }
          unit: metre
          price: 8.55
          toolTypes: [ladder]
          materials:
            - { material: cable, quantity: 1.1 }
      jobTypes:
        - code: cabling
          name: { ro: Cablare, en: Cabling }
          questions:
            - code: room
              name: { ro: Unde?, en: Where? }
              type: choice
              choices:
                - { code: kitchen, name: { ro: Bucătărie, en: Kitchen } }
            - code: length
              name: { ro: Lungime, en: Length }
              type: number
              unit: metre
              min: 0
              max: 100
              decimals: 1
              showWhen: { question: room, choices: [kitchen] }
              adds:
                - { operation: layCable, times: [length] }
      """;

  @Autowired private CatalogueLoader loader;

  @AfterEach
  void restoreTheRealCatalogue() {
    load(new ClassPathResource("catalogue.yaml"));
  }

  @Test
  void loadsAChangedFile() {
    load(SMALL);
    assertThat(get("/job-types")).bodyJson().extractingPath("$[*].code")
        .isEqualTo(List.of("cabling"));

    load(SMALL.replace("8.55", "9.10"));
    var changed = get("/job-types/cabling");
    assertThat(changed).bodyText().contains("\"price\":9.10");
    assertThat(changed).bodyJson().extractingPath("$.operations[0].materials[0].code")
        .isEqualTo("cable");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          toolTypes: [ladder]    | toolTypes: [stairs]       | operation layCable: unknown tool type stairs
          material: cable,       | material: wire,           | operation layCable: unknown material wire
          operation: layCable,   | operation: pullCable,     | question length: unknown operation pullCable
          times: [length]        | times: [room]             | question length: unknown number question room
          choices: [kitchen] }   | choices: [attic] }        | question length: unknown choice attic
          { question: room,      | { question: length,       | question length: showWhen needs an earlier question
          price: 8.55            | price: 8.555              | operations[0].price
          price: 8.55            | price: -1                 | operations[0].price
          en: Ladder }           | en: '' }                  | toolTypes[0].name.en
          decimals: 1            | required: true            | question length: a number needs unit
          code: length           | code: room                | job type cabling: room appears twice
          """)
  void refusesMistakesAndKeepsTheOldContent(String valid, String mistake, String message) {
    assertThat(SMALL).contains(valid);
    load(SMALL);

    assertThatThrownBy(() -> load(SMALL.replace(valid, mistake)))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(message);
    assertThat(get("/job-types")).bodyJson().extractingPath("$[*].code")
        .isEqualTo(List.of("cabling"));
  }

  /** Quotes can only find a tool in the inventory if both use the same tool type codes. */
  @Test
  void hasTheSameToolTypesAsTheInventory() throws Exception {
    String source =
        Files.readString(Path.of("../../web/inventory/src/tool-types.ts"), StandardCharsets.UTF_8);
    Map<String, LocalizedText> inventory = new HashMap<>();
    var entries = Pattern.compile("(\\w+): \\{ en: '(.+)', ro: '(.+)' }").matcher(source);
    while (entries.find()) {
      inventory.put(entries.group(1), new LocalizedText(entries.group(3), entries.group(2)));
    }

    CatalogueFile file = read(new ClassPathResource("catalogue.yaml"));
    assertThat(file.toolTypes())
        .hasSizeGreaterThan(10)
        .allSatisfy(type -> assertThat(inventory).containsEntry(type.code(), type.name()));
  }

  private void load(String yaml) {
    load(new ByteArrayResource(yaml.getBytes(StandardCharsets.UTF_8)));
  }

  private void load(Resource yaml) {
    loader.load(read(yaml));
  }

  private static CatalogueFile read(Resource yaml) {
    try (var content = yaml.getInputStream()) {
      return new YAMLMapper().readValue(content, CatalogueFile.class);
    } catch (java.io.IOException exception) {
      throw new java.io.UncheckedIOException(exception);
    }
  }
}
