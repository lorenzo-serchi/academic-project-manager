/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.inbox.out;

import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "UpdatePreferences",
    description = "Represents preferences about which updates a user's inbox receives.")
public class UpdatePreferencesDto {

  @Schema(description = "Students joining one of the user's spaces. Valid for: professors")
  private final @NotNull Boolean studentJoinedSpace;

  @Schema(
      description =
          "Milestones in assignments the user is participating in. Valid for: students and professors")
  private final @NotNull Boolean milestoneCreated;

  @Schema(
      description =
          "Topics created in assignments the user is participating in. Valid for: students and professors")
  private final @NotNull Boolean topicCreated;

  @Schema(
      description =
          "Resources created in assignments the user is participating in. Valid for: students and professors")
  private final @NotNull Boolean resourceCreated;

  private UpdatePreferencesDto(Builder builder) {
    studentJoinedSpace = builder.studentJoinedSpace;
    milestoneCreated = builder.milestoneCreated;
    topicCreated = builder.topicCreated;
    resourceCreated = builder.resourceCreated;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public boolean getStudentJoinedSpace() {
    return studentJoinedSpace;
  }

  public boolean getMilestoneCreated() {
    return milestoneCreated;
  }

  public boolean getTopicCreated() {
    return topicCreated;
  }

  public boolean getResourceCreated() {
    return resourceCreated;
  }

  public static final class Builder {

    private boolean studentJoinedSpace;
    private boolean milestoneCreated;
    private boolean topicCreated;
    private boolean resourceCreated;

    private Builder() {}

    public Builder studentJoinedSpace(boolean studentJoinedSpace) {
      this.studentJoinedSpace = studentJoinedSpace;
      return this;
    }

    public Builder milestoneCreated(boolean milestoneCreated) {
      this.milestoneCreated = milestoneCreated;
      return this;
    }

    public Builder topicCreated(boolean topicCreated) {
      this.topicCreated = topicCreated;
      return this;
    }

    public Builder resourceCreated(boolean resourceCreated) {
      this.resourceCreated = resourceCreated;
      return this;
    }

    public UpdatePreferencesDto build() {
      return new UpdatePreferencesDto(this);
    }
  }
}
