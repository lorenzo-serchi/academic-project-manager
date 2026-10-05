/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.application.mappers.PageMapper;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.out.TopicMessageCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.out.TopicMessageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.out.TopicMessageDto.Builder;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TopicMessageEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessage;

@ApplicationScoped
public class TopicMessageMapper {

  private final SpaceMemberMapper spaceMemberMapper;
  private final PageMapper pageMapper;

  @Inject
  public TopicMessageMapper(
      @Nonnull SpaceMemberMapper spaceMemberMapper, @Nonnull PageMapper pageMapper) {
    this.spaceMemberMapper = spaceMemberMapper;
    this.pageMapper = pageMapper;
  }

  /**
   * Map the provided {@code message} to a {@code TopicMessageDto} with fields set based on {@code
   * fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>: the message is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code creator} (and its {@code user}).
   *   <li>{@code parentMessage}.
   * </ul>
   *
   * @throws NullPointerException if {@code domainCapabilities} is {@code null} and {@link
   *     TopicMessageFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}
   */
  public @Nonnull TopicMessageDto toAppDto(
      @Nonnull TopicMessage message,
      @Nullable TopicMessageCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<TopicMessageFetchOptionalField> fieldsToInclude) {
    final var messageDto = toAppDtoBuilder(message);
    for (TopicMessageFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case CAPABILITIES ->
                messageDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return messageDto.build();
  }

  public @Nonnull TopicMessageDto toAppDto(@Nonnull TopicMessageEntityDto entityDto) {
    return doToAppDto(entityDto);
  }

  public @Nonnull CursoredPageDto<TopicMessageDto> toAppPageDto(
      @Nonnull CursoredPage<TopicMessageEntityDto> entityDtos) {
    return pageMapper.toAppDto(entityDtos, this::toAppDto);
  }

  /**
   * Map the provided {@code message} to a {@code TopicMessageDto.Builder} with non-optional fields
   * set.
   *
   * <p><strong>Performance notes</strong>: the message is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code creator} (and its {@code user}).
   *   <li>{@code parentMessage}.
   * </ul>
   */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull TopicMessage message) {
    return TopicMessageDto.newBuilder()
        .id(message.getMessageId().toString())
        .text(message.getText().toString())
        .createdAt(message.getCreatedAt())
        .modifiedAt(message.getModifiedAt())
        .creator(
            spaceMemberMapper.toAppDto(
                message.getCreator(), null, Set.of(SpaceMemberFetchOptionalField.USER)))
        .parentMessageId(
            message.getParentMessage() != null
                ? message.getParentMessage().getMessageId().toString()
                : null)
        .replyCount(message.getChildrenCount());
  }

  private @Nonnull TopicMessageDto doToAppDto(@Nonnull TopicMessageEntityDto entityDto) {
    return TopicMessageDto.newBuilder()
        .id(entityDto.messageId().toString())
        .text(entityDto.text().toString())
        .createdAt(entityDto.createdAt())
        .modifiedAt(entityDto.modifiedAt())
        .creator(
            spaceMemberMapper.toAppDto(
                entityDto.creator(), Set.of(SpaceMemberListOptionalField.USER)))
        .parentMessageId(
            entityDto.parentMessageId() != null ? entityDto.parentMessageId().toString() : null)
        .replyCount(entityDto.replyCount())
        .build();
  }
}
