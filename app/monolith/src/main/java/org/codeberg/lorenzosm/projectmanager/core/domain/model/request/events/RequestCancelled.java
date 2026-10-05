/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public final class RequestCancelled extends RequestReviewed {

  RequestCancelled(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestIdExt aggregateId,
      @Nonnull UserIdExt requesterUserId,
      @Nonnull RequestType requestType) {
    super(id, timestamp, aggregateId, requesterUserId, requestType);
  }
}
