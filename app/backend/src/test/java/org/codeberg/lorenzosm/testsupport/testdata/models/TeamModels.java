/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.models;

import static org.instancio.Select.field;

import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.TeamGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.team.TeamIdGenerator;
import org.instancio.Instancio;
import org.instancio.Model;

public final class TeamModels {

  /**
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see TeamGenerator
   */
  public static final Model<Team> TEAM_MODEL =
      Instancio.of(Team.class)
          .supply(field(Team::getTeamId), new TeamIdGenerator())
          .supply(field(Team::isVerified),
              random -> FakerFactory.fromInstancio(random).bool().bool())
          .supply(field(Team::isDiscoverable),
              random -> FakerFactory.fromInstancio(random).bool().bool())
          .toModel();

  private TeamModels() {}
}
