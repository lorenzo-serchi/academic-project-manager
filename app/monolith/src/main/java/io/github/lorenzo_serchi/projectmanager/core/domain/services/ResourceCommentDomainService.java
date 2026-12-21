/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentText;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

@Dependent
public class ResourceCommentDomainService {

  // Domain Assertions
  /**
   * <strong>Performance note</strong>: {@code resourceComment} is expected to be loaded with its
   * {@code resource}.
   */
  private static final DomainAssertion<ResourceComment> commentTombstoning =
      (resourceComment, runner) -> {
        final Resource resource = resourceComment.getResource();
        if (resource.isFolder()) {
          runner.addException(ResourceCommentException.ofFoldersNotCommentable(resource.getName()));
        }
        if (resource.isDeleted()) {
          runner.addException(ResourceCommentException::ofNotChangeableOnDeletedResource);
        }
        if (resource.isArchived()) {
          runner.addException(ResourceCommentException::ofNotTombstoneableOnArchivedResource);
        }
      };

  /**
   * <strong>Performance note</strong>: {@code resourceComment} is expected to be loaded with its
   * {@code resource} (and its {@code assignment}).
   */
  private static final DomainAssertion<ResourceComment> commentTextChange =
      (resourceComment, runner) -> {
        final Resource resource = resourceComment.getResource();
        if (resource.isDeleted()) {
          runner.addException(ResourceCommentException::ofNotChangeableOnDeletedResource);
        } else if (resource.isArchived()) {
          runner.addException(ResourceCommentException::ofNotChangeableOnArchivedResource);
        }
        if (resource.getAssignment().isArchived()) {
          runner.addException(ResourceCommentException::ofNotChangeableInArchivedAssignment);
        }
        ResourceComment.textChange.runWith(resourceComment, runner);
      };

  private final ResourceCommentRepository resourceCommentRepository;
  private final ResourceRepository resourceRepository;
  private final AssignmentDomainService assignmentDomainService;

  @Inject
  public ResourceCommentDomainService(
      @Nonnull ResourceCommentRepository resourceCommentRepository,
      @Nonnull ResourceRepository resourceRepository,
      @Nonnull AssignmentDomainService assignmentDomainService) {
    this.resourceCommentRepository = resourceCommentRepository;
    this.resourceRepository = resourceRepository;
    this.assignmentDomainService = assignmentDomainService;
  }

  /**
   * <strong>Performance note</strong>: the {@code resource} is expected to be loaded with its
   * {@code assignment} (and its {@code space}).
   */
  public @Nonnull ResourceComment addCommentToResource(
      @Nonnull Resource resource,
      @Nonnull ResourceCommentText text,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    getCommentCreationAssertion().assertFor(resource, creator);
    final ResourceComment comment =
        ResourceCommentFactory.initializeComment(resource, text, creator, now);
    resourceCommentRepository.add(comment);
    resourceRepository.increaseResourceCommentsCount(resource, Resource.MAX_COMMENTS);
    return comment;
  }

  public void changeResourceCommentText(
      @Nonnull ResourceComment comment,
      @Nonnull ResourceCommentText updatedText,
      @Nonnull Instant now) {
    comment.changeText(updatedText, now);
  }

  /**
   * <strong>Performance note</strong>: {@code resourceComment} is expected to be loaded with its
   * {@code resource}.
   */
  public void tombstoneResourceComment(
      @Nonnull ResourceComment resourceComment, @Nonnull Instant now) {
    // FIXME [bug] need to check resource/assignment are not archived/deleted/etc...
    if (resourceComment.tombstone(now)) {
      resourceRepository.decreaseResourceCommentsCount(resourceComment.getResource());
    }
  }

  /**
   * <strong>Performance note</strong>: the {@code resource} is expected to be loaded with its its
   * {@code assignment} (and its {@code space}).
   */
  public DomainCapability canCreateComment(
      @Nonnull Resource resource, @Nullable SpaceMember creator) {
    return creator == null
        ? DomainCapability.ofUnavailable()
        : DomainCapability.fromDomainAssertion(getCommentCreationAssertion(), resource, creator);
  }

  /**
   * <strong>Performance note</strong>: the {@code comment} is expected to be loaded with its {@code
   * resource} (and its {@code assignment}).
   */
  public DomainCapability canChangeResourceCommentText(@Nonnull ResourceComment comment) {
    return DomainCapability.fromDomainAssertion(commentTextChange, comment);
  }

  /**
   * <strong>Performance note</strong>: the {@code comment} is expected to be loaded with its {@code
   * resource}.
   */
  public DomainCapability canTombstoneResourceComment(@Nonnull ResourceComment comment) {
    return DomainCapability.fromDomainAssertion(commentTombstoning, comment);
  }

  /**
   * <strong>Performance note</strong>: {@code resource} is expected to be loaded with its {@code
   * assignment} (and its {@code space}).
   */
  private @Nonnull BiDomainAssertion<Resource, SpaceMember> getCommentCreationAssertion() {
    return (resource, creator, runner) -> {
      if (resource.isFolder()) {
        runner.addException(ResourceCommentException.ofFoldersNotCommentable(resource.getName()));
      }
      if (resource.isDeleted()) {
        runner.addException(ResourceCommentException::ofDeletedResourceNotCommentable);
      }
      if (resource.isArchived()) {
        runner.addException(ResourceCommentException::ofArchivedResourceNotCommentable);
      }
      if (resource.getCommentsCount() == Resource.MAX_COMMENTS) {
        runner.addException(ResourceException.ofCommentsLimitReached(Resource.MAX_COMMENTS));
      }
      if (resource.getAssignment().isArchived()) {
        runner.addException(ResourceCommentException::ofNotCreatableInArchivedAssignment);
      }
      if (assignmentDomainService.isSpaceMemberNotParticipating(
          resource.getAssignment(), creator)) {
        throw ResourceCommentException.ofCreatorMustBeParticipantOfAssignment();
      }
    };
  }
}
