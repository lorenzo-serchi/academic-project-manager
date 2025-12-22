/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.user.internal;

import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.domain.model.user.Email;
import org.codeberg.lorenzosm.core.domain.model.user.Picture;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public record UserEntityDto(
    Long id,
    UserId userId,
    String firstName,
    String lastName,
    String username,
    Picture profilePicture,
    Email contactEmail)
    implements EntityDto {}
