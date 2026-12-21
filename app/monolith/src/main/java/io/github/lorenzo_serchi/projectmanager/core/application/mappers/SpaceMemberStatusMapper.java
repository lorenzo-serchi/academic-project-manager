/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberStatusDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberStatus;

@ApplicationScoped
public class SpaceMemberStatusMapper {

  public @Nonnull SpaceMemberStatusDto toAppDto(@Nonnull SpaceMemberStatus status) {
    return switch (status) {
      case ACTIVE -> SpaceMemberStatusDto.ACTIVE;
      case INACTIVE -> SpaceMemberStatusDto.INACTIVE;
      case LEFT -> SpaceMemberStatusDto.LEFT;
    };
  }
}
