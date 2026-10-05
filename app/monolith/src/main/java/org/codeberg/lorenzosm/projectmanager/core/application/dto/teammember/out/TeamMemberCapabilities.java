/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.Capability;

public record TeamMemberCapabilities<C extends Capability<?>>(
    @Nonnull C canGivePublishingConsent, @Nonnull C canWithholdPublishingConsent) {

  public TeamMemberCapabilities {
    Objects.requireNonNull(canGivePublishingConsent);
    Objects.requireNonNull(canWithholdPublishingConsent);
  }
}
