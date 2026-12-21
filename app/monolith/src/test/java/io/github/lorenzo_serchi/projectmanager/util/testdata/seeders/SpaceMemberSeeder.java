/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.testdata.AppModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.SpaceMemberGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
@Transactional
public class SpaceMemberSeeder {

  private static final int DEFAULT_SPACE_MEMBERS_COUNT = 5;

  private final SpaceSeeder spaceSeeder;
  private final UserSeeder userSeeder;
  private final SpaceMemberGenerator spaceMemberGenerator;

  @Inject
  SpaceMemberSeeder(
      @Nonnull SpaceSeeder spaceSeeder,
      @Nonnull UserSeeder userSeeder,
      @Nonnull SpaceMemberGenerator spaceMemberGenerator) {
    this.spaceSeeder = spaceSeeder;
    this.userSeeder = userSeeder;
    this.spaceMemberGenerator = spaceMemberGenerator;
  }

  public @Nonnull SpaceMember createSpaceMember(
      @Nonnull Space space, @Nonnull User student, @Nonnull SpaceMemberModel spaceMemberModel) {
    return spaceMemberGenerator.generateSpaceMember(space, student, spaceMemberModel);
  }

  public @Nonnull SpaceMember createSpaceMember(@Nonnull Space space, @Nonnull User student) {
    return spaceMemberGenerator.generateSpaceMember(space, student, SpaceMemberModel.ofDefault());
  }

  public @Nonnull SpaceMember createSpaceMember(
      @Nonnull Space space, @Nonnull SpaceMemberModel spaceMemberModel) {
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());
    return spaceMemberGenerator.generateSpaceMember(space, student, spaceMemberModel);
  }

  public @Nonnull SpaceMember createSpaceMember(@Nonnull SpaceMemberModel spaceMemberModel) {
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());
    return spaceMemberGenerator.generateSpaceMember(space, student, spaceMemberModel);
  }

  public @Nonnull Set<SpaceMember> createSpaceMembers(@Nonnull SpaceMemberModel spaceMemberModel) {
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());
    return doCreateSpaceMembers(space, spaceMemberModel, DEFAULT_SPACE_MEMBERS_COUNT);
  }

  public @Nonnull Set<SpaceMember> createSpaceMembers(
      @Nonnull User student, @Nonnull SpaceMemberModel spaceMemberModel) {
    return spaceSeeder.createSpaces(SpaceModel.ofJoinable()).stream()
        .map(space -> spaceMemberGenerator.generateSpaceMember(space, student, spaceMemberModel))
        .collect(Collectors.toSet());
  }

  public @Nonnull Set<SpaceMember> createSpaceMembers(@Nonnull User student) {
    return spaceSeeder.createSpaces(SpaceModel.ofJoinable()).stream()
        .map(space ->
            spaceMemberGenerator.generateSpaceMember(space, student, SpaceMemberModel.ofDefault()))
        .collect(Collectors.toSet());
  }

  public @Nonnull Set<SpaceMember> createSpaceMembers(
      @Nonnull Space space, @Nonnull SpaceMemberModel spaceMemberModel, int count) {
    return doCreateSpaceMembers(space, spaceMemberModel, count);
  }

  private @Nonnull Set<SpaceMember> doCreateSpaceMembers(
      @Nonnull Space space, @Nonnull SpaceMemberModel spaceMemberModel, int count) {
    final Set<User> students = userSeeder.createUsers(UserModel.ofVerifiedStudent(), count);
    return spaceMemberGenerator.generateSpaceMembers(
        space, students, spaceMemberModel, AppModel.getDefaultSpaceMemberCreationRange());
  }

  public @Nonnull Set<SpaceMember> createSpaceMembers(
      @Nonnull Space space,
      @Nonnull SpaceMemberModel spaceMemberModel,
      @Nonnull TimeRange timeRange,
      int count) {
    final List<TimeRange> timeRanges = TimeRange.splitInto(timeRange, 2);
    final Set<User> students =
        userSeeder.createUsers(UserModel.ofVerifiedStudent(), timeRanges.getFirst(), count);
    return spaceMemberGenerator.generateSpaceMembers(
        space, students, spaceMemberModel, timeRanges.getLast());
  }

  public @Nonnull Set<SpaceMember> createSpaceMembers(@Nonnull Space space, int count) {
    final Set<User> students = userSeeder.createUsers(UserModel.ofVerifiedStudent(), count);
    return spaceMemberGenerator.generateSpaceMembers(
        space,
        students,
        SpaceMemberModel.ofDefault(),
        AppModel.getDefaultSpaceMemberCreationRange());
  }

  public @Nonnull Map<Space, Set<SpaceMember>> createSpaceMembers(
      @Nonnull Set<Space> spaces, @Nonnull Set<User> students) {
    return spaceMemberGenerator.generateSpaceMembers(
        spaces, students, SpaceMemberModel.ofDefault());
  }

  public @Nonnull Map<Space, Set<SpaceMember>> createSpaceMembers(
      @Nonnull Set<Space> spaces, @Nonnull User student) {
    return spaceMemberGenerator.generateSpaceMembers(
        spaces, Set.of(student), SpaceMemberModel.ofDefault());
  }
}
