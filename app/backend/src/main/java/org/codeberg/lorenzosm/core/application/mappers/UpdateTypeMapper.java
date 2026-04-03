/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.core.application.dto.update.out.UpdateTypeDto;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;

@Dependent
public class UpdateTypeMapper {

  public @Nonnull UpdateTypeDto toDto(@Nonnull UpdateType type) {
    return switch (type) {
      case TEAM_VERIFICATION_REQUESTED -> UpdateTypeDto.TEAM_VERIFICATION_REQUESTED;
      case TASK_ASSIGNMENT_REQUESTED -> UpdateTypeDto.TASK_ASSIGNMENT_REQUESTED;
      case ASSIGNMENT_PROGRESS_REVIEW_REQUESTED ->
          UpdateTypeDto.ASSIGNMENT_PROGRESS_REVIEW_REQUESTED;
      case TEAM_JOIN_REQUESTED -> UpdateTypeDto.TEAM_JOIN_REQUESTED;
      case REQUEST_DENIED -> UpdateTypeDto.REQUEST_DENIED;
      case REQUEST_ACCEPTED -> UpdateTypeDto.REQUEST_ACCEPTED;
      case REQUEST_CANCELLED -> UpdateTypeDto.REQUEST_CANCELLED;
      case TEAM_VERIFIED -> UpdateTypeDto.TEAM_VERIFIED;
      case ASSIGNMENT_CREATED -> UpdateTypeDto.ASSIGNMENT_CREATED;
      case ASSIGNMENT_PROGRESS_REVIEWED -> UpdateTypeDto.ASSIGNMENT_PROGRESS_REVIEWED;
      case STUDENT_JOINED_SPACE -> UpdateTypeDto.STUDENT_JOINED_SPACE;
      case ASSIGNMENT_MILESTONE_CREATED -> UpdateTypeDto.ASSIGNMENT_MILESTONE_CREATED;
      case TOPIC_CREATED -> UpdateTypeDto.TOPIC_CREATED;
      case RESOURCE_CREATED -> UpdateTypeDto.RESOURCE_CREATED;
    };
  }

  public @Nonnull UpdateType toDomain(@Nonnull UpdateTypeDto dto) {
    return switch (dto) {
      case TEAM_VERIFICATION_REQUESTED -> UpdateType.TEAM_VERIFICATION_REQUESTED;
      case TASK_ASSIGNMENT_REQUESTED -> UpdateType.TASK_ASSIGNMENT_REQUESTED;
      case ASSIGNMENT_PROGRESS_REVIEW_REQUESTED -> UpdateType.ASSIGNMENT_PROGRESS_REVIEW_REQUESTED;
      case TEAM_JOIN_REQUESTED -> UpdateType.TEAM_JOIN_REQUESTED;
      case REQUEST_DENIED -> UpdateType.REQUEST_DENIED;
      case REQUEST_ACCEPTED -> UpdateType.REQUEST_ACCEPTED;
      case REQUEST_CANCELLED -> UpdateType.REQUEST_CANCELLED;
      case TEAM_VERIFIED -> UpdateType.TEAM_VERIFIED;
      case ASSIGNMENT_CREATED -> UpdateType.ASSIGNMENT_CREATED;
      case ASSIGNMENT_PROGRESS_REVIEWED -> UpdateType.ASSIGNMENT_PROGRESS_REVIEWED;
      case STUDENT_JOINED_SPACE -> UpdateType.STUDENT_JOINED_SPACE;
      case ASSIGNMENT_MILESTONE_CREATED -> UpdateType.ASSIGNMENT_MILESTONE_CREATED;
      case TOPIC_CREATED -> UpdateType.TOPIC_CREATED;
      case RESOURCE_CREATED -> UpdateType.RESOURCE_CREATED;
    };
  }
}
