/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.models;

import static org.instancio.Select.field;

import java.util.Map;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.SpaceGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.space.SpaceDescriptionGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.space.SpaceIdGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.space.SpaceNameGenerator;
import org.instancio.Instancio;
import org.instancio.Model;

public final class SpaceModels {

  /**
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see SpaceGenerator
   */
  public static final Model<Space> SPACE_MODEL =
      Instancio.of(Space.class)
          .supply(field(Space::getSpaceId), new SpaceIdGenerator())
          .supply(field(Space::getName), new SpaceNameGenerator())
          .supply(field(Space::getDescription), new SpaceDescriptionGenerator())
          .supply(field(Space::isLocked),
              random -> FakerFactory.fromInstancio(random).bool().bool())
          .supply(field(Space::isDiscoverable),
              random -> FakerFactory.fromInstancio(random).bool().bool())
          .supply(
              field(Space::getCandidatePasswordHash),
              random -> FakerFactory.fromInstancio(random).lorem().characters(50))
          .supply(
              field(Space::getAdvisorPasswordHash),
              random -> FakerFactory.fromInstancio(random).lorem().characters(50))
          .supply(field(Space::getCreatedAt),
              random -> FakerFactory.fromInstancio(random).timeAndDate().past())
          .set(field(Space::getOrganizer), null)
          .set(field(Space::getMembersCount), 0)
          .set(field(Space::getPreferences), Map.of())
          .toModel();

  /**
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see SpaceGenerator
   */
  public static final Model<Space> DISCOVERABLE_SPACE_MODEL =
      Instancio.of(SPACE_MODEL).set(field(Space::isDiscoverable), true)
          .toModel();

  /**
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see SpaceGenerator
   */
  public static final Model<Space> HIDDEN_SPACE_MODEL =
      Instancio.of(SPACE_MODEL).set(field(Space::isDiscoverable), false)
          .toModel();

  /**
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see SpaceGenerator
   */
  public static final Model<Space> UNLOCKED_SPACE_MODEL =
      Instancio.of(SPACE_MODEL).set(field(Space::isLocked), false)
          .toModel();

  private SpaceModels() {}
}
