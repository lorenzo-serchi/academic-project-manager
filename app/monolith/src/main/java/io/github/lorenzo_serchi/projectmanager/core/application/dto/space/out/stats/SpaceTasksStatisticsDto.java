/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceTasksStatistics",
    description = "Represents statistics about tasks in a space.")
public final class SpaceTasksStatisticsDto implements ApplicationDto {

  @Schema(description = "Number of drafted tasks in the space.", required = true, readOnly = true)
  private final int drafted;

  @Schema(
      description = "Number of tasks available to be assigned in the space.",
      required = true,
      readOnly = true)
  private final int available;

  @Schema(
      description = "Number of tasks requested by teams in the space.",
      required = true,
      readOnly = true)
  private final int requested;

  @Schema(
      description = "Number of tasks assigned to teams in the space.",
      required = true,
      readOnly = true)
  private final int assigned;

  @Schema(description = "Total number of tasks in the space.", required = true, readOnly = true)
  private final int total;

  private SpaceTasksStatisticsDto(@Nonnull Builder builder) {
    drafted = builder.drafted;
    available = builder.available;
    requested = builder.requested;
    assigned = builder.assigned;
    total = builder.total;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public int drafted() {
    return drafted;
  }

  public int available() {
    return available;
  }

  public int requested() {
    return requested;
  }

  public int assigned() {
    return assigned;
  }

  public int total() {
    return total;
  }

  public static final class Builder {

    private int drafted;
    private int available;
    private int requested;
    private int assigned;
    private int total;

    private Builder() {}

    public Builder drafted(int drafted) {
      this.drafted = drafted;
      return this;
    }

    public Builder available(int available) {
      this.available = available;
      return this;
    }

    public Builder requested(int requested) {
      this.requested = requested;
      return this;
    }

    public Builder assigned(int assigned) {
      this.assigned = assigned;
      return this;
    }

    public Builder total(int total) {
      this.total = total;
      return this;
    }

    public @Nonnull SpaceTasksStatisticsDto build() {
      return new SpaceTasksStatisticsDto(this);
    }
  }
}
