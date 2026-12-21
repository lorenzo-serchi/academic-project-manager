/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateIdExt;

public record InboxEntryEntityDto(
    // non-optional fields
    long id,
    @Nonnull UpdateIdExt updateId,
    @Nonnull UpdateType type,
    @Nonnull String payload,
    @Nonnull Instant createdAt,
    @Nonnull Boolean seen)
    implements EntityDto {}
