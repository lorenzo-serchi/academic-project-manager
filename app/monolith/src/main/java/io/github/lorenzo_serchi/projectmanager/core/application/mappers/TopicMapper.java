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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TopicEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TopicMessageEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;

@ApplicationScoped
public class TopicMapper {

  private final TopicUrgencyMapper topicUrgencyMapper;
  private final LabelMapper labelMapper;
  private final SpaceMemberMapper spaceMemberMapper;
  private final TopicMessageMapper topicMessageMapper;
  private final PageMapper pageMapper;

  @Inject
  public TopicMapper(
      @Nonnull TopicUrgencyMapper topicUrgencyMapper,
      @Nonnull LabelMapper labelMapper,
      @Nonnull SpaceMemberMapper spaceMemberMapper,
      @Nonnull TopicMessageMapper topicMessageMapper,
      @Nonnull PageMapper pageMapper) {
    this.topicUrgencyMapper = topicUrgencyMapper;
    this.labelMapper = labelMapper;
    this.spaceMemberMapper = spaceMemberMapper;
    this.topicMessageMapper = topicMessageMapper;
    this.pageMapper = pageMapper;
  }

  /**
   * Map the provided {@code topic} to a {@code TopicDto} with fields set based on {@code
   * fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>: the topic is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code creator} (and {@code user}) - if {@link TopicFetchOptionalField#CREATOR CREATOR}
   *       is in {@code fieldsToInclude}.
   * </ul>
   *
   * @throws NullPointerException if:
   *     <ul>
   *       <li>{@code topicLabels} is {@code null} and {@link TopicFetchOptionalField#LABELS LABELS}
   *           is in {@code fieldsToInclude}
   *     </ul>
   *     <li>{@code topicRootMessages} is {@code null} and {@link
   *         TopicFetchOptionalField#ROOT_MESSAGES ROOT_MESSAGES} is in {@code fieldsToInclude}
   *     <li>{@code domainCapabilities} is {@code null} and {@link
   *         TopicFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}
   *     </ul>
   */
  public @Nonnull TopicDto toAppDto(
      @Nonnull Topic topic,
      @Nullable CursoredPage<LabelEntityDto> topicLabels,
      @Nullable CursoredPage<TopicMessageEntityDto> topicRootMessages,
      @Nullable TopicCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<TopicFetchOptionalField> fieldsToInclude) {
    final var topicDto =
        TopicDto.newBuilder()
            // non-optional fields
            .id(topic.getTopicId().toString())
            .title(topic.getTitle().getText())
            .body(topic.getBody().getText())
            .urgency(topicUrgencyMapper.toDto(topic.getUrgency()))
            .locked(topic.isLocked())
            .createdAt(topic.getCreatedAt())
            .modifiedAt(topic.getModifiedAt())
            .lastActiveAt(topic.getLastActiveAt())
            .messagesCount(topic.getMessagesCount());
    for (TopicFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case CREATOR ->
                topicDto.creator(
                    spaceMemberMapper.toAppDto(
                        topic.getCreator(), null, Set.of(SpaceMemberFetchOptionalField.USER)));
            case LABELS ->
                topicDto.labels(
                    labelMapper.toSummaryAppPageDto(Objects.requireNonNull(topicLabels)));
            case ROOT_MESSAGES ->
                topicDto.rootMessages(
                    topicMessageMapper.toAppPageDto(Objects.requireNonNull(topicRootMessages)));
            case CAPABILITIES ->
                topicDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return topicDto.build();
  }

  public @Nonnull CursoredPageDto<TopicDto> toAppPageDto(
      @Nonnull CursoredPage<TopicEntityDto> entityDtos,
      @Nonnull Set<TopicListOptionalField> fieldsToInclude) {
    return pageMapper.toAppDto(entityDtos, entityDto -> doToAppDto(entityDto, fieldsToInclude));
  }

  private @Nonnull TopicDto doToAppDto(
      @Nonnull TopicEntityDto entityDto, @Nonnull Set<TopicListOptionalField> fieldsToLoad) {
    // non-optional fields
    final var topicDto =
        TopicDto.newBuilder()
            .id(entityDto.topicId().toString())
            .title(entityDto.title().getText())
            .body(entityDto.bodySummary())
            .urgency(topicUrgencyMapper.toDto(entityDto.urgency()))
            .locked(entityDto.locked())
            .createdAt(entityDto.createdAt())
            .modifiedAt(entityDto.modifiedAt())
            .lastActiveAt(entityDto.lastActiveAt())
            .messagesCount(entityDto.messagesCount());
    for (TopicListOptionalField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case CREATOR ->
                topicDto.creator(
                    spaceMemberMapper.toAppDto(
                        Objects.requireNonNull(entityDto.creator()),
                        Set.of(SpaceMemberListOptionalField.USER)));
            case LABELS ->
                topicDto.labels(
                    labelMapper.toSummaryAppPageDto(Objects.requireNonNull(entityDto.labels())));
            case ROOT_MESSAGES ->
                topicDto.rootMessages(
                    topicMessageMapper.toAppPageDto(
                        Objects.requireNonNull(entityDto.rootMessages())));
          };
    }
    return topicDto.build();
  }
}
