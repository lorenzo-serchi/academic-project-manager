/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.resource.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;

public record DownloadFileQuery(@Nonnull ResourceId resourceId) {

  public DownloadFileQuery {
    Objects.requireNonNull(resourceId);
  }
}
