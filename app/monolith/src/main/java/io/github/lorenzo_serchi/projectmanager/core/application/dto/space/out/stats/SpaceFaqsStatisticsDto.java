/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceFaqsStatistics", description = "Represents statistics about FAQs in a space.")
public class SpaceFaqsStatisticsDto implements ApplicationDto {

  @Schema(description = "Number of drafted FAQs in the space.", required = true, readOnly = true)
  private final int drafted;

  @Schema(description = "Number of non-drafted FAQs in the space.", required = true, readOnly = true)
  private final int notDrafted;

  @Schema(description = "Total number of FAQs in the space.", required = true, readOnly = true)
  private final int total;

  private SpaceFaqsStatisticsDto(@Nonnull Builder builder) {
    drafted = builder.drafted;
    notDrafted = builder.notDrafted;
    total = builder.total;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public int drafted() {
    return drafted;
  }

  public int notDrafted() {
    return notDrafted;
  }

  public int total() {
    return total;
  }

  public static final class Builder {

    private int drafted;
    private int notDrafted;
    private int total;

    private Builder() {}

    public Builder drafted(int drafted) {
      this.drafted = drafted;
      return this;
    }

    public Builder notDrafted(int notDrafted) {
      this.notDrafted = notDrafted;
      return this;
    }

    public Builder total(int total) {
      this.total = total;
      return this;
    }

    public @Nonnull SpaceFaqsStatisticsDto build() {
      return new SpaceFaqsStatisticsDto(this);
    }
  }
}
