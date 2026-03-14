/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class RequestDenied extends RequestEvent {

  private final RequestMessage reasonOfDenial;

  RequestDenied(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestId aggregateId,
      @Nonnull UserId requesterUserId,
      @Nonnull RequestMessage reasonOfDenial) {
    super(id, timestamp, aggregateId, requesterUserId);
    this.reasonOfDenial = reasonOfDenial;
  }

  public @Nonnull RequestMessage reasonOfDenial() {
    return reasonOfDenial;
  }
}
