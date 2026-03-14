/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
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
import jakarta.persistence.MapKey;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.EntityField;
import org.codeberg.lorenzosm.common.domain.model.events.DomainEvent;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelException;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelExistsException;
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
@NamedEntityGraph(name = Label.WITH_SPACE, attributeNodes = @NamedAttributeNode(value = "space"))
public class Label extends AggregateRoot<LabelId, DomainEvent<LabelId>> {

  static final String WITH_SPACE_AND_LABELS = "graph.Label.withSpaceAndLabels";
  static final String WITH_SPACE = "graph.Label.withSpace";

  @Embedded
  private @NotNull LabelId labelId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private Space space;

  @Embedded
  private @NotNull LabelName name;

  @Embedded
  private @NotNull LabelDescription description;

  @Embedded
  private @NotNull LabelColor color;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @NotNull
  @PastOrPresent
  private Instant modifiedAt;

  // TODO: usageCount

  @ManyToOne(fetch = FetchType.LAZY)
  private Label parentLabel;

  @OneToMany(
      fetch = FetchType.LAZY,
      mappedBy = Label_.PARENT_LABEL,
      cascade = CascadeType.ALL,
      orphanRemoval = true)
  @MapKey(name = Label_.LABEL_ID)
  private @NotNull Map<LabelId, Label> childrenLabels;

  private int childrenCount;

  protected Label() {}

  private Label(Builder builder) {
    labelId = Objects.requireNonNull(builder.labelId);
    space = Objects.requireNonNull(builder.space);
    name = Objects.requireNonNull(builder.name);
    description = Objects.requireNonNull(builder.description);
    color = builder.color;
    createdAt = Objects.requireNonNull(builder.createdAt);
    modifiedAt = Objects.requireNonNull(builder.modifiedAt);
    parentLabel = builder.parentLabel;
    childrenLabels =
        builder.childrenLabels.stream()
            .collect(Collectors.toMap(Label::getLabelId, Function.identity()));
    childrenCount = builder.childrenCount;
  }

  static Builder newBuilder(
      @Nonnull LabelId labelId,
      @Nonnull Space space,
      @Nonnull LabelName name,
      @Nonnull LabelDescription description) {
    return new Builder(labelId, space, name, description);
  }

  public void addChild(@Nonnull Label label) {
    ensureNoCycle(label);
    if (this.equals(label)) {
      throw LabelException.ofCannotAddChildLabelToItself();
    }
    if (label.parentLabel != null) {
      throw LabelException.ofCannotHaveMultipleParents();
    }
    if (childrenLabels.get(label.labelId) != null) {
      throw LabelExistsException.ofChildLabelAlreadyExists();
    }
    label.parentLabel = this;
    childrenLabels.put(label.labelId, label);
    childrenCount++;
  }

  private void ensureNoCycle(@Nonnull Label label) {
    Label parent = this.parentLabel;
    while (parent != null) {
      if (parent.equals(label)) {
        throw LabelException.ofLabelHierarchyCycleDetected();
      }
      parent = parent.parentLabel;
    }
  }

  public void removeChild(@Nonnull Label label) {
    if (this.equals(label)) {
      throw LabelException.ofCannotRemoveLabelFromItself();
    }
    label.parentLabel = null;
    childrenLabels.remove(label.getLabelId());
    childrenCount--;
  }

  public void changeDescription(@Nonnull LabelDescription description) {
    this.description = description;
    this.modifiedAt = Instant.now();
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

  public @Nonnull LabelDescription getDescription() {
    return description;
  }

  public @Nonnull LabelColor getColor() {
    return color;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull Instant getModifiedAt() {
    return modifiedAt;
  }

  public @Nonnull Set<Label> getChildrenLabels() {
    return Set.copyOf(childrenLabels.values());
  }

  public int getChildrenCount() {
    return childrenCount;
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

  public enum Field implements EntityField<Label> {
    CHILDREN_LABELS
  }

  public enum LoadStrategy implements EntityLoadStrategy<Label> {
    /** Load the label alongside the space it belongs to and the directly related labels. */
    LOAD_WITH_SPACE_AND_LABELS(WITH_SPACE_AND_LABELS),

    /** Load the label alongside the space it belongs to. */
    LOAD_WITH_SPACE(WITH_SPACE);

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

    private final LabelId labelId;
    private final Space space;
    private final LabelName name;
    private final LabelDescription description;
    private final Instant createdAt;
    private final Instant modifiedAt;

    private final Label parentLabel = null;
    private final Set<Label> childrenLabels = new HashSet<>();
    private final int childrenCount = 0;
    private LabelColor color;

    private Builder(
        @Nonnull LabelId labelId,
        @Nonnull Space space,
        @Nonnull LabelName name,
        @Nonnull LabelDescription description) {
      this.labelId = labelId;
      this.space = space;
      this.name = name;
      this.description = description;
      this.createdAt = Instant.now();
      this.modifiedAt = createdAt;
    }

    public Builder color(@Nullable LabelColor color) {
      this.color = color;
      return this;
    }

    public Label build() {
      if (color == null) {
        color = LabelColor.ofRandom();
      }
      return new Label(this);
    }
  }
}
