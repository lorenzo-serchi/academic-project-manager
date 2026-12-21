/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import java.util.NoSuchElementException;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DbConstraints;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentAdvisory.AssignmentAdvisoryId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentAdvisory_.AssignmentAdvisoryId_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_ASSIGNMENT_ADVISORY_ASSIGNMENT_ID_ADVISOR_ID,
            columnNames = {"assignment_id", "advisor_id"}))
public class AssignmentAdvisory implements BaseEntity<AssignmentAdvisoryId> {

  @EmbeddedId private @NotNull AssignmentAdvisoryId assignmentAdvisoryId;

  @ManyToOne(fetch = FetchType.LAZY)
  @MapsId(AssignmentAdvisoryId_.ASSIGNMENT_ID)
  private @NotNull Assignment assignment;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @MapsId(AssignmentAdvisoryId_.ADVISOR_ID)
  private @NotNull SpaceMember advisor;

  public AssignmentAdvisory(@Nonnull Assignment assignment, @Nonnull SpaceMember advisor) {
    this.assignment = Objects.requireNonNull(assignment);
    this.advisor = Objects.requireNonNull(advisor);
    this.assignmentAdvisoryId = new AssignmentAdvisoryId(assignment.getId(), advisor.getId());
  }

  public @Nonnull Assignment getAssignment() {
    return assignment;
  }

  public @Nonnull SpaceMember getAdvisor() {
    return advisor;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(assignmentAdvisoryId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentAdvisory that)) return false;
    return Objects.equals(assignmentAdvisoryId, that.assignmentAdvisoryId);
  }

  @Override
  public @Nullable AssignmentAdvisoryId getId() {
    return assignmentAdvisoryId;
  }

  @Override
  public @Nonnull AssignmentAdvisoryId getIdNonNull() {
    if (assignmentAdvisoryId == null) {
      throw new NoSuchElementException("Assignment advisory identifier not set");
    }
    return assignmentAdvisoryId;
  }

  @Embeddable
  public record AssignmentAdvisoryId(
      // the ids are potentially null at creation, before either Faq Assignment or SpaceMember are
      // persisted
      @Column(name = "assignment_id", nullable = false, insertable = false, updatable = false)
          @Nullable
          Long assignmentId,
      @Column(name = "advisor_id", nullable = false, insertable = false, updatable = false)
          @Nullable
          Long advisorId) {}
}
