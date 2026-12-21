/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static java.util.stream.Collectors.toMap;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.commentIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.LockType;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command.ResourceCommentCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command.ResourceCommentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out.ResourceCommentDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.ResourceCommentMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.ResourceCommentQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceCommentEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.ResourceCommentService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource.ResourceLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment.ResourceCommentLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentText;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.ResourceCommentCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.ResourceCommentDomainService;

@Dependent
public class DefaultResourceCommentService extends AbstractApplicationService<ResourceComment>
    implements ResourceCommentService {

  private final Clock clock;
  private final ResourceRepository resourceRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final ResourceCommentDomainService resourceCommentDomainService;
  private final ResourceCommentRepository resourceCommentRepository;
  private final ResourceCommentQueryRepository resourceCommentQueryRepository;
  private final ResourceCommentMapper resourceCommentMapper;
  private final ResourceCommentEventPublisher eventPublisher;

  @Inject
  DefaultResourceCommentService(
      @Nonnull Clock clock,
      @Nonnull ResourceRepository resourceRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull ResourceCommentDomainService resourceCommentDomainService,
      @Nonnull ResourceCommentRepository resourceCommentRepository,
      @Nonnull ResourceCommentQueryRepository resourceCommentQueryRepository,
      @Nonnull ResourceCommentMapper resourceCommentMapper,
      @Nonnull ResourceCommentEventPublisher eventPublisher) {
    super(resourceCommentRepository);
    this.clock = clock;
    this.resourceRepository = resourceRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.resourceCommentDomainService = resourceCommentDomainService;
    this.resourceCommentRepository = resourceCommentRepository;
    this.resourceCommentQueryRepository = resourceCommentQueryRepository;
    this.resourceCommentMapper = resourceCommentMapper;
    this.eventPublisher = eventPublisher;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull ResourceCommentDto createComment(
      @Nonnull ResourceCommentCreationCommand creationCmd,
      @Nonnull ResourceCommentFetchOptions fetchOptions) {
    final Resource resource =
        resourceRepository
            .loadById(
                creationCmd.resourceId(),
                Loading.with(ResourceLoadableField.ASSIGNMENT_SPACE).includingTombstoned().build())
            .orElseThrow(() -> ResourceException.ofNotFound(creationCmd.resourceId()));
    final SpaceMember creator =
        spaceMemberRepository
            .loadBy(
                spaceMemberUserIdIs(creationCmd.creatorUserId())
                    .and(spaceOfTheSpaceMemberIs(resource.getSpace())),
                Loading.with(SpaceMemberLoadableField.USER).build())
            .orElseThrow(() -> SpaceMemberException.ofNotFoundForUser(creationCmd.creatorUserId()));

    final ResourceComment comment =
        resourceCommentDomainService.addCommentToResource(
            resource, creationCmd.text(), creator, clock.instant());

    eventPublisher.publish(comment.extractDomainEvents());

    return constructDto(comment, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull ResourceCommentDto updateComment(
      @Nonnull ResourceCommentUpdateCommand updateCmd,
      @Nonnull ResourceCommentFetchOptions fetchOptions) {
    final ResourceComment comment = loadComment(updateCmd.commentId(), fetchOptions);
    final Instant now = clock.instant();

    final NonNullableUpdate<ResourceCommentText> commentTextUpdate = updateCmd.commentText();
    if (commentTextUpdate != null) {
      resourceCommentDomainService.changeResourceCommentText(comment, commentTextUpdate.get(), now);
    }

    eventPublisher.publish(comment.extractDomainEvents());

    return constructDto(comment, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void tombstoneComment(@Nonnull ResourceCommentIdExt commentId) {
    final ResourceComment comment =
        resourceCommentRepository
            .loadById(
                commentId,
                Loading.with(ResourceCommentLoadableField.RESOURCE)
                    .lockingWith(LockType.OPTIMISTIC)
                    .build())
            .orElseThrow(() -> ResourceCommentException.ofNotFound(commentId));
    resourceCommentDomainService.tombstoneResourceComment(comment, clock.instant());
    eventPublisher.publish(comment.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull ResourceCommentDto getComment(@Nonnull ResourceCommentFetchQuery query) {
    final ResourceComment comment = loadComment(query.commentId(), query.fetchOptions());
    return constructDto(comment, query.fetchOptions());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<ResourceCommentDto> listComments(
      @Nonnull ResourceCommentListQuery query) {
    final CursoredPage<ResourceCommentEntityDto> comments =
        resourceCommentQueryRepository.findAll(query);
    return resourceCommentMapper.toAppPageDto(comments);
  }

  @Override
  public @Nonnull ResourceCommentCapabilities<DomainCapability> getCapabilities(
      @Nonnull ResourceCommentIdExt commentId, @Nullable UserIdExt userId) {
    return resourceCommentRepository
        .loadById(commentId, Loading.with(ResourceCommentLoadableField.RESOURCE_ASSIGNMENT).build())
        .map(c -> doGetCapabilities(c, userId))
        .orElseThrow(() -> ResourceCommentException.ofNotFound(commentId));
  }

  @Override
  public @Nonnull Map<ResourceCommentIdExt, ResourceCommentCapabilities<DomainCapability>>
      getCapabilities(@Nonnull Set<ResourceCommentIdExt> commentIds, @Nullable UserIdExt userId) {
    return resourceCommentRepository
        .loadAll(
            commentIdIsIn(commentIds),
            Loading.with(ResourceCommentLoadableField.RESOURCE_ASSIGNMENT).build())
        .stream()
        .collect(
            toMap(ResourceComment::getCommentId, comment -> doGetCapabilities(comment, userId)));
  }

  /**
   * Loads the comment alongside its {@code creator} (and {@code user}), and also its {@code
   * resource} (and {@code assignment}) depending on {@code fetchOptions}.
   *
   * @see #constructDto(ResourceComment, ResourceCommentFetchOptions)
   */
  private @Nonnull ResourceComment loadComment(
      @Nonnull ResourceCommentIdExt commentId, @Nonnull ResourceCommentFetchOptions fetchOptions) {
    final Set<ResourceCommentLoadableField> fieldsToLoad =
        new HashSet<>(
            Set.of(
                ResourceCommentLoadableField.CREATOR_USER,
                ResourceCommentLoadableField.RESOURCE_ASSIGNMENT));
    if (fetchOptions.fieldsToInclude().contains(ResourceCommentFetchOptionalField.CAPABILITIES)) {
      fieldsToLoad.add(ResourceCommentLoadableField.RESOURCE_ASSIGNMENT);
    }
    return resourceCommentRepository
        .loadById(commentId, Loading.with(fieldsToLoad).build())
        .orElseThrow(() -> ResourceCommentException.ofNotFound(commentId));
  }

  /**
   * Constructs a {@code ResourceCommentDto} from the provided {@code comment} and {@code
   * fetchOptions}
   *
   * <p><strong>Performance notes</strong>:
   *
   * <p>0-1 queries are performed depending on {@code fetchOptions}.
   *
   * <p>{@code comment} is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code creator} (and its {@code user}).
   *   <li>{@code resource} (and its {@code assignment}) - if {@link
   *       ResourceCommentFetchOptionalField#CAPABILITIES CAPABILITIES } is required in {@code
   *       fetchOptions}.
   * </ul>
   *
   * @see #loadComment(ResourceCommentIdExt, ResourceCommentFetchOptions)
   */
  private @Nonnull ResourceCommentDto constructDto(
      @Nonnull ResourceComment comment, @Nonnull ResourceCommentFetchOptions fetchOptions) {
    // optionally compute the domain capabilities
    final ResourceCommentCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(ResourceCommentFetchOptionalField.CAPABILITIES)
            ? doGetCapabilities(comment, fetchOptions.requesterUserId())
            : null;
    return resourceCommentMapper.toAppDto(
        comment, domainCapabilities, fetchOptions.fieldsToInclude());
  }

  /**
   * <strong>Performance note</strong>: {@code comment} is expected to be loaded with its {@code
   * resource} (and its {@code assignment}).
   */
  private @Nonnull ResourceCommentCapabilities<DomainCapability> doGetCapabilities(
      @Nonnull ResourceComment comment, @Nullable UserIdExt userId) {
    return new ResourceCommentCapabilities<>(
        resourceCommentDomainService.canChangeResourceCommentText(comment),
        resourceCommentDomainService.canTombstoneResourceComment(comment));
  }
}
