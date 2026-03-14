/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceCursor;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourceDto;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourceSummaryDto;
import org.codeberg.lorenzosm.core.application.services.resource.internal.ResourceEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public class ResourceMapper extends AbstractMapperImpl<ResourceEntityDto, ResourceSummaryDto> {

  private final SpaceMemberMapper spaceMemberMapper;
  private final AssignmentScoreMapper assignmentScoreMapper;
  private final LabelMapper labelMapper;

  @Inject
  protected ResourceMapper(
      @Nonnull CursorMapper<Resource, ResourceCursor> cursorMapper,
      @Nonnull SpaceMemberMapper spaceMemberMapper,
      @Nonnull AssignmentScoreMapper assignmentScoreMapper,
      @Nonnull LabelMapper labelMapper) {
    super(cursorMapper);
    this.spaceMemberMapper = spaceMemberMapper;
    this.assignmentScoreMapper = assignmentScoreMapper;
    this.labelMapper = labelMapper;
  }

  public @Nonnull ResourceDto toAppDto(
      @Nonnull Resource resource,
      @Nonnull Assignment assignment,
      @Nonnull Task task,
      @Nonnull Set<Label> labels,
      @Nonnull SpaceMember creator,
      @Nonnull User creatorUser,
      @Nullable ResourceSummaryDto parentFolderSummary,
      @Nonnull CursoredPageDto<ResourceSummaryDto> childrenResources) {
    return ResourceDto.newBuilder()
        .id(resource.getResourceId().asString())
        .assignmentId(assignment.getAssignmentId().asString())
        .assignmentScore(
            assignment.getScore() != null
                ? assignmentScoreMapper.toDto(assignment.getScore())
                : null)
        .taskTitle(task.getTitle().getText())
        .folder(resource.isFolder())
        .name(resource.getName().getText())
        .path(resource.getPathNonNull().getText())
        .mediaType(resource.getMediaType())
        .size(resource.getSize())
        .labels(labels.stream().map(labelMapper::toSummaryAppDto).collect(Collectors.toSet()))
        .creator(spaceMemberMapper.toSummaryAppDto(creator, creatorUser))
        .parentFolder(parentFolderSummary)
        .childrenResources(childrenResources)
        .build();
  }

  public @Nonnull ResourceSummaryDto toSummaryAppDto(
      @Nonnull Resource resource,
      @Nonnull Assignment assignment,
      @Nonnull Task task,
      @Nonnull Set<Label> labels,
      @Nonnull SpaceMember creator,
      @Nonnull User creatorUser) {
    return ResourceSummaryDto.newBuilder()
        .id(resource.getResourceId().asString())
        .assignmentId(assignment.getAssignmentId().asString())
        .assignmentScore(
            assignment.getScore() != null
                ? assignmentScoreMapper.toDto(assignment.getScore())
                : null)
        .taskTitle(task.getTitle().getText())
        .folder(resource.isFolder())
        .name(resource.getName().getText())
        .path(resource.getPathNonNull().getText())
        .mediaType(resource.getMediaType())
        .size(resource.getSize())
        .labels(labels.stream().map(labelMapper::toSummaryAppDto).collect(Collectors.toSet()))
        .creator(spaceMemberMapper.toSummaryAppDto(creator, creatorUser))
        .createdAt(resource.getCreatedAt())
        .build();
  }

  @Override
  public @Nonnull ResourceSummaryDto toListableAppDto(@Nonnull ResourceEntityDto entityDto) {
    return ResourceSummaryDto.newBuilder()
        .id(entityDto.resourceId().asString())
        .assignmentId(entityDto.assignmentId().asString())
        .assignmentScore(
            entityDto.assignmentScore() != null
                ? assignmentScoreMapper.toDto(entityDto.assignmentScore())
                : null)
        .taskTitle(entityDto.taskTitle().getText())
        .folder(entityDto.folder())
        .name(entityDto.name().getText())
        .path(entityDto.path().getText())
        .mediaType(entityDto.mediaType())
        .size(entityDto.size())
        .labels(
            entityDto.labels().stream()
                .map(labelMapper::toListableAppDto)
                .collect(Collectors.toSet()))
        .creator(spaceMemberMapper.toSummaryAppDto(entityDto.creator()))
        .createdAt(entityDto.createdAt())
        .build();
  }
}
