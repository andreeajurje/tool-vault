package ro.toolvault.catalogue;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;
import ro.toolvault.shared.Unit;

@Entity
class Question {

  @Embeddable
  record QuestionChoice(String code, LocalizedText name) {}

  /**
   * @param choice the choice that adds the operation, null when any answer does
   */
  @Embeddable
  record QuestionRule(
      String choice,
      @ManyToOne(fetch = FetchType.LAZY) Operation operation,
      BigDecimal quantity,
      String[] times) {}

  @Id @GeneratedValue private UUID id;
  private String code;
  private LocalizedText name;

  @Enumerated(EnumType.STRING)
  private QuestionDetails.Type type;

  private boolean required;

  @Enumerated(EnumType.STRING)
  private Unit unit;

  private BigDecimal minValue;
  private BigDecimal maxValue;
  private Integer decimals;
  private String showWhenQuestion;
  private String[] showWhenChoices;

  @ElementCollection
  @CollectionTable(name = "question_choice", joinColumns = @JoinColumn(name = "question_id"))
  @OrderColumn(name = "position")
  private List<QuestionChoice> choices = new ArrayList<>();

  @ElementCollection
  @CollectionTable(name = "question_rule", joinColumns = @JoinColumn(name = "question_id"))
  @OrderColumn(name = "position")
  private List<QuestionRule> rules = new ArrayList<>();

  protected Question() {}

  Question(QuestionDetails details, Map<String, Operation> operations) {
    code = details.code();
    name = details.name();
    type = details.type();
    required = details.required();
    unit = details.unit();
    minValue = details.min();
    maxValue = details.max();
    decimals = details.decimals();
    if (details.showWhen() != null) {
      showWhenQuestion = details.showWhen().question();
      showWhenChoices = details.showWhen().choices().toArray(String[]::new);
    }
    addRules(null, details.adds(), operations);
    for (QuestionDetails.Choice choice : details.choices()) {
      choices.add(new QuestionChoice(choice.code(), choice.name()));
      addRules(choice.code(), choice.adds(), operations);
    }
  }

  private void addRules(
      String choice, List<QuestionDetails.Rule> added, Map<String, Operation> operations) {
    for (QuestionDetails.Rule rule : added) {
      rules.add(
          new QuestionRule(
              choice,
              operations.get(rule.operation()),
              rule.quantity(),
              rule.times().toArray(String[]::new)));
    }
  }

  Stream<Operation> operations() {
    return rules.stream().map(QuestionRule::operation);
  }

  QuestionDetails toDetails() {
    return new QuestionDetails(
        code,
        name,
        type,
        required,
        unit,
        minValue,
        maxValue,
        decimals,
        showWhenQuestion == null
            ? null
            : new QuestionDetails.Condition(showWhenQuestion, List.of(showWhenChoices)),
        choices.stream()
            .map(
                choice ->
                    new QuestionDetails.Choice(
                        choice.code(), choice.name(), rulesOf(choice.code())))
            .toList(),
        rulesOf(null));
  }

  private List<QuestionDetails.Rule> rulesOf(String choice) {
    return rules.stream()
        .filter(rule -> Objects.equals(rule.choice(), choice))
        .map(
            rule ->
                new QuestionDetails.Rule(
                    rule.operation().code(), rule.quantity(), List.of(rule.times())))
        .toList();
  }
}
