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
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.PageMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.SpaceMemberEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

@ApplicationScoped
public class SpaceMemberMapper {

  private final SpaceRoleMapper spaceRoleMapper;
  private final SpaceMemberStatusMapper spaceMemberStatusMapper;
  private final UserMapper userMapper;
  private final PageMapper pageMapper;

  @Inject
  SpaceMemberMapper(
      @Nonnull SpaceRoleMapper spaceRoleMapper,
      @Nonnull SpaceMemberStatusMapper spaceMemberStatusMapper,
      @Nonnull UserMapper userMapper,
      @Nonnull PageMapper pageMapper) {
    this.spaceRoleMapper = spaceRoleMapper;
    this.spaceMemberStatusMapper = spaceMemberStatusMapper;
    this.userMapper = userMapper;
    this.pageMapper = pageMapper;
  }

  /**
   * Map the provided {@code spaceMember} to a {@code SpaceMemberDto} with non-optional fields set.
   *
   * <p><strong>Performance note</strong>: the {@code spaceMember} is expected to be loaded with its
   * {@code user}.
   */
  public @Nonnull SpaceMemberDto toSummaryAppDto(@Nonnull SpaceMember spaceMember) {
    return toAppDtoBuilder(spaceMember).build();
  }

  /**
   * Map the provided {@code spaceMember} to a {@code SpaceMemberDto} with fields set based on
   * {@code fieldsToInclude}.
   *
   * <p><strong>Performance note</strong>: the {@code spaceMember} is expected to be loaded with
   * its:
   *
   * <ul>
   *   <li>{@code user} if {@link SpaceMemberFetchOptionalField#USER USER} is in {@code
   *       fieldsToInclude}.
   *   <li>{@code space} if {@link SpaceMemberFetchOptionalField#SPACE_ID SPACE_ID} is in {@code
   *       fieldsToInclude}.
   * </ul>
   *
   * @throws NullPointerException if {@code domainCapabilities} is {@code null} and {@link
   *     SpaceMemberFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}
   */
  public @Nonnull SpaceMemberDto toAppDto(
      @Nonnull SpaceMember spaceMember,
      @Nullable SpaceMemberCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<SpaceMemberFetchOptionalField> fieldsToInclude) {
    final var spaceMemberDto = toAppDtoBuilder(spaceMember);
    for (SpaceMemberFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case USER -> spaceMemberDto.user(userMapper.toSummaryAppDto(spaceMember.getUser()));
            case SPACE_ID -> spaceMemberDto.spaceId(spaceMember.getSpace().getSpaceId().toString());
            case ABOUT ->
                spaceMemberDto.about(
                    spaceMember.getAbout() != null ? spaceMember.getAbout().getText() : null);
            case CAPABILITIES ->
                spaceMemberDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return spaceMemberDto.build();
  }

  public @Nonnull SpaceMemberDto toAppDto(
      @Nonnull SpaceMemberEntityDto entityDto,
      @Nonnull Set<SpaceMemberListOptionalField> fieldsToInclude) {
    return doToAppDto(entityDto, fieldsToInclude);
  }

  public @Nonnull SpaceMemberDto toSummaryAppDto(@Nonnull SpaceMemberEntityDto entityDto) {
    return doToSummaryAppDto(entityDto);
  }

  public @Nonnull CursoredPageDto<SpaceMemberDto> toSummaryAppPageDto(
      @Nonnull CursoredPage<SpaceMemberEntityDto> entityDtos) {
    return pageMapper.toAppDto(entityDtos, this::doToSummaryAppDto);
  }

  public @Nonnull CursoredPageDto<SpaceMemberDto> toAppPageDto(
      @Nonnull CursoredPage<SpaceMemberEntityDto> entityDtos,
      @Nonnull Set<SpaceMemberListOptionalField> fieldsToInclude) {
    return pageMapper.toAppDto(entityDtos, entityDto -> doToAppDto(entityDto, fieldsToInclude));
  }

  private @Nonnull SpaceMemberDto doToSummaryAppDto(@Nonnull SpaceMemberEntityDto entityDto) {
    return doToAppDto(entityDto, emptySet());
  }

  private @Nonnull SpaceMemberDto doToAppDto(
      @Nonnull SpaceMemberEntityDto entityDto,
      @Nonnull Set<SpaceMemberListOptionalField> fieldsToInclude) {
    // non-optional fields
    final var spaceMemberDto =
        SpaceMemberDto.newBuilder()
            .id(entityDto.spaceMemberId().toString())
            .role(spaceRoleMapper.toDto(entityDto.role()))
            .joinedAt(entityDto.joinedAt())
            .status(spaceMemberStatusMapper.toAppDto(entityDto.status()))
            .leftAt(entityDto.leftAt())
            .activeAdvisoriesLimit(entityDto.activeAdvisoriesLimit())
            .activeAdvisoriesCount(entityDto.activeAdvisoriesCount());
    for (SpaceMemberListOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case USER ->
                spaceMemberDto.user(
                    userMapper.toSummaryAppDto(Objects.requireNonNull(entityDto.user())));
            case SPACE_ID ->
                spaceMemberDto.spaceId(Objects.requireNonNull(entityDto.spaceId()).toString());
            case ABOUT ->
                spaceMemberDto.about(
                    entityDto.about() != null ? entityDto.about().getText() : null);
          };
    }
    return spaceMemberDto.build();
  }

  /** Create a {@code SpaceMemberDto} Builder with non-optional fields set. */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull SpaceMember spaceMember) {
    return SpaceMemberDto.newBuilder()
        .id(spaceMember.getSpaceMemberId().toString())
        .role(spaceRoleMapper.toDto(spaceMember.getRole()))
        .joinedAt(spaceMember.getJoinedAt())
        .status(spaceMemberStatusMapper.toAppDto(spaceMember.getStatus()))
        .leftAt(spaceMember.getLeftAt())
        .activeAdvisoriesLimit(spaceMember.getActiveAdvisoriesLimit())
        .activeAdvisoriesCount(spaceMember.getActiveAdvisoriesCount());
  }
}
