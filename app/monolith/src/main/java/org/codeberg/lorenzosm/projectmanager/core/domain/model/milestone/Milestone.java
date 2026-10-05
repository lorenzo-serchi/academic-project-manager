/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.milestone;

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
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.DomainEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;

@Entity
public class Milestone extends AggregateRoot<MilestoneIdExt, DomainEvent<MilestoneIdExt>> {

  @Embedded private @NotNull MilestoneIdExt milestoneId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Assignment assignment;

  @Embedded private @NotNull MilestoneTitle title;

  @Embedded private @NotNull MilestoneDescription description;

  private @NotNull @PastOrPresent Instant createdAt;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember creator;

  protected Milestone() {}

  public Milestone(
      @Nonnull MilestoneIdExt milestoneId,
      @Nonnull Assignment assignment,
      @Nonnull MilestoneTitle title,
      @Nonnull MilestoneDescription description,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    this.milestoneId = Objects.requireNonNull(milestoneId);
    this.assignment = Objects.requireNonNull(assignment);
    this.title = Objects.requireNonNull(title);
    this.description = Objects.requireNonNull(description);
    this.createdAt = Objects.requireNonNull(now);
    this.creator = Objects.requireNonNull(creator);
  }

  public @Nonnull MilestoneIdExt getMilestoneId() {
    return milestoneId;
  }

  public @Nonnull Assignment getAssignment() {
    return assignment;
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
  public int hashCode() {
    return Objects.hash(super.hashCode(), milestoneId);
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
  public String toString() {
    return new StringJoiner(", ", Milestone.class.getSimpleName() + "[", "]")
        .add("milestoneId=" + milestoneId)
        .toString();
  }
}
