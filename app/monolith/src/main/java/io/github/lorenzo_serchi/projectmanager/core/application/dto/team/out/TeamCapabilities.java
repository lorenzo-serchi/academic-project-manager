/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

public record TeamCapabilities<C extends Capability<?>>(
    @Nonnull C canJoin,
    @Nonnull C canLeave,
    @Nonnull C canShow,
    @Nonnull C canHide,
    @Nonnull C canVerify,
    @Nonnull C canRequestVerification,
    @Nonnull C canAssign,
    @Nonnull C canRemoveAssignment,
    @Nonnull C canTombstone) {

  public TeamCapabilities {
    Objects.requireNonNull(canJoin);
    Objects.requireNonNull(canLeave);
    Objects.requireNonNull(canShow);
    Objects.requireNonNull(canHide);
    Objects.requireNonNull(canVerify);
    Objects.requireNonNull(canRequestVerification);
    Objects.requireNonNull(canAssign);
    Objects.requireNonNull(canRemoveAssignment);
    Objects.requireNonNull(canTombstone);
  }
}
