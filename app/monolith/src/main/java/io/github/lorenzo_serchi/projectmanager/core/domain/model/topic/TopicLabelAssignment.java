/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import java.util.NoSuchElementException;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DbConstraints;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicLabelAssignment.TopicLabelAssignmentId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicLabelAssignment_.TopicLabelAssignmentId_;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_TOPIC_LABEL_ASSIGNMENT_TOPIC_ID_LABEL_ID,
            columnNames = {"topic_id", "label_id"}))
public class TopicLabelAssignment implements BaseEntity<TopicLabelAssignmentId> {

  @EmbeddedId private @NotNull TopicLabelAssignment.TopicLabelAssignmentId topicLabelAssignmentId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "topic_id")
  @MapsId(TopicLabelAssignmentId_.TOPIC_ID)
  private @NotNull Topic topic;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "label_id")
  @MapsId(TopicLabelAssignmentId_.LABEL_ID)
  private @NotNull Label label;

  protected TopicLabelAssignment() {}

  public TopicLabelAssignment(@Nonnull Topic topic, @Nonnull Label label) {
    this.topic = Objects.requireNonNull(topic);
    this.label = Objects.requireNonNull(label);
    this.topicLabelAssignmentId = new TopicLabelAssignmentId(topic.getId(), label.getId());
  }

  public @Nonnull Topic getTopic() {
    return topic;
  }

  public @Nonnull Label getLabel() {
    return label;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), topicLabelAssignmentId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TopicLabelAssignment that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(topicLabelAssignmentId, that.topicLabelAssignmentId);
  }

  @Override
  public @Nullable TopicLabelAssignmentId getId() {
    return topicLabelAssignmentId;
  }

  @Override
  public @Nonnull TopicLabelAssignmentId getIdNonNull() {
    if (topicLabelAssignmentId == null) {
      throw new NoSuchElementException("Topic label assignment identifier not set");
    }
    return topicLabelAssignmentId;
  }

  @Embeddable
  public record TopicLabelAssignmentId(
      // the ids are potentially null at creation, before either Resource or Label are persisted
      @Column(name = "topic_id", nullable = false, insertable = false, updatable = false) @Nullable
          Long topicId,
      @Column(name = "label_id", nullable = false, insertable = false, updatable = false) @Nullable
          Long labelId) {}
}
