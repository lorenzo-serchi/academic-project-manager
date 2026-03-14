/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class RequestCancelled extends RequestEvent {

  RequestCancelled(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestId aggregateId,
      @Nonnull UserId requesterUserId) {
    super(id, timestamp, aggregateId, requesterUserId);
  }
}
