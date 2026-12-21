/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.parentMessageIdIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.command.TopicMessageCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.command.TopicMessageUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessageCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.TopicMessageMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.TopicMessageQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TopicMessageEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TopicMessageService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic.TopicLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage.TopicMessageLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageText;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.events.TopicMessageEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TopicMessageDomainService;

@Dependent
public class DefaultTopicMessageService extends AbstractApplicationService<TopicMessage>
    implements TopicMessageService {

  private final Clock clock;
  private final TopicRepository topicRepository;
  private final TopicMessageDomainService topicMessageDomainService;
  private final TopicMessageQueryRepository messageQueryRepository;
  private final TopicMessageRepository topicMessageRepository;
  private final TopicMessageMapper topicMessageMapper;
  private final SpaceMemberRepository spaceMemberRepository;
  private final TopicMessageEventPublisher eventPublisher;

  @Inject
  DefaultTopicMessageService(
      @Nonnull Clock clock,
      @Nonnull TopicRepository topicRepository,
      @Nonnull TopicMessageDomainService topicMessageDomainService,
      @Nonnull TopicMessageQueryRepository messageQueryRepository,
      @Nonnull TopicMessageRepository topicMessageRepository,
      @Nonnull TopicMessageMapper topicMessageMapper,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull TopicMessageEventPublisher eventPublisher) {
    super(topicMessageRepository);
    this.clock = clock;
    this.topicRepository = topicRepository;
    this.topicMessageDomainService = topicMessageDomainService;
    this.messageQueryRepository = messageQueryRepository;
    this.topicMessageRepository = topicMessageRepository;
    this.topicMessageMapper = topicMessageMapper;
    this.spaceMemberRepository = spaceMemberRepository;
    this.eventPublisher = eventPublisher;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TopicMessageDto createMessage(
      @Nonnull TopicMessageCreationCommand creationCmd,
      @Nonnull TopicMessageFetchOptions fetchOptions) {
    final Topic topic =
        topicRepository
            .loadById(
                creationCmd.topicId(), Loading.with(TopicLoadableField.ASSIGNMENT_SPACE).build())
            .orElseThrow(() -> TopicException.ofNotFound(creationCmd.topicId()));
    final TopicMessage parentMessage =
        creationCmd.parentMessageId() != null
            ? topicMessageRepository
                .loadBy(parentMessageIdIs(creationCmd.parentMessageId()))
                .orElseThrow(() -> TopicMessageException.ofNotFound(creationCmd.parentMessageId()))
            : null;
    final SpaceMember messageCreator =
        spaceMemberRepository
            .loadBy(
                spaceMemberUserIdIs(creationCmd.creatorUserId())
                    .and(spaceOfTheSpaceMemberIs(topic.getAssignment().getSpace())),
                Loading.with(SpaceMemberLoadableField.USER).build())
            .orElseThrow(() -> SpaceMemberException.ofNotFoundForUser(creationCmd.creatorUserId()));

    final TopicMessage message =
        topicMessageDomainService.addMessageToTopic(
            topic, parentMessage, creationCmd.text(), messageCreator, clock.instant());

    eventPublisher.publish(message.extractDomainEvents());

    return constructDto(message, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TopicMessageDto updateMessage(
      @Nonnull TopicMessageUpdateCommand updateCmd,
      @Nonnull TopicMessageFetchOptions fetchOptions) {
    final TopicMessage message = loadMessage(updateCmd.messageId(), fetchOptions);
    final Instant now = clock.instant();

    final NonNullableUpdate<TopicMessageText> messageTextUpdate = updateCmd.messageText();
    if (messageTextUpdate != null) {
      topicMessageDomainService.changeTopicMessageText(message, messageTextUpdate.get(), now);
    }

    eventPublisher.publish(message.extractDomainEvents());

    return constructDto(message, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void tombstoneMessage(@Nonnull TopicMessageIdExt messageId) {
    final TopicMessage message =
        topicMessageRepository
            .loadById(messageId)
            .orElseThrow(() -> TopicMessageException.ofNotFound(messageId));
    topicMessageDomainService.tombstoneTopicMessage(message, clock.instant());
    eventPublisher.publish(message.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<TopicMessageDto> listMessages(
      @Nonnull TopicMessageListQuery query) {
    final CursoredPage<TopicMessageEntityDto> messages = messageQueryRepository.findAll(query);
    return topicMessageMapper.toAppPageDto(messages);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TopicMessageDto getMessage(@Nonnull TopicMessageFetchQuery query) {
    final TopicMessage topicMessage = loadMessage(query.messageId(), query.fetchOptions());
    return constructDto(topicMessage, query.fetchOptions());
  }

  private @Nonnull TopicMessage loadMessage(
      @Nonnull TopicMessageIdExt messageId, @Nonnull TopicMessageFetchOptions fetchOptions) {
    final Set<TopicMessageLoadableField> fieldsToLoad =
        new HashSet<>(
            Set.of(TopicMessageLoadableField.CREATOR_USER, TopicMessageLoadableField.PARENT));
    if (fetchOptions.fieldsToInclude().contains(TopicMessageFetchOptionalField.CAPABILITIES)) {
      fieldsToLoad.add(TopicMessageLoadableField.TOPIC_ASSIGNMENT_SPACE);
    }
    return topicMessageRepository
        .loadById(messageId, Loading.with(fieldsToLoad).build())
        .orElseThrow(() -> TopicMessageException.ofNotFound(messageId));
  }

  /**
   * Constructs a {@code TopicMessageDto} from the provided {@code message} and {@code fetchOptions}
   *
   * <p><strong>Performance note</strong>: {@code message} is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code creator} (and its {@code user}).
   *   <li>{@code parentMessage}.
   *   <li>{@code topic} (and its {@code assignment} with its {@code space}) - if {@link
   *       TopicMessageFetchOptionalField#CAPABILITIES CAPABILITIES} is required in {@code
   *       fetchOptions}.
   * </ul>
   */
  private @Nonnull TopicMessageDto constructDto(
      @Nonnull TopicMessage message, @Nonnull TopicMessageFetchOptions fetchOptions) {
    // optionally compute the domain capabilities
    final TopicMessageCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(TopicMessageFetchOptionalField.CAPABILITIES)
            ? doGetCapabilities(message, fetchOptions.requesterUserId())
            : null;
    return topicMessageMapper.toAppDto(message, domainCapabilities, fetchOptions.fieldsToInclude());
  }

  /**
   * <strong>Performance note</strong>: {@code message} is expected to be loaded with its {@code
   * topic} (and its {@code assignment} with its {@code space}).
   */
  private @Nonnull TopicMessageCapabilities<DomainCapability> doGetCapabilities(
      @Nonnull TopicMessage message, @Nullable UserIdExt userId) {
    // load the requester as a space member
    final SpaceMember userAsSpaceMember =
        userId != null
            ? spaceMemberRepository
                .loadBy(
                    spaceMemberUserIdIs(userId)
                        .and(
                            spaceOfTheSpaceMemberIs(message.getTopic().getAssignment().getSpace())),
                    Loading.with(SpaceMemberLoadableField.USER).build())
                .orElse(null)
            : null;
    return new TopicMessageCapabilities<>(
        topicMessageDomainService.canAddMessageToTopic(
            message.getTopic(), message, userAsSpaceMember),
        topicMessageDomainService.canChangeMessageText(message),
        topicMessageDomainService.canTombstoneMessage(message));
  }
}
