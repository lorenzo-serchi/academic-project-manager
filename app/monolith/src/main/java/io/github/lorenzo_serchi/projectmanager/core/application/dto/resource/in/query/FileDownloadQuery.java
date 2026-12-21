/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;

public record FileDownloadQuery(@Nonnull ResourceIdExt resourceId) {

  public FileDownloadQuery {
    Objects.requireNonNull(resourceId);
  }
}
