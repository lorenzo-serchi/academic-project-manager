/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import static java.util.stream.Collectors.toMap;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events.SpaceMemberEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.SpaceMemberDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.AppModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.TimeDistribution;

@ApplicationScoped
public class SpaceMemberGenerator {

  private final SpaceMemberDomainService spaceMemberDomainService;
  private final SpaceMemberEventPublisher spaceMemberEventPublisher;

  @Inject
  SpaceMemberGenerator(
      @Nonnull SpaceMemberDomainService spaceMemberDomainService,
      @Nonnull SpaceMemberEventPublisher spaceMemberEventPublisher) {
    this.spaceMemberDomainService = spaceMemberDomainService;
    this.spaceMemberEventPublisher = spaceMemberEventPublisher;
  }

  public @Nonnull SpaceMemberCreationCommand.Builder generateSpaceMemberCreationCmd(
      @Nonnull User student, @Nonnull Space space, @Nonnull SpaceMemberModel spaceMemberModel) {
    final ModelGenerator<SpaceMemberModel> modelGenerator =
        ModelGenerator.fromModel(spaceMemberModel);

    final var creationCmd =
        SpaceMemberCreationCommand.newBuilder()
            .spaceId(space.getSpaceId())
            .userId(student.getUserId())
            // the Domain Service should be injected with a dummy password hasher
            .password("anyPassword");

    final SpaceRole spaceRole = modelGenerator.generateField(SpaceMemberModel::role);
    creationCmd.role(spaceRole);

    final Integer activeAdvisoriesLimit =
        modelGenerator.generateNullableField(model -> model.activeAdvisoriesLimit(spaceRole));
    if (activeAdvisoriesLimit != null) {
      creationCmd.activeAdvisoriesLimit(activeAdvisoriesLimit);
    }

    return creationCmd;
  }

  public @Nonnull SpaceMember generateSpaceMember(
      @Nonnull Space space, @Nonnull User student, @Nonnull SpaceMemberModel spaceMemberModel) {
    return doGenerateSpaceMember(
        space,
        student,
        spaceMemberModel,
        InstantUtils.randomBetween(AppModel.getDefaultSpaceMemberCreationRange()));
  }

  public @Nonnull Set<SpaceMember> generateSpaceMembers(
      @Nonnull Space space,
      @Nonnull Set<User> students,
      @Nonnull SpaceMemberModel spaceMemberModel,
      @Nonnull TimeRange timeRange) {
    return doGenerateSpaceMembers(space, students, spaceMemberModel, timeRange);
  }

  /** <strong>Usage note</strong>: {@code spaces} are expected to already have been persisted. */
  public @Nonnull Map<Space, Set<SpaceMember>> generateSpaceMembers(
      @Nonnull Set<Space> spaces,
      @Nonnull Set<User> students,
      @Nonnull SpaceMemberModel spaceMemberModel) {
    final Map<Space, Set<SpaceMember>> membersBySpace =
        spaces.stream().collect(toMap(Function.identity(), space -> new HashSet<>()));
    for (User student : students) {
      spaces.stream()
          .filter(space ->
              spaceMemberDomainService.canUserJoinSpace(space, student).isGranted()
                  && (membersBySpace.get(space).isEmpty()
                      // to reduce clustering
                      || GenerationContext.sampleDefaultBernoulli(
                          (double) 1 / membersBySpace.get(space).size())))
          .forEach(spaceToJoin ->
              membersBySpace
                  .get(spaceToJoin)
                  .add(
                      doGenerateSpaceMember(
                          spaceToJoin,
                          student,
                          spaceMemberModel,
                          InstantUtils.randomBetween(
                              AppModel.getDefaultAssignmentCreationRange()))));
    }
    return membersBySpace;
  }

  private @Nonnull Set<SpaceMember> doGenerateSpaceMembers(
      @Nonnull Space space,
      @Nonnull Set<User> students,
      @Nonnull SpaceMemberModel spaceMemberModel,
      @Nonnull TimeRange timeRange) {
    final List<User> studentsList = students.stream().toList();
    final List<Instant> creationDates =
        TimeDistribution.ofUniform(timeRange.getDuration())
            .sampleInstants(timeRange.start(), students.size())
            .toList();
    final Set<SpaceMember> spaceMembers = new HashSet<>();
    for (int i = 0; i < studentsList.size(); i++) {
      spaceMembers.add(
          doGenerateSpaceMember(
              space, studentsList.get(i), spaceMemberModel, creationDates.get(i)));
    }
    return spaceMembers;
  }

  private @Nonnull SpaceMember doGenerateSpaceMember(
      @Nonnull Space space,
      @Nonnull User student,
      @Nonnull SpaceMemberModel spaceMemberModel,
      @Nonnull Instant createdAt) {
    final ModelGenerator<SpaceMemberModel> modelGenerator =
        ModelGenerator.fromModel(spaceMemberModel);
    final SpaceRole spaceRole = modelGenerator.generateField(SpaceMemberModel::role);
    final SpaceMember spaceMember =
        spaceMemberDomainService.joinSpace(
            space,
            student,
            spaceRole,
            modelGenerator.generateNullableField(m -> m.activeAdvisoriesLimit(spaceRole)),
            "anyPassword", // the Domain Service should be injected with a dummy password hasher
            createdAt);
    spaceMemberEventPublisher.publish(spaceMember.extractDomainEvents());
    return spaceMember;
  }
}
