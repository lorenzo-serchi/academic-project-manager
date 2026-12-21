/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command.ResourceCommentCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.ResourceCommentDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.ResourceCommentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.TimeDistribution;

@ApplicationScoped
public class ResourceCommentGenerator {

  // parameters
  private static final Duration RESOURCE_COMMENT_CREATION_DURATION =
      Duration.of(365, ChronoUnit.DAYS);

  // distributions
  private static final Function<Set<SpaceMember>, SpaceMember> CREATOR =
      availableCreators ->
          GenerationContext.ofDefault()
              .faker()
              .options()
              .option(
                  availableCreators.stream()
                      .sorted(Comparator.comparing(SpaceMember::getIdNonNull))
                      .toArray(SpaceMember[]::new));

  private final TransactionUtils txUtils;
  private final AssignmentRepository assignmentRepository;
  private final ResourceCommentDomainService resourceCommentDomainService;
  private final ResourceCommentEventPublisher resourceCommentEventPublisher;

  @Inject
  public ResourceCommentGenerator(
      @Nonnull TransactionUtils txUtils,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull ResourceCommentDomainService resourceCommentDomainService,
      @Nonnull ResourceCommentEventPublisher resourceCommentEventPublisher) {
    this.txUtils = txUtils;
    this.assignmentRepository = assignmentRepository;
    this.resourceCommentDomainService = resourceCommentDomainService;
    this.resourceCommentEventPublisher = resourceCommentEventPublisher;
  }

  public @Nonnull ResourceCommentCreationCommand.Builder generateResourceCommentCreationCommand(
      @Nonnull Resource resource) {
    final Set<SpaceMember> assignmentParticipants =
        txUtils.runInNewTransaction(() ->
            assignmentRepository
                .loadById(resource.getAssignment().getAssignmentId())
                .orElseThrow()
                .getParticipants());
    return ResourceCommentCreationCommand.newBuilder()
        .resourceId(resource.getResourceId())
        .text(
            ModelGenerator.fromModel(ResourceCommentModel.ofDefault())
                .generateField(ResourceCommentModel::text))
        .creatorUserId(CREATOR.apply(assignmentParticipants).getUserId());
  }

  public @Nonnull ResourceComment generateResourceComment(
      @Nonnull Resource resource,
      @Nonnull Set<SpaceMember> availableCreators,
      @Nonnull ResourceCommentModel resourceCommentModel) {
    return doGenerateResourceComment(
        resource,
        resourceCommentModel,
        CREATOR.apply(availableCreators),
        InstantUtils.randomBetween(
            TimeRange.of(resource.getCreatedAt(), RESOURCE_COMMENT_CREATION_DURATION)));
  }

  public @Nonnull Set<ResourceComment> generateResourceComments(
      @Nonnull Resource resource, @Nonnull ResourceCommentModel resourceCommentModel, int count) {
    final Set<SpaceMember> assignmentParticipants =
        txUtils.runInNewTransaction(() ->
            assignmentRepository
                .loadById(resource.getAssignment().getAssignmentId())
                .orElseThrow()
                .getParticipants());
    return TimeDistribution.ofUniform(RESOURCE_COMMENT_CREATION_DURATION)
        .sampleInstants(resource.getCreatedAt(), count)
        .map(createdAt ->
            doGenerateResourceComment(
                resource, resourceCommentModel, CREATOR.apply(assignmentParticipants), createdAt))
        .collect(Collectors.toSet());
  }

  private @Nonnull ResourceComment doGenerateResourceComment(
      @Nonnull Resource resource,
      @Nonnull ResourceCommentModel resourceCommentModel,
      @Nonnull SpaceMember creator,
      @Nonnull Instant createdAt) {
    final ResourceComment resourceComment =
        resourceCommentDomainService.addCommentToResource(
            resource,
            ModelGenerator.fromModel(resourceCommentModel)
                .generateField(ResourceCommentModel::text),
            creator,
            createdAt);
    resourceCommentEventPublisher.publish(resourceComment.extractDomainEvents());
    return resourceComment;
  }
}
