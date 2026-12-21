/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics;

import jakarta.annotation.Nonnull;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.events.AnnouncementEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events.FaqEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events.LabelEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events.SpaceMemberEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic.SpaceStatisticId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic.SpaceStatisticLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamEvent;

public interface SpaceStatisticRepository
    extends Repository<SpaceStatistic, SpaceStatisticId, SpaceStatisticLoadableField> {

  void onAnnouncementEvents(
      @Nonnull Space space, @Nonnull Set<AnnouncementEvent> announcementEvents);

  // FIXME [clean-architecture] these belong in a 'statistics' Domain Service/Event Listener
  void onAssignmentEvents(@Nonnull Space space, @Nonnull Set<AssignmentEvent> assignmentEvents);

  void onFaqEvents(@Nonnull Space space, @Nonnull Set<FaqEvent> faqEvents);

  void onLabelEvents(@Nonnull Space space, @Nonnull Set<LabelEvent> labelEvents);

  void onRequestEvents(@Nonnull Space space, @Nonnull Set<RequestEvent> requestEvents);

  void onSpaceMemberEvents(@Nonnull Space space, @Nonnull Set<SpaceMemberEvent> spaceMemberEvents);

  void onTaskEvents(@Nonnull Space space, @Nonnull Set<TaskEvent> taskEvents);

  void onTeamEvents(@Nonnull Space space, @Nonnull Set<TeamEvent> teamEvents);
}
