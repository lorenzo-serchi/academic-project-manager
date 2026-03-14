/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.faq;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.faq.events.FaqEvent;
import org.codeberg.lorenzosm.core.domain.model.faq.exceptions.FaqException;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"question", "space_id"}))
@NamedEntityGraph(name = Faq.WITH_SPACE, attributeNodes = @NamedAttributeNode(value = "space"))
@NamedEntityGraph(
    name = Faq.WITH_SPACE_AND_LABELS,
    attributeNodes = {@NamedAttributeNode(value = "space"), @NamedAttributeNode(value = "labels")})
public class Faq extends AggregateRoot<FaqId, FaqEvent> {

  static final String WITH_SPACE = "graph.Faq.withSpace";
  static final String WITH_SPACE_AND_LABELS = "graph.Faq.withSpaceAndLabels";
  private static final byte LABEL_COUNT_LIMIT = 5;

  @Embedded
  private @NotNull FaqId faqId;

  @Embedded
  private @NotNull FaqQuestion question;

  @Embedded
  private @NotNull FaqAnswer answer;

  private boolean drafted;

  // FIXME: [performance] unidirectional (separate join table)
  @ManyToMany
  @JoinTable(
      name = "faq_label",
      joinColumns = @JoinColumn(name = "faq_id", nullable = false),
      inverseJoinColumns = @JoinColumn(name = "label_id", nullable = false))
  private @NotNull Set<Label> labels;

  private int labelCount;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @NotNull
  @PastOrPresent
  private Instant modifiedAt;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Space space;

  protected Faq() {}

  private Faq(@Nonnull Builder builder) {
    faqId = Objects.requireNonNull(builder.faqId);
    question = Objects.requireNonNull(builder.question);
    answer = Objects.requireNonNull(builder.answer);
    drafted = builder.drafted;
    space = Objects.requireNonNull(builder.space);
    labels = new HashSet<>(builder.labels);
    labelCount = builder.labelCount;
    createdAt = Objects.requireNonNull(builder.createdAt);
    modifiedAt = Objects.requireNonNull(builder.modifiedAt);
  }

  public static Builder newBuilder(
      @Nonnull FaqId faqId,
      @Nonnull FaqQuestion question,
      @Nonnull FaqAnswer answer,
      @Nonnull Space space) {
    return new Builder(faqId, question, answer, space);
  }

  public void changeQuestion(@Nonnull FaqQuestion question) {
    this.question = question;
  }

  public void changeAnswer(@Nonnull FaqAnswer answer) {
    this.answer = answer;
  }

  public void addLabel(@Nonnull Label label) {
    if (labelCount == LABEL_COUNT_LIMIT) {
      throw FaqException.ofLabelLimitReached(LABEL_COUNT_LIMIT);
    }
    if (labels.contains(label)) {
      throw FaqException.ofLabelAlreadyAssigned(label.getLabelId());
    }
    labels.add(label);
    labelCount++;
  }

  public void removeLabel(@Nonnull Label label) {
    labels.remove(label);
    labelCount--;
  }

  public @Nonnull FaqId getFaqId() {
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

  public @Nonnull Instant getModifiedAt() {
    return modifiedAt;
  }

  public boolean isDrafted() {
    return drafted;
  }

  public @Nonnull Set<Label> getLabels() {
    return Set.copyOf(labels);
  }

  public @Nonnull Space getSpace() {
    return space;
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

  public enum LoadStrategy implements EntityLoadStrategy<Faq> {
    /** Load the faq alongside its space. */
    LOAD_WITH_SPACE(WITH_SPACE),

    /** Load the faq alongside its space and assigned labels. */
    LOAD_WITH_SPACE_AND_LABELS(WITH_SPACE_AND_LABELS);

    private final String strategyId;

    LoadStrategy(@Nonnull String strategyId) {
      this.strategyId = strategyId;
    }

    @Override
    public @Nonnull String strategyId() {
      return strategyId;
    }
  }

  public static final class Builder {

    private final FaqId faqId;
    private final FaqQuestion question;
    private final FaqAnswer answer;
    private final Space space;
    private final Instant createdAt;
    private final Instant modifiedAt;

    private Set<Label> labels = new HashSet<>();
    private int labelCount = 0;
    private boolean drafted = true;

    private Builder(
        @Nonnull FaqId faqId,
        @Nonnull FaqQuestion question,
        @Nonnull FaqAnswer answer,
        @Nonnull Space space) {
      this.faqId = faqId;
      this.question = question;
      this.answer = answer;
      this.space = space;
      this.createdAt = Instant.now();
      this.modifiedAt = createdAt;
    }

    public Builder drafted(boolean drafted) {
      this.drafted = drafted;
      return this;
    }

    public Builder labels(@Nonnull Set<Label> labels) {
      this.labels = labels;
      this.labelCount = labels.size();
      return this;
    }

    public Faq build() {
      return new Faq(this);
    }
  }
}
