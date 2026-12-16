/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.events.TeamMemberEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.TeamMemberDomainService;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TeamMemberModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.InstantUtils;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.ModelGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
public class TeamMemberGenerator {

  private final TeamMemberDomainService teamMemberDomainService;
  private final TeamMemberEventPublisher teamMemberEventPublisher;

  @Inject
  public TeamMemberGenerator(
      @Nonnull TeamMemberDomainService teamMemberDomainService,
      @Nonnull TeamMemberEventPublisher teamMemberEventPublisher) {
    this.teamMemberDomainService = teamMemberDomainService;
    this.teamMemberEventPublisher = teamMemberEventPublisher;
  }

  public @Nonnull TeamMember generateTeamMember(
      @Nonnull Team team,
      @Nonnull SpaceMember candidate,
      @Nonnull TeamMemberModel teamMemberModel) {
    final TeamMember teamMember = teamMemberDomainService.addCollaborator(
        team,
        candidate,
        ModelGenerator.fromModel(teamMemberModel)
            .generateField(TeamMemberModel::collaboratorPublishingConsent),
        InstantUtils.randomBetween(
            TimeRange.ofAfterOrAt(team.getCreatedAt(), candidate.getJoinedAt())));
    teamMemberEventPublisher.publish(teamMember.extractDomainEvents());
    return teamMember;
  }
}
