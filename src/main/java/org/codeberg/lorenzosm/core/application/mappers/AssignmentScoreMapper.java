/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentScoreDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;

@Dependent
public class AssignmentScoreMapper {

  public @Nonnull AssignmentScoreDto toDto(@Nonnull AssignmentScore score) {
    return AssignmentScoreDto.newBuilder()
        .value(score.getValue())
        .honors(score.getHonors())
        .build();
  }
}
