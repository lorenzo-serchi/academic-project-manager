/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.inbox.internal;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.inbox.UpdateId;

public record UpdateEntityDto(
   @Nonnull Long id,
   @Nonnull UpdateId updateId,
   @Nonnull UpdateType type,
   @Nonnull String payload,
   @Nonnull Boolean seen,
   @Nonnull Instant createdAt
) implements EntityDto {}