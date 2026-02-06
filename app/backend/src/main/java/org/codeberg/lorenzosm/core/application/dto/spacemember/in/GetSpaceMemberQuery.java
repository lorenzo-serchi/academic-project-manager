/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.spacemember.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;

public record GetSpaceMemberQuery(@Nonnull SpaceMemberId spaceMemberId) {

  public GetSpaceMemberQuery(@Nonnull SpaceMemberId spaceMemberId) {
    this.spaceMemberId = Objects.requireNonNull(spaceMemberId);
  }
}
