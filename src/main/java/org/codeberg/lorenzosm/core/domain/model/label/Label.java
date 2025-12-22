/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.label;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.OneToMany;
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
import org.codeberg.lorenzosm.common.domain.model.events.DomainEvent;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelException;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"name", "space_id"}))
@NamedEntityGraph(
    name = Label.WITH_SPACE_AND_LABELS,
    attributeNodes = {
        @NamedAttributeNode(value = "space"),
        @NamedAttributeNode(value = "parentLabel"),
        @NamedAttributeNode(value = "childrenLabels")
    })
public class Label extends AggregateRoot<LabelId, DomainEvent<LabelId>> {

  static final String WITH_SPACE_AND_LABELS = "graph.Label.withSpaceAndLabels";

  @Embedded
  private @NotNull LabelId labelId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private Space space;

  @Embedded
  private @NotNull LabelName name;

  @Embedded
  private LabelDescription description;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  // TODO: usageCount

  @ManyToOne(fetch = FetchType.LAZY)
  private Label parentLabel;

  @OneToMany(
      fetch = FetchType.LAZY,
      mappedBy = Label_.PARENT_LABEL,
      cascade = CascadeType.ALL,
      orphanRemoval = true
  )
  private @NotNull Set<Label> childrenLabels;

  protected Label() {}

  private Label(Builder builder) {
    labelId = Objects.requireNonNull(builder.labelId);
    space = Objects.requireNonNull(builder.space);
    name = Objects.requireNonNull(builder.name);
    description = builder.description;
    createdAt = Objects.requireNonNull(builder.createdAt);
    parentLabel = builder.parentLabel;
    childrenLabels = new HashSet<>(builder.childrenLabels);
  }

  public static Builder newBuilder(
      @Nonnull LabelId labelId,
      @Nonnull Space space,
      @Nonnull LabelName name) {
    return new Builder(labelId, space, name);
  }

  public boolean addChild(@Nonnull Label label) {
    if (this.equals(label)) {
      throw LabelException.ofCannotAddChildLabelToItself();
    }
    if (label.parentLabel != null) {
      throw LabelException.ofCannotHaveMultipleParents();
    }
    label.parentLabel = this;
    return childrenLabels.add(label);
  }

  public boolean removeChild(@Nonnull Label label) {
    if (this.equals(label)) {
      throw LabelException.ofCannotRemoveLabelFromItself();
    }
    label.parentLabel = null;
    return childrenLabels.remove(label);
  }

  public void changeDescription(@Nullable LabelDescription description) {
    this.description = description;
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  public boolean hasParent() {
    return parentLabel != null;
  }

  public @Nullable Label getParentLabel() {
    return parentLabel;
  }

  public @Nonnull LabelId getLabelId() {
    return labelId;
  }

  public @Nonnull LabelName getName() {
    return name;
  }

  public @Nullable LabelDescription getDescription() {
    return description;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull Set<Label> getChildrenLabels() {
    return Set.copyOf(childrenLabels);
  }

  public enum LoadStrategy implements EntityLoadStrategy<Label> {
    /** Load the label alongside the space it belongs to and the directly related labels. */
    LOAD_WITH_SPACE_AND_LABELS(WITH_SPACE_AND_LABELS);

    private final String strategyId;

    LoadStrategy(@Nonnull String strategyId) {this.strategyId = strategyId;}

    @Override
    public @Nonnull String strategyId() {
      return strategyId;
    }
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Label label)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(labelId, label.labelId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), labelId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Label.class.getSimpleName() + "[", "]")
        .add("labelId=" + labelId)
        .toString();
  }

  public static final class Builder {

    private final LabelId labelId;
    private final Space space;
    private final LabelName name;
    private final Instant createdAt;

    private LabelDescription description = null;
    private Label parentLabel = null;
    private Set<Label> childrenLabels = new HashSet<>();

    private Builder(@Nonnull LabelId labelId, @Nonnull Space space, @Nonnull LabelName name) {
      this.labelId = labelId;
      this.space = space;
      this.name = name;
      this.createdAt = Instant.now();
    }

    public Builder description(@Nullable LabelDescription description) {
      this.description = description;
      return this;
    }

    public Builder parentLabel(@Nullable Label parentLabel) {
      this.parentLabel = parentLabel;
      return this;
    }

    public Label build() {
      return new Label(this);
    }
  }
}
