/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.models;

import static org.instancio.Select.field;

import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.SpaceMemberGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.spacemember.SpaceMemberAboutGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.spacemember.SpaceMemberIdGenerator;
import org.instancio.Instancio;
import org.instancio.Model;

public final class SpaceMemberModels {

  private static final Model<SpaceMember> SPACE_MEMBER =
      Instancio.of(SpaceMember.class)
          .supply(field(SpaceMember::getSpaceMemberId), new SpaceMemberIdGenerator())
          .supply(
              field(SpaceMember::getMaxAdvisableTasks),
              random -> FakerFactory.fromInstancio(random).number().numberBetween(5, 10))
          .supply(
              field(SpaceMember::getActivelyAdvisedTasksCount),
              random -> FakerFactory.fromInstancio(random).number().numberBetween(0, 5))
          .supply(field(SpaceMember::getAbout), new SpaceMemberAboutGenerator())
          .toModel();

  /**
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see SpaceMemberGenerator
   */
  public static final Model<SpaceMember> CANDIDATE_MODEL =
      Instancio.of(SPACE_MEMBER)
          .set(field(SpaceMember::getRole), SpaceRole.CANDIDATE)
          .toModel();

  /**
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see SpaceMemberGenerator
   */
  public static final Model<SpaceMember> ORGANIZER_MODEL =
      Instancio.of(SPACE_MEMBER)
          .set(field(SpaceMember::getActivelyAdvisedTasksCount), null)
          .set(field(SpaceMember::getMaxAdvisableTasks), null)
          .set(field(SpaceMember::getRole), SpaceRole.ORGANIZER)
          .toModel();

  /**
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see SpaceMemberGenerator
   */
  public static final Model<SpaceMember> ADVISOR_MODEL =
      Instancio.of(SPACE_MEMBER)
          .set(field(SpaceMember::getActivelyAdvisedTasksCount), 0)
          .supply(field(SpaceMember::getMaxAdvisableTasks),
              random -> FakerFactory.fromInstancio(random).number().numberBetween(1, 5))
          .set(field(SpaceMember::getRole), SpaceRole.ADVISOR)
          .toModel();

  private SpaceMemberModels() {}
}
