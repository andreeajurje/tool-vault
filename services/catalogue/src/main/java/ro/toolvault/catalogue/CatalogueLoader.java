package ro.toolvault.catalogue;

import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.toolvault.catalogue.CatalogueFile.JobTypeEntry;
import ro.toolvault.catalogue.CatalogueFile.MaterialEntry;
import ro.toolvault.catalogue.CatalogueFile.OperationEntry;
import ro.toolvault.catalogue.CatalogueFile.ToolTypeEntry;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.dataformat.yaml.YAMLMapper;

/**
 * Makes the database match catalogue.yaml each time the service starts. Replacing everything is safe,
 * because quotes copy what they use and never refer to these records.
 */
@Component
public class CatalogueLoader implements ApplicationRunner {

  private static final Logger LOG = LoggerFactory.getLogger(CatalogueLoader.class);

  /** Refuses unknown fields, because they are usually typing mistakes. */
  private static final YAMLMapper YAML =
      YAMLMapper.builder().enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();

  private final EntityManager database;
  private final CatalogueFileChecker checker;
  private final Resource file;
  private final String ownerId;

  CatalogueLoader(
      EntityManager database,
      CatalogueFileChecker checker,
      @Value("${tool-vault.catalogue.file}") Resource file,
      @Value("${tool-vault.catalogue.owner-id}") String ownerId) {
    this.database = database;
    this.checker = checker;
    this.file = file;
    this.ownerId = ownerId;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments arguments) throws IOException {
    try (InputStream content = file.getInputStream()) {
      load(YAML.readValue(content, CatalogueFile.class));
    }
  }

  @Transactional
  public void load(CatalogueFile content) {
    checker.check(content);
    // In this order, because each one refers to the next
    for (String entity : List.of("JobType", "Operation", "Material", "ToolType")) {
      database
          .createQuery("delete from " + entity + " where ownerId = :ownerId")
          .setParameter("ownerId", ownerId)
          .executeUpdate();
    }

    Map<String, ToolType> toolTypes = new HashMap<>();
    for (ToolTypeEntry entry : content.toolTypes()) {
      toolTypes.put(entry.code(), save(new ToolType(ownerId, entry)));
    }
    Map<String, Material> materials = new HashMap<>();
    for (MaterialEntry entry : content.materials()) {
      materials.put(entry.code(), save(new Material(ownerId, entry)));
    }
    Map<String, Operation> operations = new HashMap<>();
    for (OperationEntry entry : content.operations()) {
      operations.put(
          entry.code(),
          save(
              new Operation(
                  ownerId,
                  entry,
                  entry.toolTypes().stream().map(toolTypes::get).toList(),
                  entry.materials().stream()
                      .map(
                          needed ->
                              new Operation.NeededMaterial(
                                  materials.get(needed.material()), needed.quantity()))
                      .toList())));
    }
    int position = 0;
    for (JobTypeEntry entry : content.jobTypes()) {
      List<Question> questions =
          entry.questions().stream().map(details -> new Question(details, operations)).toList();
      save(new JobType(ownerId, position++, entry.code(), entry.name(), questions));
    }
    LOG.info(
        "Loaded {} job types and {} operations", content.jobTypes().size(), operations.size());
  }

  private <T> T save(T entity) {
    database.persist(entity);
    return entity;
  }
}
