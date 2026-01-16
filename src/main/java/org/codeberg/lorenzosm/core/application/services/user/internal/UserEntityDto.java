/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.user.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.domain.model.user.Email;
import org.codeberg.lorenzosm.core.domain.model.user.Picture;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public record UserEntityDto(
    @Nullable Long id,
    @Nonnull UserId userId,
    @Nullable String firstName,
    @Nullable String lastName,
    @Nullable String username,
    @Nullable Picture profilePicture,
    @Nullable Email contactEmail)
    implements EntityDto {}
