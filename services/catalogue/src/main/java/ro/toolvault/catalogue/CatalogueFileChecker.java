package ro.toolvault.catalogue;

import jakarta.validation.Validator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import org.springframework.stereotype.Component;
import ro.toolvault.catalogue.CatalogueFile.JobTypeEntry;
import ro.toolvault.catalogue.CatalogueFile.MaterialEntry;
import ro.toolvault.catalogue.CatalogueFile.OperationEntry;
import ro.toolvault.catalogue.CatalogueFile.ToolTypeEntry;
import ro.toolvault.catalogue.QuestionDetails.Choice;
import ro.toolvault.catalogue.QuestionDetails.Rule;
import ro.toolvault.catalogue.QuestionDetails.Type;

/** Finds the mistakes that are easy to make when editing catalogue.yaml by hand. */
@Component
class CatalogueFileChecker {

  private final Validator validator;

  CatalogueFileChecker(Validator validator) {
    this.validator = validator;
  }

  /** Reports every mistake at once, for the person who edits the file. */
  void check(CatalogueFile file) {
    List<String> problems = new ArrayList<>();
    validator
        .validate(file)
        .forEach(problem -> problems.add(problem.getPropertyPath() + " " + problem.getMessage()));
    if (problems.isEmpty()) { // Otherwise parts that the next checks need can be missing
      checkReferences(file, problems);
    }
    if (!problems.isEmpty()) {
      throw new IllegalStateException(
          "catalogue.yaml has mistakes:\n- " + String.join("\n- ", problems));
    }
  }

  private static void checkReferences(CatalogueFile file, List<String> problems) {
    Set<String> toolTypes = codes("toolTypes", file.toolTypes(), ToolTypeEntry::code, problems);
    Set<String> materials = codes("materials", file.materials(), MaterialEntry::code, problems);
    Set<String> operations =
        codes("operations", file.operations(), OperationEntry::code, problems);
    codes("jobTypes", file.jobTypes(), JobTypeEntry::code, problems);

    for (OperationEntry operation : file.operations()) {
      String place = "operation " + operation.code();
      operation.toolTypes().forEach(code -> known(place, "tool type", code, toolTypes, problems));
      operation
          .materials()
          .forEach(needed -> known(place, "material", needed.material(), materials, problems));
    }
    for (JobTypeEntry jobType : file.jobTypes()) {
      checkQuestions(jobType, operations, problems);
    }
  }

  private static void checkQuestions(
      JobTypeEntry jobType, Set<String> operations, List<String> problems) {
    String job = "job type " + jobType.code();
    codes(job, jobType.questions(), QuestionDetails::code, problems);

    Set<String> numbers = new HashSet<>();
    jobType.questions().stream()
        .filter(question -> question.type() == Type.NUMBER)
        .forEach(question -> numbers.add(question.code()));

    Map<String, Set<String>> earlierChoices = new HashMap<>();
    for (QuestionDetails question : jobType.questions()) {
      String place = job + ", question " + question.code();
      if (question.showWhen() != null) {
        Set<String> choices = earlierChoices.get(question.showWhen().question());
        if (choices == null) {
          problems.add(place + ": showWhen needs an earlier question with choices");
        } else {
          question
              .showWhen()
              .choices()
              .forEach(code -> known(place, "choice", code, choices, problems));
        }
      }
      List<Rule> rules = new ArrayList<>(question.adds());
      if (question.type() == Type.CHOICE) {
        Set<String> choices = codes(place, question.choices(), Choice::code, problems);
        earlierChoices.put(question.code(), choices);
        question.choices().forEach(choice -> rules.addAll(choice.adds()));
        if (choices.isEmpty() || !question.adds().isEmpty()) {
          problems.add(place + ": needs choices, and only its choices can add operations");
        }
      } else if (question.unit() == null
          || question.min() == null
          || question.max() == null
          || question.decimals() == null
          || question.max().compareTo(question.min()) < 0
          || !question.choices().isEmpty()) {
        problems.add(place + ": a number needs unit, min, max and decimals, and has no choices");
      }
      for (Rule rule : rules) {
        known(place, "operation", rule.operation(), operations, problems);
        rule.times().forEach(code -> known(place, "number question", code, numbers, problems));
      }
    }
  }

  private static <T> Set<String> codes(
      String place, List<T> entries, Function<T, String> code, List<String> problems) {
    Set<String> codes = new HashSet<>();
    for (T entry : entries) {
      if (!codes.add(code.apply(entry))) {
        problems.add(place + ": " + code.apply(entry) + " appears twice");
      }
    }
    return codes;
  }

  private static void known(
      String place, String kind, String code, Set<String> known, List<String> problems) {
    if (!known.contains(code)) {
      problems.add(place + ": unknown " + kind + " " + code);
    }
  }
}
