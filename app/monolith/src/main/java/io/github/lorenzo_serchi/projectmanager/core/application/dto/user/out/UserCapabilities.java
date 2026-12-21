/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

public record UserCapabilities<C extends Capability<?>>(
    @Nonnull C canChangeSummary,
    @Nonnull C canChangeAbout,
    @Nonnull C canChangeProfilePicture,
    @Nonnull C canChangeContactEmail,
    @Nonnull C canChangeContactPhoneNumber) {

  public UserCapabilities {
    Objects.requireNonNull(canChangeSummary);
    Objects.requireNonNull(canChangeAbout);
    Objects.requireNonNull(canChangeProfilePicture);
    Objects.requireNonNull(canChangeContactEmail);
    Objects.requireNonNull(canChangeContactPhoneNumber);
  }
}
