/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;
import java.util.Map;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.SpaceMemberGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.SpaceMemberModel;

@ApplicationScoped
@Transactional(TxType.REQUIRES_NEW)
public class SpaceMemberSeeder {

  private final SpaceMemberGenerator spaceMemberGenerator;

  @Inject
  SpaceMemberSeeder(@Nonnull SpaceMemberGenerator spaceMemberGenerator) {
    this.spaceMemberGenerator = spaceMemberGenerator;
  }

  /** <strong>Usage note</strong>: {@code spaces} are expected to have already been persisted. */
  public @Nonnull Map<Space, Set<SpaceMember>> createSpaceMembers(
      @Nonnull Set<Space> spaces, @Nonnull Set<User> students) {
    return spaceMemberGenerator.generateSpaceMembers(
        spaces, students, SpaceMemberModel.ofDefault());
  }

  /** <strong>Usage note</strong>: {@code spaces} are expected to have already been persisted. */
  public @Nonnull Map<Space, Set<SpaceMember>> createSpaceMembers(
      @Nonnull Set<Space> spaces, @Nonnull User student) {
    return spaceMemberGenerator.generateSpaceMembers(
        spaces, Set.of(student), SpaceMemberModel.ofDefault());
  }
}
