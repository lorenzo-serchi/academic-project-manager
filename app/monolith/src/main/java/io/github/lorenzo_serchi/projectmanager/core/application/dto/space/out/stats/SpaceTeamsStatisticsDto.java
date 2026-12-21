/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceTeamsStatistics",
    description = "Represents statistics about teams in a space.")
public final class SpaceTeamsStatisticsDto implements ApplicationDto {

  @Schema(
      description = "Number of unverified teams in the space.",
      required = true,
      readOnly = true)
  private final int unverified;

  @Schema(description = "Number of verified teams in the space.", required = true, readOnly = true)
  private final int verified;

  @Schema(description = "Number of active teams in the space.", required = true, readOnly = true)
  private final int active;

  @Schema(description = "Number of retired teams in the space.", required = true, readOnly = true)
  private final int retired;

  @Schema(description = "Total number of teams in the space.", required = true, readOnly = true)
  private final int total;

  private SpaceTeamsStatisticsDto(@Nonnull Builder builder) {
    unverified = builder.unverified;
    verified = builder.verified;
    active = builder.active;
    retired = builder.retired;
    total = builder.total;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public int unverified() {
    return unverified;
  }

  public int verified() {
    return verified;
  }

  public int active() {
    return active;
  }

  public int retired() {
    return retired;
  }

  public int total() {
    return total;
  }

  public static final class Builder {

    private int unverified;
    private int verified;
    private int active;
    private int retired;
    private int total;

    private Builder() {}

    public Builder unverified(int unverified) {
      this.unverified = unverified;
      return this;
    }

    public Builder verified(int verified) {
      this.verified = verified;
      return this;
    }

    public Builder active(int active) {
      this.active = active;
      return this;
    }

    public Builder retired(int retired) {
      this.retired = retired;
      return this;
    }

    public Builder total(int total) {
      this.total = total;
      return this;
    }

    public @Nonnull SpaceTeamsStatisticsDto build() {
      return new SpaceTeamsStatisticsDto(this);
    }
  }
}
