/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.application.util.NonNullableUpdate;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentStatus;

public class AssignmentUpdateCommand {

  private final AssignmentIdExt assignmentId;
  private final NonNullableUpdate<AssignmentProgress> progress;
  private final NonNullableUpdate<AssignmentScore> score;
  private final NonNullableUpdate<AssignmentStatus> status;

  private AssignmentUpdateCommand(@Nonnull Builder builder) {
    assignmentId = Objects.requireNonNull(builder.assignmentId);
    progress = builder.progress;
    score = builder.score;
    status = builder.status;
  }

  public static @Nonnull Builder newBuilder(@Nonnull AssignmentIdExt assignmentId) {
    return new Builder(assignmentId);
  }

  public @Nonnull AssignmentIdExt assignmentId() {
    return assignmentId;
  }

  public @Nullable NonNullableUpdate<AssignmentProgress> progress() {
    return progress;
  }

  public @Nullable NonNullableUpdate<AssignmentScore> score() {
    return score;
  }

  public @Nullable NonNullableUpdate<AssignmentStatus> status() {
    return status;
  }

  public static final class Builder {

    private final AssignmentIdExt assignmentId;
    private NonNullableUpdate<AssignmentProgress> progress;
    private NonNullableUpdate<AssignmentScore> score;
    private NonNullableUpdate<AssignmentStatus> status;

    private Builder(@Nonnull AssignmentIdExt assignmentId) {
      this.assignmentId = assignmentId;
    }

    public Builder progress(@Nonnull AssignmentProgress progress) {
      this.progress = NonNullableUpdate.of(progress);
      return this;
    }

    public Builder score(@Nonnull AssignmentScore score) {
      this.score = NonNullableUpdate.of(score);
      return this;
    }

    public Builder status(@Nonnull AssignmentStatus status) {
      this.status = NonNullableUpdate.of(status);
      return this;
    }

    public AssignmentUpdateCommand build() {
      return new AssignmentUpdateCommand(this);
    }
  }
}
