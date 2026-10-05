/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.faq;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqEventFactory.faqCreated;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqEventFactory.faqDraftedStatusChanged;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqEventFactory.faqTombstoned;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqEventFactory.labelAssigned;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqEventFactory.labelRemoved;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DbConstraints;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.SearchVector;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.common.util.MathUtil;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqException.FaqError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_FAQ_QUESTION_SPACE_ID,
            columnNames = {"question", "space_id"}))
public class Faq extends AggregateRoot<FaqIdExt, FaqEvent> {

  public static final byte MAX_LABELS = 15;

  // Domain Assertions
  public static final DomainAssertion<Faq> questionChange =
      (faq, runner) -> {
        // nothing about a FAQ stops its question from being changed
      };

  public static final DomainAssertion<Faq> answerChange =
      (faq, runner) -> {
        // nothing about a FAQ stops its answer from being changed
      };

  public static final DomainAssertion<Faq> drafting =
      (faq, runner) -> {
        if (faq.drafted) {
          runner.addException(FaqException::ofAlreadyDrafted);
        }
      };

  public static final DomainAssertion<Faq> unDrafting =
      (faq, runner) -> {
        if (!faq.drafted) {
          runner.addException(FaqException::ofAlreadyNotDrafted);
        }
      };

  public static final DomainAssertion<Faq> labelAddition =
      (faq, runner) -> {
        if (faq.labelsCount == MAX_LABELS) {
          runner.addException(FaqException.ofLabelsLimitReached(MAX_LABELS));
        }
      };

  public static final DomainAssertion<Faq> labelRemoval =
      (faq, runner) -> {
        // nothing about a FAQ stops labels from being removed
      };

  public static final DomainAssertion<Faq> tombstoning =
      (faq, runner) -> {
        if (faq.tombstonedAt != null) {
          runner.addException(FaqException::ofAlreadyTombstoned);
        }
      };

  @Embedded private @NotNull FaqIdExt faqId;

  @Embedded private @NotNull FaqQuestion question;

  @Embedded private @NotNull FaqAnswer answer;

  private boolean drafted;

  private @NotNull @PastOrPresent Instant createdAt;

  private @PastOrPresent Instant modifiedAt;

  private @PastOrPresent Instant tombstonedAt;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Space space;

  @OneToMany(mappedBy = FaqLabelAssignment_.FAQ, cascade = CascadeType.PERSIST)
  private @NotNull Set<FaqLabelAssignment> labelAssignments;

  /** <strong>Consistency note</strong>: this should not be updated directly. */
  private @PositiveOrZero byte labelsCount;

  @Embedded private SearchVector searchVector;

  protected Faq() {}

  private Faq(@Nonnull Builder builder) {
    faqId = Objects.requireNonNull(builder.faqId);
    question = Objects.requireNonNull(builder.question);
    answer = Objects.requireNonNull(builder.answer);
    drafted = builder.drafted;
    space = Objects.requireNonNull(builder.space);
    createdAt = Objects.requireNonNull(builder.createdAt);
    modifiedAt = null;
    labelAssignments = new HashSet<>();
    labelsCount = 0;
  }

  static @Nonnull Builder newBuilder(
      @Nonnull FaqIdExt faqId,
      @Nonnull FaqQuestion question,
      @Nonnull FaqAnswer answer,
      @Nonnull Space space,
      @Nonnull Instant now) {
    return new Builder(faqId, question, answer, space, now);
  }

  public void changeQuestion(@Nonnull FaqQuestion updatedQuestion, @Nonnull Instant now) {
    questionChange.assertFor(this);
    if (!question.equals(updatedQuestion)) {
      question = updatedQuestion;
      modifiedAt = now;
    }
  }

  public void changeAnswer(@Nonnull FaqAnswer updatedAnswer, @Nonnull Instant now) {
    answerChange.assertFor(this);
    if (!answer.equals(updatedAnswer)) {
      answer = updatedAnswer;
      modifiedAt = now;
    }
  }

  public void draft(@Nonnull Instant now) {
    if (drafting.isGrantedFor(this, notThrowingOn(FaqError.ALREADY_DRAFTED))) {
      drafted = true;
      modifiedAt = now;
      raiseEvent(faqDraftedStatusChanged(this, now));
    }
  }

  public void unDraft(@Nonnull Instant now) {
    if (unDrafting.isGrantedFor(this, notThrowingOn(FaqError.ALREADY_NOT_DRAFTED))) {
      drafted = false;
      modifiedAt = now;
      raiseEvent(faqDraftedStatusChanged(this, now));
    }
  }

  /**
   * <strong>Consistency note</strong>: the client is expected to update {@code labelsCount}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>the {@code space} is expected to be loaded.
   *   <li>the {@code label} is expected to be loaded with its {@code space}.
   * </ul>
   */
  public @Nonnull FaqLabelAssignment addLabel(@Nonnull Label label, @Nonnull Instant now) {
    final FaqLabelAssignment faqLabelAssignment = doAddLabel(label);
    raiseEvent(labelAssigned(faqLabelAssignment, now));
    return faqLabelAssignment;
  }

  /** <strong>Consistency note</strong>: the client is expected to update {@code labelsCount}. */
  public void removeLabel(@Nonnull Label label, @Nonnull Instant now) {
    labelRemoval.assertFor(this);
    raiseEvent(labelRemoved(this, label, now));
  }

  /**
   * @return {@code true} iff the task was tombstoned as a result of this action.
   */
  public boolean tombstone(@Nonnull Instant now) {
    if (tombstoning.isGrantedFor(this, notThrowingOn(FaqError.ALREADY_TOMBSTONED))) {
      tombstonedAt = now;
      raiseEvent(faqTombstoned(this, now));
      return true;
    }
    return false;
  }

  public @Nonnull FaqIdExt getFaqId() {
    return faqId;
  }

  public @Nonnull FaqQuestion getQuestion() {
    return question;
  }

  public @Nonnull FaqAnswer getAnswer() {
    return answer;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nullable Instant getModifiedAt() {
    return modifiedAt;
  }

  public boolean isDrafted() {
    return drafted;
  }

  /**
   * <strong>Performance note</strong>: {@code labelAssignments} are expected to be loaded with
   * their {@code label}.
   */
  public @Nonnull Set<Label> getLabels() {
    return labelAssignments.stream().map(FaqLabelAssignment::getLabel).collect(Collectors.toSet());
  }

  /**
   * Sets the {@code labels} of the FAQ in an all-or-nothing fashion.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded.
   *   <li>{@code labels} are expected to be loaded with their {@code space}.
   * </ul>
   *
   * @throws FaqException if any of the {@code labels} could not be added.
   */
  private void setLabels(@Nonnull Set<Label> labels) {
    labelAssignments = labels.stream().map(this::doAddLabel).collect(Collectors.toSet());
    labelsCount = MathUtil.toByteExact(labelAssignments.size());
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>the {@code space} is expected to be loaded.
   *   <li>the {@code label} is expected to be loaded with its {@code space}.
   * </ul>
   *
   * @throws FaqException if the label cannot be added
   */
  private @Nonnull FaqLabelAssignment doAddLabel(@Nonnull Label label) {
    labelAddition.assertFor(this);
    if (!space.equals(label.getSpace())) {
      throw FaqException.ofLabelAndFaqHaveDifferentSpace();
    }
    return new FaqLabelAssignment(this, label);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), faqId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Faq faq)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(faqId, faq.faqId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Faq.class.getSimpleName() + "[", "]")
        .add("faqId=" + faqId)
        .toString();
  }

  public enum FaqLoadableField implements EntityLoadableField {
    SPACE,
    LABELS
  }

  public static final class Builder {

    private final FaqIdExt faqId;
    private final FaqQuestion question;
    private final FaqAnswer answer;
    private final Space space;
    private final Instant createdAt;
    private boolean drafted = true;
    private Set<Label> labels = new HashSet<>();

    private Builder(
        @Nonnull FaqIdExt faqId,
        @Nonnull FaqQuestion question,
        @Nonnull FaqAnswer answer,
        @Nonnull Space space,
        @Nonnull Instant now) {
      this.faqId = faqId;
      this.question = question;
      this.answer = answer;
      this.space = space;
      this.createdAt = now;
    }

    public Builder drafted(boolean drafted) {
      this.drafted = drafted;
      return this;
    }

    /**
     * Adds the {@code labels} to the FAQ in an all-or-nothing fashion. If any label could not be
     * added, then none are.
     *
     * <p><strong>Performance note</strong>: {@code labels} are expected to be loaded with their
     * {@code space}.
     */
    public Builder labels(@Nonnull Set<Label> labels) {
      this.labels = labels;
      return this;
    }

    public @Nonnull Faq build() {
      final Faq faq = new Faq(this);
      faq.setLabels(labels);
      faq.raiseEvent(faqCreated(faq, faq.getCreatedAt()));
      return faq;
    }
  }
}
