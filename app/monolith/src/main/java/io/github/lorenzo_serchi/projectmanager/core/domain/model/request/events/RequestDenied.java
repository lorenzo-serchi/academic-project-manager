/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class RequestDenied extends RequestReviewed {

  private final RequestMessage reasonOfDenial;

  RequestDenied(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestIdExt aggregateId,
      @Nonnull UserIdExt requesterUserId,
      @Nonnull RequestType requestType,
      @Nullable RequestMessage reasonOfDenial) {
    super(id, timestamp, aggregateId, requesterUserId, requestType);
    this.reasonOfDenial = reasonOfDenial;
  }

  public @Nullable RequestMessage reasonOfDenial() {
    return reasonOfDenial;
  }
}
