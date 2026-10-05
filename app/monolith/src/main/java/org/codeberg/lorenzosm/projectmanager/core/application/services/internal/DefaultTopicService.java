/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services.internal;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelSpecification.labelIdIsIn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelSpecification.labelIsAssignedToTopic;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelSpecification.spaceOfTheLabelIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.messageHasNoParent;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.topicOfMessageHasId;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.MapPersistenceExceptions;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.common.application.util.NonNullableUpdate;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.command.TopicCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.command.TopicLabelAssignmentCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.command.TopicUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicFetchOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.out.TopicCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.out.TopicDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.mappers.TopicMapper;
import org.codeberg.lorenzosm.projectmanager.core.application.query.LabelQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.TopicMessageQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.TopicQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.LabelEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TopicEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TopicMessageEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.services.TopicService;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment.AssignmentLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label.LabelLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.Topic;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.Topic.TopicLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicBody;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicTitle;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicUrgency;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.events.TopicEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.TopicDomainService;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.TopicMessageDomainService;

@Dependent
public class DefaultTopicService extends AbstractApplicationService<Topic> implements TopicService {

  private final Clock clock;
  private final TopicMapper topicMapper;
  private final TopicQueryRepository topicQueryRepository;
  private final TopicMessageQueryRepository messageQueryRepository;
  private final AssignmentRepository assignmentRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final LabelRepository labelRepository;
  private final LabelQueryRepository labelQueryRepository;
  private final TopicDomainService topicDomainService;
  private final TopicMessageDomainService topicMessageDomainService;
  private final TopicEventPublisher eventPublisher;
  private final TopicRepository topicRepository;

  @Inject
  DefaultTopicService(
      @Nonnull Clock clock,
      @Nonnull TopicMapper topicMapper,
      @Nonnull TopicQueryRepository topicQueryRepository,
      @Nonnull TopicMessageQueryRepository messageQueryRepository,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull LabelRepository labelRepository,
      @Nonnull LabelQueryRepository labelQueryRepository,
      @Nonnull TopicDomainService topicDomainService,
      @Nonnull TopicMessageDomainService topicMessageDomainService,
      @Nonnull TopicEventPublisher eventPublisher,
      @Nonnull TopicRepository topicRepository) {
    super(topicRepository);
    this.clock = clock;
    this.topicMapper = topicMapper;
    this.topicQueryRepository = topicQueryRepository;
    this.messageQueryRepository = messageQueryRepository;
    this.assignmentRepository = assignmentRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.labelRepository = labelRepository;
    this.labelQueryRepository = labelQueryRepository;
    this.topicDomainService = topicDomainService;
    this.topicMessageDomainService = topicMessageDomainService;
    this.eventPublisher = eventPublisher;
    this.topicRepository = topicRepository;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TopicDto createTopic(
      @Nonnull TopicCreationCommand creationCmd, @Nonnull TopicFetchOptions fetchOptions) {
    final Assignment assignment =
        assignmentRepository
            .loadById(
                creationCmd.assignmentId(),
                Loading.with(AssignmentLoadableField.SPACE)
                    .andWith(AssignmentLoadableField.TASK)
                    .build())
            .orElseThrow(() -> AssignmentException.ofNotFound(creationCmd.assignmentId()));
    final SpaceMember creator =
        spaceMemberRepository
            .loadBy(
                spaceMemberUserIdIs(creationCmd.creatorUserId())
                    .and(spaceOfTheSpaceMemberIs(assignment.getSpace())),
                Loading.with(SpaceMemberLoadableField.USER).build())
            .orElseThrow(() -> SpaceMemberException.ofNotFoundForUser(creationCmd.creatorUserId()));
    final Set<Label> labels =
        labelRepository.loadAll(
            labelIdIsIn(creationCmd.labelIds()).and(spaceOfTheLabelIs(assignment.getSpace())),
            Loading.with(LabelLoadableField.SPACE).build());

    final Topic topic =
        topicDomainService.createTopic(
            assignment,
            creationCmd.title(),
            creationCmd.body(),
            creator,
            creationCmd.urgency(),
            labels,
            clock.instant());

    eventPublisher.publish(topic.extractDomainEvents());

    return constructDto(topic, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TopicDto updateTopic(
      @Nonnull TopicUpdateCommand updateCmd, @Nonnull TopicFetchOptions fetchOptions) {
    final Topic topic = loadTopic(updateCmd.topicId(), fetchOptions);
    final Instant now = clock.instant();

    final NonNullableUpdate<TopicTitle> titleUpdate = updateCmd.title();
    if (titleUpdate != null) {
      topicDomainService.changeTopicTitle(topic, titleUpdate.get(), now);
    }
    final NonNullableUpdate<TopicBody> bodyUpdate = updateCmd.body();
    if (bodyUpdate != null) {
      topicDomainService.changeTopicBody(topic, bodyUpdate.get(), now);
    }
    final NonNullableUpdate<TopicUrgency> urgencyUpdate = updateCmd.urgency();
    if (urgencyUpdate != null) {
      topicDomainService.changeTopicUrgency(topic, urgencyUpdate.get(), now);
    }
    final NonNullableUpdate<Boolean> lockedUpdate = updateCmd.locked();
    if (lockedUpdate != null) {
      topicDomainService.changeTopicLockedStatus(topic, lockedUpdate.get(), now);
    }

    eventPublisher.publish(topic.extractDomainEvents());

    return constructDto(topic, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void addLabelToTopic(@Nonnull TopicLabelAssignmentCommand command) {
    final Topic topic =
        topicRepository
            .loadById(command.topicId(), Loading.with(TopicLoadableField.ASSIGNMENT_SPACE).build())
            .orElseThrow(() -> TopicException.ofNotFound(command.topicId()));
    final Label label =
        labelRepository
            .loadById(command.labelId(), Loading.with(LabelLoadableField.SPACE).build())
            .orElseThrow(() -> LabelException.ofNotFound(command.labelId()));
    topicDomainService.addLabelToTopic(topic, label, clock.instant());
    eventPublisher.publish(topic.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void removeLabelFromTopic(@Nonnull TopicLabelAssignmentCommand command) {
    final Topic topic =
        topicRepository
            .loadById(command.topicId())
            .orElseThrow(() -> TopicException.ofNotFound(command.topicId()));
    final Label label =
        labelRepository
            .loadById(command.labelId())
            .orElseThrow(() -> LabelException.ofNotFound(command.labelId()));
    topicDomainService.removeLabelFromTopic(topic, label, clock.instant());
    eventPublisher.publish(topic.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void tombstoneTopic(@Nonnull TopicIdExt topicId) {
    final Topic topic =
        topicRepository.loadById(topicId).orElseThrow(() -> TopicException.ofNotFound(topicId));
    topicDomainService.tombstoneTopic(topic, clock.instant());
    eventPublisher.publish(topic.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<TopicDto> listTopics(@Nonnull TopicListQuery query) {
    final CursoredPage<TopicEntityDto> topics = topicQueryRepository.findAll(query);
    return topicMapper.toAppPageDto(topics, query.fieldsToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TopicDto getTopic(@Nonnull TopicFetchQuery query) {
    final Topic topic = loadTopic(query.topicId(), query.fetchOptions());
    return constructDto(topic, query.fetchOptions());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull TopicCapabilities<DomainCapability> getDomainCapabilities(
      @Nonnull TopicIdExt topicId, @Nullable UserIdExt userId) {
    final Topic topic =
        topicRepository
            .loadById(topicId, Loading.with(TopicLoadableField.ASSIGNMENT_SPACE).build())
            .orElseThrow(() -> TopicException.ofNotFound(topicId));
    return doGetDomainCapabilities(topic, userId);
  }

  /**
   * Loads the topic alongside its {@code creator} (and its {@code user}), and optionally its {@code
   * labels} and {@code assignment} (and its {@code space}) based on {@code fetchOptions}.
   *
   * <p><strong>Performance note</strong>: 1 query is performed.
   *
   * @see #constructDto(Topic, TopicFetchOptions)
   */
  private @Nonnull Topic loadTopic(
      @Nonnull TopicIdExt topicId, @Nonnull TopicFetchOptions fetchOptions) {
    final var fieldsToLoad =
        new HashSet<>(Set.of(TopicLoadableField.CREATOR, TopicLoadableField.CREATOR_USER));
    if (fetchOptions.fieldsToInclude().contains(TopicFetchOptionalField.LABELS)) {
      fieldsToLoad.add(TopicLoadableField.LABELS);
    }
    if (fetchOptions.fieldsToInclude().contains(TopicFetchOptionalField.CAPABILITIES)) {
      fieldsToLoad.add(TopicLoadableField.ASSIGNMENT_SPACE);
    }
    return topicRepository
        .loadById(topicId, Loading.with(fieldsToLoad).build())
        .orElseThrow(() -> TopicException.ofNotFound(topicId));
  }

  /**
   * Constructs a {@code TopicDto} from the provided {@code topic} and {@code fetchOptions}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <p>The {@code topic} is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code creator} (and {@code user})
   *   <li>{@code labels} if {@link TopicFetchOptionalField#LABELS LABELS} is requested in {@code
   *       fetchOptions}
   *   <li>{@code assignment} (and its {@code space}) if {@link TopicFetchOptionalField#CAPABILITIES
   *       CAPABILITIES} is requested in {@code fetchOptions}
   * </ul>
   *
   * <p>0-4 queries are performed. In particular:
   *
   * <ul>
   *   <li>1 additional query is performed if {@link TopicFetchOptionalField#ROOT_MESSAGES
   *       ROOT_MESSAGES} is requested in {@code fetchOptions}
   *   <li>1-3 additional queries are performed if {@link TopicFetchOptionalField#CAPABILITIES
   *       CAPABILITIES} is a requested optional field in {@code fetchOptions}
   * </ul>
   *
   * @see #loadTopic(TopicIdExt, TopicFetchOptions)
   */
  private @Nonnull TopicDto constructDto(
      @Nonnull Topic topic, @Nonnull TopicFetchOptions fetchOptions) {
    // optionally fetch topic labels
    final CursoredPage<LabelEntityDto> topicLabels =
        fetchOptions.fieldsToInclude().contains(TopicFetchOptionalField.LABELS)
            ? labelQueryRepository.findAll(
                LabelListQuery.newBuilder(clock.instant())
                    .filterBy(labelIsAssignedToTopic(topic))
                    .sortBy(fetchOptions.labelsSortRules())
                    .limit(fetchOptions.labelsLimit())
                    .build())
            : null;

    // optionally fetch root messages of the topic
    final CursoredPage<TopicMessageEntityDto> topicRootMessages =
        fetchOptions.fieldsToInclude().contains(TopicFetchOptionalField.ROOT_MESSAGES)
            ? messageQueryRepository.findAll(
                TopicMessageListQuery.newBuilder(clock.instant())
                    .filterBy(topicOfMessageHasId(topic.getTopicId()).and(messageHasNoParent()))
                    .sortBy(fetchOptions.rootMessagesSortRules())
                    .limit(fetchOptions.rootMessagesLimit())
                    .build())
            : null;

    // optionally calculate topic capabilities
    final TopicCapabilities<DomainCapability> topicCapabilities =
        fetchOptions.fieldsToInclude().contains(TopicFetchOptionalField.CAPABILITIES)
            ? doGetDomainCapabilities(topic, fetchOptions.requesterUserId())
            : null;

    return topicMapper.toAppDto(
        topic, topicLabels, topicRootMessages, topicCapabilities, fetchOptions.fieldsToInclude());
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code topic} is expected to be loaded with its {@code assignment} (and its {@code
   *       space}).
   *   <li>1-3 queries are performed.
   * </ul>
   */
  private @Nonnull TopicCapabilities<DomainCapability> doGetDomainCapabilities(
      @Nonnull Topic topic, @Nullable UserIdExt userId) {
    // load the space member
    final SpaceMember userAsSpaceMember =
        userId != null
            ? spaceMemberRepository
                .loadBy(
                    spaceMemberUserIdIs(userId)
                        .and(spaceOfTheSpaceMemberIs(topic.getAssignment().getSpace())))
                .orElse(null)
            : null;
    return new TopicCapabilities<>(
        topicMessageDomainService.canAddMessageToTopic(topic, null, userAsSpaceMember),
        topicDomainService.canChangeTopicTitle(topic),
        topicDomainService.canChangeTopicBody(topic),
        topicDomainService.canChangeTopicUrgency(topic),
        topicDomainService.canLockTopic(topic),
        topicDomainService.canUnlockTopic(topic),
        topicDomainService.canAddTopicLabels(topic),
        topicDomainService.canRemoveTopicLabels(topic));
  }
}
