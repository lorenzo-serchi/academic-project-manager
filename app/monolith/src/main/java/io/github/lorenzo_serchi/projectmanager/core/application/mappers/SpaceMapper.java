/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.PageMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpacePreferencesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats.SpaceAssignmentsStatisticsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats.SpaceFaqsStatisticsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats.SpaceStatisticsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats.SpaceTasksStatisticsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats.SpaceTeamsStatisticsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.SpaceEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpacePreferences;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import org.jspecify.annotations.NonNull;

/** Implementation note: this is a Fragile Base Class. */
@ApplicationScoped
public class SpaceMapper {

  private final UserMapper userMapper;
  private final SpaceMemberMapper spaceMemberMapper;
  private final PageMapper pageMapper;

  @Inject
  SpaceMapper(
      @Nonnull UserMapper userMapper,
      @NonNull SpaceMemberMapper spaceMemberMapper,
      @Nonnull PageMapper pageMapper) {
    this.userMapper = userMapper;
    this.spaceMemberMapper = spaceMemberMapper;
    this.pageMapper = pageMapper;
  }

  /**
   * Create a {@code SpaceDto} with fields set based on {@code fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded with its {@code organizer} (and {@code user}) if
   *       {@link SpaceFetchOptionalField#ORGANIZER ORGANIZER} is in {@code fieldsToInclude}.
   *   <li>{@code space} is expected to be loaded with its {@code statistics} if any statistic is in
   *       {@code fieldsToInclude}.
   *   <li>{@code requesterAsSpaceMember} is expected to be loaded with its {@code user}.
   * </ul>
   *
   * @throws NullPointerException if {@code domainCapabilities} is {@code null} and any capability
   *     is in {@code fieldsToInclude}
   */
  public @Nonnull SpaceDto toAppDto(
      @Nonnull Space space,
      @Nullable SpaceMember requesterAsSpaceMember,
      @Nullable SpaceCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<SpaceFetchOptionalField> fieldsToInclude) {
    // non-optional fields
    final var spaceDto =
        SpaceDto.newBuilder()
            .id(space.getSpaceId().toString())
            .name(space.getName().getText())
            .description(space.getDescription().getText())
            .locked(space.isLocked())
            .discoverable(space.isDiscoverable())
            .createdAt(space.getCreatedAt());

    // optional fields
    final var spaceStatsDto = SpaceStatisticsDto.newBuilder();
    boolean statsRequested = false;
    for (SpaceFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case MEMBERSHIP ->
                spaceDto.membership(
                    requesterAsSpaceMember != null
                        ? spaceMemberMapper.toSummaryAppDto(requesterAsSpaceMember)
                        : null);
            case ORGANIZER ->
                spaceDto.organizer(userMapper.toSummaryAppDto(space.getOrganizer().getUser()));
            case PREFERENCES ->
                spaceDto.preferences(
                    SpacePreferencesDto.newBuilder()
                        .allowTaskProposal(space.getPreferences().getAllowTaskProposal())
                        .teamMembershipsLimit(space.getPreferences().getTeamMembershipsLimit())
                        .build());
            case MEMBERSHIP_CAPABILITIES,
                UPDATE_CAPABILITIES,
                LABEL_CAPABILITIES,
                TASK_CAPABILITIES,
                TEAM_CAPABILITIES,
                ANNOUNCEMENT_CAPABILITIES,
                FAQ_CAPABILITIES ->
                spaceDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
            case ANNOUNCEMENT_STATS -> {
              statsRequested = true;
              yield spaceStatsDto.announcements(
                  space.getStatCount(SpaceStatisticType.ANNOUNCEMENTS));
            }
            case LABEL_STATS -> {
              statsRequested = true;
              yield spaceStatsDto.labels(space.getStatCount(SpaceStatisticType.LABELS));
            }
            case MEMBER_STATS -> {
              statsRequested = true;
              yield spaceStatsDto.members(space.getStatCount(SpaceStatisticType.MEMBERS));
            }
            case FAQ_STATS -> {
              statsRequested = true;
              yield spaceStatsDto.faqs(
                  SpaceFaqsStatisticsDto.newBuilder()
                      .drafted(space.getStatCount(SpaceStatisticType.DRAFTED_FAQS))
                      .notDrafted(space.getStatCount(SpaceStatisticType.NOT_DRAFTED_FAQS))
                      .total(space.getStatCount(SpaceStatisticType.TOTAL_FAQS))
                      .build());
            }
            case TASK_STATS -> {
              statsRequested = true;
              yield spaceStatsDto.tasks(
                  SpaceTasksStatisticsDto.newBuilder()
                      .drafted(space.getStatCount(SpaceStatisticType.DRAFTED_TASKS))
                      .available(space.getStatCount(SpaceStatisticType.AVAILABLE_TASKS))
                      .requested(space.getStatCount(SpaceStatisticType.REQUESTED_TASKS))
                      .assigned(space.getStatCount(SpaceStatisticType.ASSIGNED_TASKS))
                      .total(space.getStatCount(SpaceStatisticType.TOTAL_TASKS))
                      .build());
            }
            case TEAM_STATS -> {
              statsRequested = true;
              yield spaceStatsDto.teams(
                  SpaceTeamsStatisticsDto.newBuilder()
                      .unverified(space.getStatCount(SpaceStatisticType.UNVERIFIED_TEAMS))
                      .verified(space.getStatCount(SpaceStatisticType.VERIFIED_TEAMS))
                      .active(space.getStatCount(SpaceStatisticType.ACTIVE_TEAMS))
                      .retired(space.getStatCount(SpaceStatisticType.RETIRED_TEAMS))
                      .total(space.getStatCount(SpaceStatisticType.TOTAL_TEAMS))
                      .build());
            }
            case ASSIGNMENT_STATS -> {
              statsRequested = true;
              yield spaceStatsDto.assignments(
                  SpaceAssignmentsStatisticsDto.newBuilder()
                      .active(space.getStatCount(SpaceStatisticType.ACTIVE_ASSIGNMENTS))
                      .archived(space.getStatCount(SpaceStatisticType.ARCHIVED_ASSIGNMENTS))
                      .published(space.getStatCount(SpaceStatisticType.PUBLISHED_ASSIGNMENTS))
                      .total(space.getStatCount(SpaceStatisticType.TOTAL_ASSIGNMENTS))
                      .build());
            }
          };
    }
    if (statsRequested) spaceDto.statistics(spaceStatsDto.build());
    return spaceDto.build();
  }

  public @Nonnull CursoredPageDto<SpaceDto> toAppPageDto(
      @Nonnull CursoredPage<SpaceEntityDto> entityDtos,
      @Nonnull Set<SpaceListOptionalField> fieldsToInclude) {
    return pageMapper.toAppDto(entityDtos, entityDto -> doToAppDto(entityDto, fieldsToInclude));
  }

  public @Nonnull SpaceDto toSummaryAppDto(@Nonnull SpaceEntityDto entityDto) {
    return doToSummaryAppDto(entityDto);
  }

  public @Nonnull SpaceDto doToSummaryAppDto(@Nonnull SpaceEntityDto entityDto) {
    return doToAppDto(entityDto, emptySet());
  }

  private @Nonnull SpaceDto doToAppDto(
      @Nonnull SpaceEntityDto entityDto, @Nonnull Set<SpaceListOptionalField> fieldsToInclude) {
    // non-optional fields
    final var spaceDto =
        SpaceDto.newBuilder()
            .id(entityDto.spaceId().toString())
            .name(entityDto.name().getText())
            .description(entityDto.descriptionSummary())
            .locked(entityDto.locked())
            .discoverable(entityDto.discoverable())
            .createdAt(entityDto.createdAt());

    // optional fields
    final var spaceStatsDto = SpaceStatisticsDto.newBuilder();
    boolean statsRequested = false;
    for (SpaceListOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case MEMBERSHIP ->
                spaceDto.membership(
                    entityDto.membership() != null
                        ? spaceMemberMapper.toSummaryAppDto(entityDto.membership())
                        : null);
            case ORGANIZER ->
                spaceDto.organizer(
                    userMapper.toSummaryAppDto(Objects.requireNonNull(entityDto.organizer())));
            case PREFERENCES -> {
              final SpacePreferences preferences = Objects.requireNonNull(entityDto.preferences());
              yield spaceDto.preferences(
                  SpacePreferencesDto.newBuilder()
                      .allowTaskProposal(preferences.getAllowTaskProposal())
                      .teamMembershipsLimit(preferences.getTeamMembershipsLimit())
                      .build());
            }
            case ANNOUNCEMENT_STATS -> {
              statsRequested = true;
              yield spaceStatsDto.announcements(
                  Objects.requireNonNull(entityDto.statistics())
                      .get(SpaceStatisticType.ANNOUNCEMENTS));
            }
            case LABEL_STATS -> {
              statsRequested = true;
              yield spaceStatsDto.labels(
                  Objects.requireNonNull(entityDto.statistics()).get(SpaceStatisticType.LABELS));
            }
            case MEMBER_STATS -> {
              statsRequested = true;
              yield spaceStatsDto.members(
                  Objects.requireNonNull(entityDto.statistics()).get(SpaceStatisticType.MEMBERS));
            }
            case FAQ_STATS -> {
              statsRequested = true;
              final Map<SpaceStatisticType, Short> spaceStats =
                  Objects.requireNonNull(entityDto.statistics());
              yield spaceStatsDto.faqs(
                  SpaceFaqsStatisticsDto.newBuilder()
                      .drafted(spaceStats.get(SpaceStatisticType.DRAFTED_FAQS))
                      .notDrafted(spaceStats.get(SpaceStatisticType.NOT_DRAFTED_FAQS))
                      .total(spaceStats.get(SpaceStatisticType.TOTAL_FAQS))
                      .build());
            }
            case TASK_STATS -> {
              statsRequested = true;
              final Map<SpaceStatisticType, Short> spaceStats =
                  Objects.requireNonNull(entityDto.statistics());
              yield spaceStatsDto.tasks(
                  SpaceTasksStatisticsDto.newBuilder()
                      .drafted(spaceStats.get(SpaceStatisticType.DRAFTED_TASKS))
                      .available(spaceStats.get(SpaceStatisticType.AVAILABLE_TASKS))
                      .requested(spaceStats.get(SpaceStatisticType.REQUESTED_TASKS))
                      .assigned(spaceStats.get(SpaceStatisticType.ASSIGNED_TASKS))
                      .total(spaceStats.get(SpaceStatisticType.TOTAL_TASKS))
                      .build());
            }
            case TEAM_STATS -> {
              statsRequested = true;
              final Map<SpaceStatisticType, Short> spaceStats =
                  Objects.requireNonNull(entityDto.statistics());
              yield spaceStatsDto.teams(
                  SpaceTeamsStatisticsDto.newBuilder()
                      .unverified(spaceStats.get(SpaceStatisticType.UNVERIFIED_TEAMS))
                      .verified(spaceStats.get(SpaceStatisticType.VERIFIED_TEAMS))
                      .active(spaceStats.get(SpaceStatisticType.ACTIVE_TEAMS))
                      .retired(spaceStats.get(SpaceStatisticType.RETIRED_TEAMS))
                      .total(spaceStats.get(SpaceStatisticType.TOTAL_TEAMS))
                      .build());
            }
            case ASSIGNMENT_STATS -> {
              statsRequested = true;
              final Map<SpaceStatisticType, Short> spaceStats =
                  Objects.requireNonNull(entityDto.statistics());
              yield spaceStatsDto.assignments(
                  SpaceAssignmentsStatisticsDto.newBuilder()
                      .active(spaceStats.get(SpaceStatisticType.ACTIVE_ASSIGNMENTS))
                      .archived(spaceStats.get(SpaceStatisticType.ARCHIVED_ASSIGNMENTS))
                      .published(spaceStats.get(SpaceStatisticType.PUBLISHED_ASSIGNMENTS))
                      .total(spaceStats.get(SpaceStatisticType.TOTAL_ASSIGNMENTS))
                      .build());
            }
          };
    }
    if (statsRequested) spaceDto.statistics(spaceStatsDto.build());
    return spaceDto.build();
  }
}
