/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.label;

import static java.util.Collections.emptySet;
import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.label.events.LabelEventFactory.labelCreated;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.label.events.LabelEventFactory.labelTombstoned;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PostLoad;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DbConstraints;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.tree.AbstractTreeNode;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.tree.TreeNode;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelException.LabelError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.events.LabelEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_LABEL_NAME_SPACE_ID_TOMBSTONED_AT,
            columnNames = {"name", "space_id", "tombstoned_at"}))
public class Label extends AbstractTreeNode<Label, LabelIdExt, LabelEvent>
    implements TreeNode<Label> {

  public static final int MAX_DEPTH = 10;
  public static final int MAX_CHILDREN = 30;

  // Domain Assertions
  public static final DomainAssertion<Label> nameChange =
      (label, runner) -> {
        // nothing about a label stops its name from being changed
      };

  public static final DomainAssertion<Label> descriptionChange =
      (label, runner) -> {
        // nothing about a label stops its description from being changed
      };

  public static final DomainAssertion<Label> colorChange =
      (label, runner) -> {
        // nothing about a label stops its color from being changed
      };

  public static final DomainAssertion<Label> tombstoning =
      (label, runner) -> {
        if (label.tombstonedAt != null) {
          runner.addException(LabelException.ofAlreadyTombstoned());
        }
      };

  @Embedded private @NotNull LabelIdExt labelId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private Space space;

  /**
   * <strong>Note</strong>: this field should always be set based on the parent class's 'name'
   * field.
   */
  @Transient private LabelName labelName;

  @Embedded private @NotNull LabelDescription description;

  @Embedded private @NotNull LabelColor color;

  private @NotNull @PastOrPresent Instant createdAt;

  // TODO [feature] label statistics (e.g., counts per type of entity - resources/faqs/tasks/topics)
  //  Since no business rule exists for them, they can be eventually consistent.

  @ManyToOne(fetch = FetchType.LAZY)
  private Label parentLabel;

  private @PastOrPresent Instant modifiedAt;

  private @PastOrPresent Instant tombstonedAt;

  protected Label() {}

  /** <strong>Performance note</strong> */
  private Label(@Nonnull Builder builder) {
    super(builder.name.getText());
    labelId = Objects.requireNonNull(builder.labelId);
    space = Objects.requireNonNull(builder.space);
    initializeName();
    description = Objects.requireNonNull(builder.description);
    color = builder.color;
    createdAt = Objects.requireNonNull(builder.createdAt);
    modifiedAt = null;
    tombstonedAt = null;
  }

  static @Nonnull Builder newBuilder(
      @Nonnull LabelIdExt labelId,
      @Nonnull Space space,
      @Nonnull LabelName name,
      @Nonnull LabelDescription description,
      @Nonnull Instant now) {
    return new Builder(labelId, space, name, description, now);
  }

  public void changeName(
      @Nonnull LabelName updatedName, @Nonnull Set<Label> descendants, @Nonnull Instant now) {
    nameChange.assertFor(this);
    if (!labelName.equals(updatedName)) {
      moveTreeNode(
          this,
          parentLabel,
          updatedName.asDefaultTreeNodeName(),
          descendants,
          emptySet(),
          () -> modifiedAt = now);
    }
  }

  public void changeDescription(
      @Nonnull LabelDescription updatedDescription, @Nonnull Instant now) {
    descriptionChange.assertFor(this);
    if (!descriptionChange.equals(updatedDescription)) {
      description = updatedDescription;
      modifiedAt = now;
    }
  }

  public void changeColor(@Nonnull LabelColor updatedColor, @Nonnull Instant now) {
    colorChange.assertFor(this);
    if (!color.equals(updatedColor)) {
      color = updatedColor;
      modifiedAt = now;
    }
  }

  /**
   * @return {@code true} iff the label was tombstoned as a result of this action.
   */
  public boolean tombstone(@Nonnull Set<Label> descendants, @Nonnull Instant now) {
    if (tombstoning.isGrantedFor(this, notThrowingOn(LabelError.ALREADY_TOMBSTONED))) {
      tombstonedAt = now;
      synchronize(this, descendants);
      raiseEvent(labelTombstoned(this, tombstonedAt));
      return true;
    }
    return false;
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  public @Nonnull LabelIdExt getLabelId() {
    return labelId;
  }

  @Override
  public @Nonnull LabelName getName() {
    return labelName;
  }

  @Override
  protected void syncWithParent(@Nonnull Label parent) {
    tombstonedAt = parent.tombstonedAt;
  }

  @Override
  protected @Nonnull DomainAssertion<Label> getChildrenAdditionAssertionInternal() {
    return (label, runner) -> {
      // FIXME [deletion] what about tombstoned labels
      // nothing about a label stops children from being added
    };
  }

  @Override
  protected int getMaxChildren() {
    return MAX_CHILDREN;
  }

  @Override
  protected int getMaxDepth() {
    return MAX_DEPTH;
  }

  @Override
  public @Nullable Label getParent() {
    return parentLabel;
  }

  @Override
  protected void setParent(@Nullable Label parent) {
    if (parent != null && !parent.getSpace().equals(space)) {
      throw LabelException.ofParentHasDifferentSpace();
    }
    parentLabel = parent;
  }

  @Override
  protected @Nonnull LabelException onMaxDepthReached(int maxDepth) {
    return LabelException.ofDepthLimitReached(maxDepth);
  }

  @Override
  protected @Nonnull LabelException onMaxChildrenReached(int maxChildren) {
    return LabelException.ofChildrenLimitReached(maxChildren);
  }

  @Override
  protected void onNameChanged() {
    labelName = LabelName.of(super.getNameInternal());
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

  public @Nullable Instant getModifiedAt() {
    return modifiedAt;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), labelId);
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
  public String toString() {
    return new StringJoiner(", ", Label.class.getSimpleName() + "[", "]")
        .add("labelId=" + labelId)
        .toString();
  }

  @PostLoad
  private void initializeName() {
    this.labelName = LabelName.of(super.getNameInternal());
  }

  public enum LabelLoadableField implements EntityLoadableField {
    SPACE,
    PARENT
  }

  public static final class Builder {

    private final LabelIdExt labelId;
    private final Space space;
    private final LabelName name;
    private final LabelDescription description;
    private final Instant createdAt;
    private LabelColor color;
    private Label parentLabel = null;

    private Builder(
        @Nonnull LabelIdExt labelId,
        @Nonnull Space space,
        @Nonnull LabelName name,
        @Nonnull LabelDescription description,
        @Nonnull Instant now) {
      this.labelId = labelId;
      this.space = space;
      this.name = name;
      this.description = description;
      this.createdAt = now;
    }

    public Builder color(@Nullable LabelColor color) {
      this.color = color;
      return this;
    }

    public Builder parentLabel(@Nullable Label parentLabel) {
      this.parentLabel = parentLabel;
      return this;
    }

    public @Nonnull Label build() {
      if (color == null) {
        color = LabelColor.ofRandom();
      }
      final Label label = new Label(this);
      AbstractTreeNode.moveTreeNode(label, parentLabel, null, emptySet(), emptySet());
      label.raiseEvent(labelCreated(label, label.getCreatedAt()));
      return label;
    }
  }
}
