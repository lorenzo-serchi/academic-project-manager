/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.milestone;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.events.DomainEvent;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.Task;

@Entity
public class Milestone extends AggregateRoot<MilestoneId, DomainEvent<MilestoneId>> {

  @Embedded
  private @NotNull MilestoneId milestoneId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Task task;

  @Embedded
  private @NotNull MilestoneTitle title;

  @Embedded
  private @NotNull MilestoneDescription description;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember creator;

  protected Milestone(){}

  public Milestone(
      @Nonnull MilestoneId milestoneId,
      @Nonnull Task task,
      @Nonnull MilestoneTitle title,
      @Nonnull MilestoneDescription description,
      @Nonnull SpaceMember creator) {
    this.milestoneId = Objects.requireNonNull(milestoneId);
    this.task = Objects.requireNonNull(task);
    this.title = Objects.requireNonNull(title);
    this.description = Objects.requireNonNull(description);
    this.createdAt = Instant.now();
    this.creator = Objects.requireNonNull(creator);
  }

  public @Nonnull MilestoneId getMilestoneId() {
    return milestoneId;
  }

  public @Nonnull Task getTask() {
    return task;
  }

  public @Nonnull MilestoneTitle getTitle() {
    return title;
  }

  public @Nonnull MilestoneDescription getDescription() {
    return description;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull SpaceMember getCreator() {
    return creator;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Milestone milestone)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(milestoneId, milestone.milestoneId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), milestoneId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Milestone.class.getSimpleName() + "[", "]")
        .add("milestoneId=" + milestoneId)
        .toString();
  }
}
