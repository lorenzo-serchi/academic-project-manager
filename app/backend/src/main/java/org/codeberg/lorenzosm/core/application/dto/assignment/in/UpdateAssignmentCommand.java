/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.assignment.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.common.util.Update;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;

public class UpdateAssignmentCommand {

  private final AssignmentId assignmentId;
  private final Update<AssignmentProgress> progress;
  private final Update<AssignmentScore> score;
  private final Update<Boolean> published;

  private UpdateAssignmentCommand(Builder builder) {
    assignmentId = builder.assignmentId;
    progress = builder.progress;
    score = builder.score;
    published = builder.published;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull AssignmentId assignmentId() {
    return assignmentId;
  }

  public @Nullable Update<AssignmentProgress> progress() {
    return progress;
  }

  public @Nullable Update<AssignmentScore> score() {
    return score;
  }

  public @Nullable Update<Boolean> published() {
    return published;
  }

  public static final class Builder {

    private AssignmentId assignmentId;
    private Update<AssignmentProgress> progress;
    private Update<AssignmentScore> score;
    private Update<Boolean> published;

    private Builder() {}

    public Builder assignmentId(AssignmentId assignmentId) {
      this.assignmentId = assignmentId;
      return this;
    }

    public Builder progress(@Nonnull AssignmentProgress progress) {
      this.progress = Update.of(progress);
      return this;
    }

    public Builder score(@Nullable AssignmentScore score) {
      this.score = Update.ofNullable(score);
      return this;
    }

    public Builder published(boolean published) {
      this.published = Update.of(published);
      return this;
    }

    public UpdateAssignmentCommand build() {
      return new UpdateAssignmentCommand(this);
    }
  }
}
