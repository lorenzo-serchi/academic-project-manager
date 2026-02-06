/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.services.TeamDomainService;
import org.codeberg.lorenzosm.testsupport.factories.DomainServiceFactory;
import org.codeberg.lorenzosm.testsupport.factories.RepositoryFactory;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.TeamGenerator;
import org.instancio.junit.InstancioExtension;

/**
 * Utility class to create teams. Requires a transaction to be active.
 *
 * <p><Strong>Warning:</Strong> The generation is based on the random seed set by Instancio. For
 * reproducibility during JUnit tests it is suggested to use this alongside Instancio's JUnit
 * extension: {@link InstancioExtension}.
 */
@Dependent
public class TeamSeeder {

  private static final int DEFAULT_TEAM_COUNT = 15;
  private static final int DEFAULT_TEAM_MEMBER_COUNT = 3;
  private final SpaceMemberSeeder spaceMemberSeeder;
  private final TeamRepository teamRepository;
  private final TeamDomainService teamDomainService;
  private int teamCount;
  private int teamMemberCount;

  @Inject
  TeamSeeder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    this(newBuilder(em, repositoryConfig));
  }

  private TeamSeeder(@Nonnull Builder builder) {
    spaceMemberSeeder = builder.spaceMemberSeeder;
    teamRepository = builder.teamRepository;
    teamDomainService = builder.teamDomainService;
    teamCount = builder.teamCount;
    teamMemberCount = builder.teamMemberCount;
  }

  public static Builder newBuilder(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new Builder(em, repositoryConfig);
  }

  /** Creates (and persists) a team in the given space. */
  public @Nonnull Team createTeam(@Nonnull Space space, boolean verified) {
    final SpaceMember teamLeader = spaceMemberSeeder.createSpaceMember(space, false);
    final Set<SpaceMember> collaborators =
        spaceMemberSeeder.createSpaceMembers(space, false, teamMemberCount - 1);
    final Team team =
        TeamGenerator.generateTeam(teamDomainService, space, teamLeader, collaborators);
    if (verified) {
      team.verify();
    }
    teamRepository.add(team);
    return team;
  }

  public @Nonnull Set<Team> createTeams(
      @Nonnull Set<Space> spaces, @Nonnull Set<SpaceMember> candidates) {
    final Faker faker = FakerFactory.fromInstancio();
    final Set<Team> teams = new HashSet<>();
    for (Space space : spaces) {
      // collect the candidates that are part of the space
      final List<SpaceMember> spaceCandidates = new ArrayList<>();
      for (SpaceMember candidate : candidates) {
        if (candidate.getSpace().equals(space)) {
          spaceCandidates.add(candidate);
        }
      }

      final int count = faker.number().numberBetween(teamCount / 2, teamCount);
      for (int i = 0; i < count; i++) {
        if (!spaceCandidates.isEmpty()) {
          // create a team
          final SpaceMember teamLeader = spaceCandidates.removeFirst();
          final boolean leaderPublishingConsent = faker.bool().bool();
          final boolean discoverable = faker.bool().bool();
          final Team team =
              teamDomainService.createTeam(
                  space, leaderPublishingConsent, discoverable, teamLeader);

          // add some collaborators
          final Set<SpaceMember> collaborators =
              spaceCandidates.stream().filter(c -> faker.bool().bool()).collect(Collectors.toSet());
          spaceCandidates.removeAll(collaborators);
          for (SpaceMember collaborator : collaborators) {
            boolean publishingConsent = faker.bool().bool();
            teamDomainService.addCollaborator(team, collaborator, publishingConsent);
          }

          // verify some teams
          if (faker.bool().bool()) {
            team.verify();
          }

          teams.add(team);
          teamRepository.add(team);
        }
      }
    }
    return teams;
  }

  public static final class Builder {

    private final SpaceMemberSeeder spaceMemberSeeder;
    private final TeamRepository teamRepository;
    private final TeamDomainService teamDomainService;
    private int teamCount = DEFAULT_TEAM_COUNT;
    private int teamMemberCount = DEFAULT_TEAM_MEMBER_COUNT;

    private Builder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
      spaceMemberSeeder = SpaceMemberSeeder.newBuilder(em, repositoryConfig).build();
      teamRepository = RepositoryFactory.teamRepository(em, repositoryConfig);
      teamDomainService = DomainServiceFactory.teamDomainService(em, repositoryConfig);
    }

    public Builder teamCount(int teamCount) {
      this.teamCount = teamCount;
      return this;
    }

    public Builder teamMemberCount(int teamMemberCount) {
      this.teamMemberCount = teamMemberCount;
      return this;
    }

    public TeamSeeder build() {
      return new TeamSeeder(this);
    }
  }
}
