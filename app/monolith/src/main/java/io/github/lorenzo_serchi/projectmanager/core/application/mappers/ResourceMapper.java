/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.PageMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;

@ApplicationScoped
public class ResourceMapper {

  private final FolderTypeMapper folderTypeMapper;
  private final SpaceMemberMapper spaceMemberMapper;
  private final AssignmentScoreMapper assignmentScoreMapper;
  private final LabelMapper labelMapper;
  private final PageMapper pageMapper;

  @Inject
  protected ResourceMapper(
      @Nonnull FolderTypeMapper folderTypeMapper,
      @Nonnull SpaceMemberMapper spaceMemberMapper,
      @Nonnull AssignmentScoreMapper assignmentScoreMapper,
      @Nonnull LabelMapper labelMapper,
      @Nonnull PageMapper pageMapper) {
    this.folderTypeMapper = folderTypeMapper;
    this.spaceMemberMapper = spaceMemberMapper;
    this.assignmentScoreMapper = assignmentScoreMapper;
    this.labelMapper = labelMapper;
    this.pageMapper = pageMapper;
  }

  /**
   * Map the provided {@code resource} to a {@code ResourceDto} with fields set based on {@code
   * fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>: the resource is expected to be loaded with:
   *
   * <ul>
   *   <li>its {@code creator} (and {@code user}) if {@link ResourceFetchOptionalField#CREATOR
   *       CREATOR} is in {@code fieldsToInclude}.
   *   <li>its {@code assignment} if {@link ResourceFetchOptionalField#ASSIGNMENT_ID ASSIGNMENT_ID}
   *       or {@link ResourceFetchOptionalField#ASSIGNMENT_SCORE ASSIGNMENT_SCORE} is in {@code
   *       fieldsToInclude}.
   *   <li>its {@code assignment} (and {@code task}) if {@link ResourceFetchOptionalField#TASK_TITLE
   *       TASK_TITLE} is in {@code fieldsToInclude}.
   *   <li>its {@code parentFolder} if {@link ResourceFetchOptionalField#PARENT_ID PARENT_ID} is in
   *       {@code fieldsToInclude}.
   * </ul>
   *
   * @throws NullPointerException if:
   *     <ul>
   *       <li>{@code resourceLabels} is {@code null} and {@link ResourceFetchOptionalField#LABELS
   *           LABELS} is in {@code fieldsToInclude}
   *       <li>{@code ancestors} is {@code null} and {@link ResourceFetchOptionalField#ANCESTORS
   *           ANCESTORS} or {@link ResourceFetchOptionalField#ANCESTOR_CHILDREN ANCESTOR_CHILDREN}
   *           is in {@code fieldsToInclude}
   *       <li>{@code children} of any resource in {@code ancestors} is {@code null} and {@link
   *           ResourceFetchOptionalField#ANCESTOR_CHILDREN ANCESTOR_CHILDREN} is in {@code
   *           fieldsToInclude}
   *       <li>{@code childrenMap} is {@code null} and {@link ResourceFetchOptionalField#CHILDREN
   *           CHILDREN} is in {@code fieldsToInclude}
   *       <li>{@code domainCapabilities} is {@code null} and {@link
   *           ResourceFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}
   *     </ul>
   */
  public @Nonnull ResourceDto toAppDto(
      @Nonnull Resource resource,
      @Nullable CursoredPage<LabelEntityDto> resourceLabels,
      @Nullable CursoredPage<ResourceEntityDto> ancestors,
      @Nullable Map<Long, CursoredPage<ResourceEntityDto>> childrenMap,
      @Nullable ResourceCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<ResourceFetchOptionalField> fieldsToInclude) {
    final var resourceDto = toAppDtoBuilder(resource);
    for (ResourceFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case CREATOR ->
                resourceDto.creator(
                    spaceMemberMapper.toAppDto(
                        resource.getCreator(), null, Set.of(SpaceMemberFetchOptionalField.USER)));
            case ASSIGNMENT_ID ->
                resourceDto.assignmentId(resource.getAssignment().getAssignmentId().toString());
            case ASSIGNMENT_SCORE ->
                resourceDto.assignmentScore(
                    resource.getAssignment().getScore() != null
                        ? assignmentScoreMapper.toAppDto(resource.getAssignment().getScore())
                        : null);
            case TASK_TITLE ->
                resourceDto.taskTitle(resource.getAssignment().getTask().getTitle().getText());
            case LABELS ->
                resourceDto.labels(
                    labelMapper.toSummaryAppPageDto(Objects.requireNonNull(resourceLabels)));
            case PARENT_ID ->
                resourceDto.parentFolderId(
                    resource.getParent() != null
                        ? resource.getParent().getResourceId().toString()
                        : null);
            case ANCESTORS, ANCESTOR_CHILDREN -> {
              final Set<ResourceListOptionalField> ancestorFieldsToInclude = new HashSet<>();
              if (fieldToInclude == ResourceFetchOptionalField.ANCESTOR_CHILDREN) {
                Objects.requireNonNull(ancestors).stream()
                    .forEach(a -> Objects.requireNonNull(a.children()));
                ancestorFieldsToInclude.add(ResourceListOptionalField.CHILDREN);
              }
              yield resourceDto.ancestors(
                  doToAppPageDto(Objects.requireNonNull(ancestors), ancestorFieldsToInclude));
            }
            case CHILDREN ->
                resourceDto.children(
                    doToSummaryAppPageDto(
                        Objects.requireNonNull(childrenMap).get(resource.getIdNonNull())));
            case CAPABILITIES ->
                resourceDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return resourceDto.build();
  }

  public @Nonnull CursoredPageDto<ResourceDto> toAppPageDto(
      @Nonnull CursoredPage<ResourceEntityDto> entityDtos,
      @Nonnull Set<ResourceListOptionalField> fieldsToInclude) {
    return doToAppPageDto(entityDtos, fieldsToInclude);
  }

  private @Nonnull CursoredPageDto<ResourceDto> doToSummaryAppPageDto(
      @Nonnull CursoredPage<ResourceEntityDto> entityDtos) {
    return doToAppPageDto(entityDtos, emptySet());
  }

  private @Nonnull CursoredPageDto<ResourceDto> doToAppPageDto(
      @Nonnull CursoredPage<ResourceEntityDto> entityDtos,
      @Nonnull Set<ResourceListOptionalField> fieldsToInclude) {
    return pageMapper.toAppDto(entityDtos, entityDto -> doToAppDto(entityDto, fieldsToInclude));
  }

  private @Nonnull ResourceDto doToSummaryAppDto(@Nonnull ResourceEntityDto entityDto) {
    return toAppDtoBuilder(entityDto).build();
  }

  private @Nonnull ResourceDto doToAppDto(
      @Nonnull ResourceEntityDto entityDto,
      @Nonnull Set<ResourceListOptionalField> fieldsToInclude) {
    final var resourceDto = toAppDtoBuilder(entityDto);
    for (ResourceListOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case CREATOR ->
                resourceDto.creator(
                    spaceMemberMapper.toAppDto(
                        Objects.requireNonNull(entityDto.creator()),
                        Set.of(SpaceMemberListOptionalField.USER)));
            case ASSIGNMENT_ID ->
                resourceDto.assignmentId(
                    Objects.requireNonNull(entityDto.assignmentId()).toString());
            case ASSIGNMENT_SCORE ->
                resourceDto.assignmentScore(
                    entityDto.assignmentScore() != null
                        ? assignmentScoreMapper.toAppDto(entityDto.assignmentScore())
                        : null);
            case TASK_TITLE ->
                resourceDto.taskTitle(Objects.requireNonNull(entityDto.taskTitle()).getText());
            case LABELS ->
                resourceDto.labels(
                    labelMapper.toSummaryAppPageDto(Objects.requireNonNull(entityDto.labels())));
            case CHILDREN ->
                resourceDto.children(
                    doToSummaryAppPageDto(Objects.requireNonNull(entityDto.children())));
            case PARENT_ID ->
                resourceDto.parentFolderId(
                    entityDto.parentFolderId() != null
                        ? entityDto.parentFolderId().toString()
                        : null);
            case ANCESTORS, ANCESTOR_CHILDREN ->
                resourceDto.ancestors(
                    doToSummaryAppPageDto(Objects.requireNonNull(entityDto.ancestors())));
          };
    }
    return resourceDto.build();
  }

  /**
   * Map the provided {@code resource} to a {@code ResourceDto.Builder} with non-optional fields
   * set.
   */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull Resource resource) {
    return ResourceDto.newBuilder()
        // non-optional fields
        .id(resource.getResourceId().toString())
        .folder(resource.isFolder())
        .folderType(
            resource.getFolderType() != null
                ? folderTypeMapper.toDto(resource.getFolderType())
                : null)
        .name(resource.getName().getText())
        .path(resource.getPath().getText())
        .mediaType(resource.getMediaType())
        .size(resource.getSize())
        .createdAt(resource.getCreatedAt())
        .childrenCount(resource.getChildrenCount())
        .deletedAt(resource.getDeletedAt())
        .archivedAt(resource.getArchivedAt());
  }

  /**
   * Map the provided {@code entityDto} to a {@code ResourceDto.Builder} with non-optional fields
   * set.
   */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull ResourceEntityDto entityDto) {
    return ResourceDto.newBuilder()
        .id(entityDto.resourceId().toString())
        .folder(entityDto.folder())
        .folderType(
            entityDto.folderType() != null ? folderTypeMapper.toDto(entityDto.folderType()) : null)
        .name(entityDto.name().getText())
        .path(entityDto.fullPath())
        .mediaType(entityDto.mediaType())
        .size(entityDto.size())
        .createdAt(entityDto.createdAt())
        .childrenCount(entityDto.childrenCount())
        .deletedAt(entityDto.deletedAt())
        .archivedAt(entityDto.archivedAt());
  }
}
