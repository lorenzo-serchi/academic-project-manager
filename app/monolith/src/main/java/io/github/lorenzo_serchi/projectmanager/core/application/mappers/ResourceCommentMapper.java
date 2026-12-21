/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out.ResourceCommentDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out.ResourceCommentDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceCommentEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.ResourceCommentCapabilities;

@ApplicationScoped
public class ResourceCommentMapper {

  private final SpaceMemberMapper spaceMemberMapper;
  private final PageMapper pageMapper;

  @Inject
  protected ResourceCommentMapper(
      @Nonnull SpaceMemberMapper spaceMemberMapper, @Nonnull PageMapper pageMapper) {
    this.spaceMemberMapper = spaceMemberMapper;
    this.pageMapper = pageMapper;
  }

  /**
   * Map the provided {@code comment} to a {@code ResourceCommentDto} with fields set based on
   * {@code fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>: the comment is expected to be loaded with its {@code
   * creator} (and its {@code user}).
   *
   * @throws NullPointerException if {@code domainCapabilities} is {@code null} and {@link
   *     ResourceCommentFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}
   */
  public @Nonnull ResourceCommentDto toAppDto(
      @Nonnull ResourceComment comment,
      @Nullable ResourceCommentCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<ResourceCommentFetchOptionalField> fieldsToInclude) {
    final var commentDto = toAppDtoBuilder(comment);
    for (ResourceCommentFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case CAPABILITIES ->
                commentDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return commentDto.build();
  }

  public @Nonnull CursoredPageDto<ResourceCommentDto> toAppPageDto(
      @Nonnull CursoredPage<ResourceCommentEntityDto> entityDtos) {
    return pageMapper.toAppDto(entityDtos, this::doToAppDto);
  }

  /**
   * Map the provided {@code comment} to a {@code ResourceCommentDto.Builder} with non-optional
   * fields set.
   */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull ResourceComment comment) {
    return ResourceCommentDto.newBuilder()
        .id(comment.getCommentId().toString())
        .text(comment.getText().toString())
        .createdAt(comment.getCreatedAt())
        .modifiedAt(comment.getModifiedAt())
        .creator(spaceMemberMapper.toSummaryAppDto(comment.getCreator()));
  }

  private @Nonnull ResourceCommentDto doToAppDto(@Nonnull ResourceCommentEntityDto entityDto) {
    return ResourceCommentDto.newBuilder()
        .id(entityDto.commentId().toString())
        .text(entityDto.text().toString())
        .createdAt(entityDto.createdAt())
        .modifiedAt(entityDto.modifiedAt())
        .creator(spaceMemberMapper.toSummaryAppDto(entityDto.creator()))
        .build();
  }
}
