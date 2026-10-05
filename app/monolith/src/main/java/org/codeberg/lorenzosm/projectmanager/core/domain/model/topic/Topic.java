/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.topic;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.events.TopicEventFactory.labelAssigned;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.events.TopicEventFactory.labelRemoved;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.events.TopicEventFactory.topicCreated;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskException.TaskError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicException.TopicError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.events.TopicEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt_;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_TOPIC_TITLE_ASSIGNMENT_ID,
            columnNames = {"title", "assignment_id"}))
public class Topic extends AggregateRoot<TopicIdExt, TopicEvent> {

  public static final int MAX_LABELS = 15;
  public static final int MAX_MESSAGES = 200;

  // Domain Assertions
  public static final DomainAssertion<Topic> titleChange =
      (topic, runner) -> {
        if (topic.locked) {
          runner.addException(TopicException::ofTitleNotChangeableOfLockedTopic);
        }
      };

  public static final DomainAssertion<Topic> bodyChange =
      (topic, runner) -> {
        if (topic.locked) {
          runner.addException(TopicException::ofBodyNotChangeableOfLockedTopic);
        }
      };

  public static final DomainAssertion<Topic> urgencyChange =
      (topic, runner) -> {
        // nothing about a topic stops its urgency from being changed
      };

  public static final DomainAssertion<Topic> locking =
      (topic, runner) -> {
        if (topic.locked) {
          runner.addException(TopicException::ofAlreadyLocked);
        }
      };

  public static final DomainAssertion<Topic> unLocking =
      (topic, runner) -> {
        if (!topic.locked) {
          runner.addException(TopicException::ofAlreadyUnlocked);
        }
      };

  public static final DomainAssertion<Topic> labelAddition =
      (topic, runner) -> {
        if (topic.labelsCount == MAX_LABELS) {
          runner.addException(TopicException.ofLabelsLimitReached(MAX_LABELS));
        }
      };

  public static final DomainAssertion<Topic> labelRemoval =
      (topic, runner) -> {
        // nothing about a topic stops labels from being removed
      };

  public static final DomainAssertion<Topic> tombstoning =
      (topic, runner) -> {
        if (topic.tombstonedAt != null) {
          runner.addException(TopicException::ofAlreadyTombstoned);
        }
      };

  @Embedded private @NotNull TopicIdExt topicId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Assignment assignment;

  @Embedded private @NotNull TopicTitle title;

  @Embedded private @NotNull TopicBody body;

  @Enumerated(value = EnumType.ORDINAL)
  private @NotNull TopicUrgency urgency;

  private boolean locked;

  @NotNull @PastOrPresent private Instant createdAt;

  private @PastOrPresent Instant modifiedAt;

  private @PastOrPresent Instant tombstonedAt;

  private @NotNull @PastOrPresent Instant lastActiveAt;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember creator;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserIdExt_.ID, column = @Column(name = "creator_user_id_ext"))
  private @NotNull UserIdExt creatorUserId;

  @Embedded private SearchVector searchVector;

  @OneToMany(mappedBy = TopicLabelAssignment_.TOPIC, cascade = CascadeType.PERSIST)
  private @NotNull Set<TopicLabelAssignment> labelAssignments;

  /** <strong>Consistency note</strong>: this should not be updated directly. */
  private @PositiveOrZero byte labelsCount;

  /** <strong>Consistency note</strong>: this should not be updated directly. */
  private @PositiveOrZero short messagesCount;

  protected Topic() {}

  private Topic(@Nonnull Builder builder) {
    topicId = Objects.requireNonNull(builder.topicId);
    assignment = Objects.requireNonNull(builder.assignment);
    title = Objects.requireNonNull(builder.title);
    body = Objects.requireNonNull(builder.body);
    urgency = Objects.requireNonNull(builder.urgency);
    locked = builder.locked;
    createdAt = Objects.requireNonNull(builder.createdAt);
    modifiedAt = null;
    tombstonedAt = null;
    lastActiveAt = createdAt;
    creator = Objects.requireNonNull(builder.creator);
    creatorUserId = creator.getUserId();
    labelAssignments = new HashSet<>();
    labelsCount = 0;
    messagesCount = 0;
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * task}.
   */
  static @Nonnull Builder newBuilder(
      @Nonnull TopicIdExt topicId,
      @Nonnull Assignment assignment,
      @Nonnull TopicTitle title,
      @Nonnull TopicBody body,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return new Builder(topicId, assignment, title, body, creator, now);
  }

  public void changeTitle(@Nonnull TopicTitle updatedTitle, @Nonnull Instant now) {
    titleChange.assertFor(this);
    if (!title.equals(updatedTitle)) {
      title = updatedTitle;
      modifiedAt = now;
    }
  }

  public void changeBody(@Nonnull TopicBody updatedBody, @Nonnull Instant now) {
    bodyChange.assertFor(this);
    if (!body.equals(updatedBody)) {
      body = updatedBody;
      modifiedAt = now;
    }
  }

  public void changeUrgency(@Nonnull TopicUrgency updatedUrgency, @Nonnull Instant now) {
    urgencyChange.assertFor(this);
    if (urgency != updatedUrgency) {
      urgency = updatedUrgency;
      modifiedAt = now;
    }
  }

  public void lock(@Nonnull Instant now) {
    if (locking.isGrantedFor(this, notThrowingOn(TopicError.ALREADY_LOCKED))) {
      locked = true;
      modifiedAt = now;
    }
  }

  public void unlock(@Nonnull Instant now) {
    if (unLocking.isGrantedFor(this, notThrowingOn(TopicError.ALREADY_UNLOCKED))) {
      locked = false;
      modifiedAt = now;
    }
  }

  /**
   * <strong>Consistency note</strong>: the client is expected to update {@code labelsCount}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code assignment} (and its {@code space}) is expected to be loaded.
   *   <li>{@code label} is expected to be loaded with its {@code space}.
   * </ul>
   */
  public @Nonnull TopicLabelAssignment addLabel(@Nonnull Label label, @Nonnull Instant now) {
    final TopicLabelAssignment topicLabelAssignment = doAddLabel(label);
    raiseEvent(labelAssigned(topicLabelAssignment, now));
    return topicLabelAssignment;
  }

  /** <strong>Consistency note</strong>: the client is expected to update {@code labelsCount}. */
  public void removeLabel(@Nonnull Label label, @Nonnull Instant now) {
    labelRemoval.assertFor(this);
    raiseEvent(labelRemoved(this, label, now));
  }

  /**
   * @return {@code true} iff the topic was tombstoned as a result of this action.
   */
  public boolean tombstone(@Nonnull Instant now) {
    if (tombstoning.isGrantedFor(this, notThrowingOn(TaskError.ALREADY_TOMBSTONED))) {
      tombstonedAt = now;
      return true;
    }
    return false;
  }

  public @Nonnull TopicIdExt getTopicId() {
    return topicId;
  }

  public @Nonnull Assignment getAssignment() {
    return assignment;
  }

  public @Nonnull TopicTitle getTitle() {
    return title;
  }

  public @Nonnull TopicBody getBody() {
    return body;
  }

  public @Nonnull TopicUrgency getUrgency() {
    return urgency;
  }

  public boolean isLocked() {
    return locked;
  }

  /**
   * <strong>Performance note</strong>: {@code labelAssignments} are expected to be loaded with
   * their {@code label}.
   */
  public @Nonnull Set<Label> getLabels() {
    return labelAssignments.stream()
        .map(TopicLabelAssignment::getLabel)
        .collect(Collectors.toSet());
  }

  /**
   * Sets the {@code labels} of the topic in an all-or-nothing fashion.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code assignment} (and its {@code space}) is expected to be loaded.
   *   <li>{@code labels} are expected to be loaded with their {@code space}.
   * </ul>
   *
   * @throws TopicException if any of the {@code labels} could not be added.
   */
  private void setLabels(@Nonnull Set<Label> labels) {
    labelAssignments = labels.stream().map(this::doAddLabel).collect(Collectors.toSet());
    labelsCount = MathUtil.toByteExact(labelAssignments.size());
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nullable Instant getModifiedAt() {
    return modifiedAt;
  }

  public @Nonnull Instant getLastActiveAt() {
    return lastActiveAt;
  }

  public @Nonnull SpaceMember getCreator() {
    return creator;
  }

  public @Nonnull UserIdExt creatorUserId() {
    return creatorUserId;
  }

  public int getMessagesCount() {
    return messagesCount;
  }

  /**
   * <strong>Consistency note</strong>: the client is expected to update {@code labelsCount}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code assignment} (and its {@code space}) is expected to be loaded.
   *   <li>{@code label} is expected to be loaded with its {@code space}.
   * </ul>
   *
   * @throws TopicException if the label cannot be added
   */
  private @Nonnull TopicLabelAssignment doAddLabel(@Nonnull Label label) {
    labelAddition.assertFor(this);
    if (!assignment.getSpace().equals(label.getSpace())) {
      throw TopicException.ofLabelAndTopicBelongToDifferentSpaces();
    }
    return new TopicLabelAssignment(this, label);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), topicId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Topic topic)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(topicId, topic.topicId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Topic.class.getSimpleName() + "[", "]")
        .add("topicId=" + topicId)
        .toString();
  }

  public enum TopicLoadableField implements EntityLoadableField {
    ASSIGNMENT,
    ASSIGNMENT_SPACE,
    LABELS,
    CREATOR,
    CREATOR_USER,
  }

  public static final class Builder {

    private final TopicIdExt topicId;
    private final Assignment assignment;
    private final TopicTitle title;
    private final TopicBody body;
    private final Instant createdAt;
    private final SpaceMember creator;
    private TopicUrgency urgency = TopicUrgency.NORMAL;
    private boolean locked = false;
    private Set<Label> labels = new HashSet<>();

    /**
     * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its
     * {@code task}.
     */
    private Builder(
        @Nonnull TopicIdExt topicId,
        @Nonnull Assignment assignment,
        @Nonnull TopicTitle title,
        @Nonnull TopicBody body,
        @Nonnull SpaceMember creator,
        @Nonnull Instant now) {
      this.topicId = topicId;
      this.assignment = assignment;
      this.title = title;
      this.body = body;
      this.createdAt = now;
      this.creator = creator;
    }

    public Builder locked(boolean locked) {
      this.locked = locked;
      return this;
    }

    public Builder urgency(@Nonnull TopicUrgency urgency) {
      this.urgency = urgency;
      return this;
    }

    /**
     * Adds the {@code labels} to the topic in an all-or-nothing fashion. If any label could not be
     * added, then none are.
     *
     * <p><strong>Performance notes</strong>:
     *
     * <ul>
     *   <li>{@code assignment} of the topic is expected to be loaded with its {@code space}.
     *   <li>{@code labels} are expected to be loaded with their {@code space}.
     * </ul>
     */
    public Builder labels(@Nonnull Set<Label> labels) {
      this.labels = labels;
      return this;
    }

    /**
     * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its
     * {@code task}.
     */
    public @Nonnull Topic build() {
      final Topic topic = new Topic(this);
      topic.setLabels(labels);
      topic.raiseEvent(topicCreated(topic));
      return topic;
    }
  }
}
