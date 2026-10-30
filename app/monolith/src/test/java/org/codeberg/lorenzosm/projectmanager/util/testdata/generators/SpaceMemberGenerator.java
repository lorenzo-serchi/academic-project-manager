/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.generators;

import static java.util.stream.Collectors.toMap;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.events.SpaceMemberEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.SpaceMemberDomainService;
import org.codeberg.lorenzosm.projectmanager.util.testdata.AppModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.SpaceMemberModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.GenerationContext;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.InstantUtils;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.ModelGenerator;

@ApplicationScoped
public class SpaceMemberGenerator {

  // parameters
  // FIXME [maintainability] [unused]
  private static final Integer SPACES_PER_STUDENT_AVG = 4;

  // distributions
  private final SpaceMemberDomainService spaceMemberDomainService;
  private final SpaceMemberEventPublisher spaceMemberEventPublisher;

  @Inject
  SpaceMemberGenerator(
      @Nonnull SpaceMemberDomainService spaceMemberDomainService,
      @Nonnull SpaceMemberEventPublisher spaceMemberEventPublisher) {
    this.spaceMemberDomainService = spaceMemberDomainService;
    this.spaceMemberEventPublisher = spaceMemberEventPublisher;
  }

  /** <strong>Usage note</strong>: {@code spaces} are expected to already have been persisted. */
  public @Nonnull Map<Space, Set<SpaceMember>> generateSpaceMembers(
      @Nonnull Set<Space> spaces,
      @Nonnull Set<User> students,
      @Nonnull SpaceMemberModel spaceMemberModel) {
    final Map<Space, Set<SpaceMember>> membersBySpace =
        spaces.stream().collect(toMap(space -> space, space -> new HashSet<>()));
    for (User student : students) {
      spaces.stream()
          .filter(
              space ->
                  spaceMemberDomainService.canUserJoinSpace(space, student).isGranted()
                      && (membersBySpace.get(space).isEmpty()
                          // to reduce clustering
                          || GenerationContext.sampleDefaultBernoulli(
                              (double) 1 / membersBySpace.get(space).size())))
          .forEach(
              spaceToJoin ->
                  membersBySpace
                      .get(spaceToJoin)
                      .add(
                          generateSpaceMember(
                              spaceToJoin,
                              student,
                              spaceMemberModel,
                              InstantUtils.randomBetween(
                                  AppModel.getDefaultAssignmentCreationRange()))));
    }
    return membersBySpace;
  }

  private @Nonnull SpaceMember generateSpaceMember(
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
