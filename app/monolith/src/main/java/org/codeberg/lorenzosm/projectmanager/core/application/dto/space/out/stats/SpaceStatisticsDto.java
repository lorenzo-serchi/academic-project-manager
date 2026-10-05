/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.space.out.stats;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.field.OptionalField;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceStatistics", description = "Represents statistics in a space.")
public final class SpaceStatisticsDto implements ApplicationDto {

  @Schema(
      description = "Statistics about announcements in the space",
      implementation = Integer.class,
      readOnly = true)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<Integer> announcements;

  @Schema(
      description = "Statistics about labels in the space",
      implementation = Integer.class,
      readOnly = true)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<Integer> labels;

  @Schema(
      description = "Statistics about space members in the space",
      implementation = Integer.class,
      readOnly = true)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<Integer> members;

  @Schema(
      description = "Statistics about FAQs in the space",
      implementation = SpaceFaqsStatisticsDto.class,
      readOnly = true)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<SpaceFaqsStatisticsDto> faqs;

  @Schema(
      description = "Statistics about tasks in the space",
      implementation = SpaceTasksStatisticsDto.class,
      readOnly = true)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid SpaceTasksStatisticsDto> tasks;

  @Schema(
      description = "Statistics about teams in the space",
      implementation = SpaceTeamsStatisticsDto.class,
      readOnly = true)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid SpaceTeamsStatisticsDto> teams;

  @Schema(
      description = "Statistics about assignments in the space",
      implementation = SpaceAssignmentsStatisticsDto.class,
      readOnly = true)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid SpaceAssignmentsStatisticsDto> assignments;

  private SpaceStatisticsDto(@Nonnull Builder builder) {
    announcements = builder.announcements;
    labels = builder.labels;
    members = builder.members;
    faqs = builder.faqs;
    tasks = builder.tasks;
    teams = builder.teams;
    assignments = builder.assignments;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nullable NonNullableOptionalField<Integer> getAnnouncements() {
    return announcements;
  }

  public @Nullable NonNullableOptionalField<Integer> getLabels() {
    return labels;
  }

  public @Nullable NonNullableOptionalField<Integer> getMembers() {
    return members;
  }

  public @Nullable NonNullableOptionalField<SpaceFaqsStatisticsDto> getFaqs() {
    return faqs;
  }

  public @Nullable NonNullableOptionalField<SpaceTasksStatisticsDto> getTasks() {
    return tasks;
  }

  public @Nullable NonNullableOptionalField<SpaceTeamsStatisticsDto> getTeams() {
    return teams;
  }

  public @Nullable NonNullableOptionalField<SpaceAssignmentsStatisticsDto> getAssignments() {
    return assignments;
  }

  public static final class Builder {

    private NonNullableOptionalField<Integer> announcements;
    private NonNullableOptionalField<Integer> labels;
    private NonNullableOptionalField<Integer> members;
    private NonNullableOptionalField<SpaceFaqsStatisticsDto> faqs;
    private NonNullableOptionalField<SpaceTasksStatisticsDto> tasks;
    private NonNullableOptionalField<SpaceTeamsStatisticsDto> teams;
    private NonNullableOptionalField<SpaceAssignmentsStatisticsDto> assignments;

    private Builder() {}

    public Builder announcements(int announcements) {
      this.announcements = OptionalField.of(announcements);
      return this;
    }

    public Builder labels(int labels) {
      this.labels = OptionalField.of(labels);
      return this;
    }

    public Builder members(int members) {
      this.members = OptionalField.of(members);
      return this;
    }

    public Builder faqs(@Nonnull SpaceFaqsStatisticsDto faqs) {
      this.faqs = OptionalField.of(faqs);
      return this;
    }

    public Builder tasks(@Nonnull SpaceTasksStatisticsDto tasks) {
      this.tasks = OptionalField.of(tasks);
      return this;
    }

    public Builder teams(@Nonnull SpaceTeamsStatisticsDto teams) {
      this.teams = OptionalField.of(teams);
      return this;
    }

    public Builder assignments(@Nonnull SpaceAssignmentsStatisticsDto assignments) {
      this.assignments = OptionalField.of(assignments);
      return this;
    }

    public @Nonnull SpaceStatisticsDto build() {
      return new SpaceStatisticsDto(this);
    }
  }
}
