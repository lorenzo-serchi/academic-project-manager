/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceAssignmentsStatistics",
    description = "Represents statistics about assignments in a space.")
public final class SpaceAssignmentsStatisticsDto implements ApplicationDto {

  @Schema(
      description = "Number of active assignments in the space.",
      required = true,
      readOnly = true)
  private final int active;

  @Schema(
      description = "Number of archived assignments in the space.",
      required = true,
      readOnly = true)
  private final int archived;

  @Schema(
      description = "Number of published assignments in the space.",
      required = true,
      readOnly = true)
  private final int published;

  @Schema(
      description = "Total number of assignments in the space.",
      required = true,
      readOnly = true)
  private final int total;

  private SpaceAssignmentsStatisticsDto(@Nonnull Builder builder) {
    active = builder.active;
    archived = builder.archived;
    published = builder.published;
    total = builder.total;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public int active() {
    return active;
  }

  public int archived() {
    return archived;
  }

  public int published() {
    return published;
  }

  public int total() {
    return total;
  }

  public static final class Builder {

    private int active;
    private int archived;
    private int published;
    private int total;

    private Builder() {}

    public Builder active(int active) {
      this.active = active;
      return this;
    }

    public Builder archived(int archived) {
      this.archived = archived;
      return this;
    }

    public Builder published(int published) {
      this.published = published;
      return this;
    }

    public Builder total(int total) {
      this.total = total;
      return this;
    }

    public SpaceAssignmentsStatisticsDto build() {
      return new SpaceAssignmentsStatisticsDto(this);
    }
  }
}
