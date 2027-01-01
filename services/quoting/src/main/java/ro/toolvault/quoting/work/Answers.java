package ro.toolvault.quoting.work;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import ro.toolvault.quoting.external.JobType.Choice;
import ro.toolvault.quoting.external.JobType.Condition;
import ro.toolvault.quoting.external.JobType.Question;
import ro.toolvault.quoting.external.JobType.QuestionType;
import ro.toolvault.quoting.external.JobType.Rule;
import ro.toolvault.shared.error.ApiError;
import ro.toolvault.shared.error.ApiException;

/** The checked answers to the questions of a job type. */
final class Answers {

  private static final int MAX_LENGTH = 50;

  private final Map<String, String> texts = new LinkedHashMap<>();
  private final Map<String, BigDecimal> numbers = new HashMap<>();
  private final List<Rule> rules = new ArrayList<>();
  private final List<ApiError.Field> problems = new ArrayList<>();

  /**
   * Leaves out answers to questions that aren't asked, because a form can still have them after the
   * user changed an earlier answer.
   *
   * @throws ApiException listing every answer that is wrong or missing
   */
  Answers(List<Question> questions, Map<String, String> given) {
    Set<String> unknown = new HashSet<>(given.keySet());
    for (Question question : questions) {
      unknown.remove(question.code());
      if (isAsked(question.showWhen())) {
        check(question, given.get(question.code()));
      }
    }
    unknown.stream().sorted().forEach(code -> problem(code, "unknown"));
    if (!problems.isEmpty()) {
      throw ApiException.invalidFields(problems);
    }
  }

  Map<String, String> texts() {
    return texts;
  }

  /** What the answers add, in the order of the questions. */
  List<Rule> rules() {
    return rules;
  }

  /** Zero if a number the quantity depends on has no answer. */
  BigDecimal quantityOf(Rule rule) {
    BigDecimal quantity = rule.quantity();
    for (String question : rule.times()) {
      quantity = quantity.multiply(numbers.getOrDefault(question, BigDecimal.ZERO));
    }
    return quantity;
  }

  /** An earlier question that wasn't asked itself has no answer here. */
  private boolean isAsked(Condition condition) {
    if (condition == null) {
      return true;
    }
    String answer = texts.get(condition.question());
    return answer != null && condition.choices().contains(answer);
  }

  private void check(Question question, String answer) {
    if (answer == null || answer.isBlank()) {
      if (question.required()) {
        problem(question.code(), "required");
      }
    } else if (answer.length() > MAX_LENGTH) {
      problem(question.code(), "tooLong");
    } else if (question.type() == QuestionType.CHOICE) {
      checkChoice(question, answer);
    } else {
      checkNumber(question, answer);
    }
  }

  private void checkChoice(Question question, String answer) {
    Optional<Choice> choice =
        question.choices().stream().filter(known -> known.code().equals(answer)).findFirst();
    if (choice.isEmpty()) {
      problem(question.code(), "invalidFormat");
      return;
    }
    texts.put(question.code(), answer);
    rules.addAll(choice.get().adds());
  }

  private void checkNumber(Question question, String answer) {
    BigDecimal number;
    try {
      number = new BigDecimal(answer.strip());
    } catch (NumberFormatException exception) {
      problem(question.code(), "invalidFormat");
      return;
    }
    if (number.compareTo(question.min()) < 0) {
      problem(question.code(), "tooSmall");
    } else if (number.compareTo(question.max()) > 0) {
      problem(question.code(), "tooLarge");
    } else if (number.stripTrailingZeros().scale() > question.decimals()) {
      problem(question.code(), "tooManyDecimals");
    } else {
      number = number.setScale(question.decimals());
      texts.put(question.code(), number.toPlainString());
      numbers.put(question.code(), number);
      rules.addAll(question.adds());
    }
  }

  private void problem(String question, String code) {
    problems.add(new ApiError.Field("answers." + question, code));
  }
}
