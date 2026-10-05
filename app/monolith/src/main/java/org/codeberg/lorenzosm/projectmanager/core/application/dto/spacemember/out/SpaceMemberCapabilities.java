/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.Capability;

public record SpaceMemberCapabilities<C extends Capability<?>>(
    @Nonnull C canChangeAbout, @Nonnull C canChangeActiveAdvisoriesLimit, @Nonnull C canAdvise) {

  public SpaceMemberCapabilities {
    Objects.requireNonNull(canChangeAbout);
    Objects.requireNonNull(canChangeActiveAdvisoriesLimit);
    Objects.requireNonNull(canAdvise);
  }
}
