/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.Map;
import org.codeberg.lorenzosm.core.application.dto.inbox.out.InboxDto;
import org.codeberg.lorenzosm.core.application.dto.inbox.out.UpdatePreferencesDto;
import org.codeberg.lorenzosm.core.domain.model.inbox.Inbox;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;

@Dependent
public class InboxMapper {

  public @Nonnull InboxDto toDto(
      @Nonnull Inbox inbox, @Nonnull Map<UpdateType, Boolean> updatePreferences) {
    final UpdatePreferencesDto updatePreferencesDto =
        UpdatePreferencesDto.newBuilder()
            .studentJoinedSpace(updatePreferences.get(UpdateType.STUDENT_JOINED_SPACE))
            .milestoneCreated(updatePreferences.get(UpdateType.ASSIGNMENT_MILESTONE_CREATED))
            .topicCreated(updatePreferences.get(UpdateType.TOPIC_CREATED))
            .resourceCreated(updatePreferences.get(UpdateType.RESOURCE_CREATED))
            .build();

    return InboxDto.newBuilder()
        .id(inbox.getInboxId().asString())
        .updatePreferences(updatePreferencesDto)
        .unseenUpdatesCount(inbox.getUnseenUpdatesCount())
        .build();
  }
}
