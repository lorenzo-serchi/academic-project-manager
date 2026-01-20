/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;

public record GetRequestQuery(@Nonnull RequestId requestId) {

  public GetRequestQuery {
    Objects.requireNonNull(requestId);
  }
}
