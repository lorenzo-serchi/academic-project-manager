/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.out.AssignmentScoreDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentScore;

@ApplicationScoped
public class AssignmentScoreMapper {

  public @Nonnull AssignmentScoreDto toAppDto(@Nonnull AssignmentScore score) {
    return AssignmentScoreDto.newBuilder()
        .value(score.getValue())
        .honors(score.getHonors())
        .build();
  }
}
