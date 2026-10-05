/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceIdExt;

public record ResourceFetchQuery(
    @Nonnull ResourceIdExt resourceId, @Nonnull ResourceFetchOptions fetchOptions) {

  public ResourceFetchQuery {
    Objects.requireNonNull(resourceId);
    Objects.requireNonNull(fetchOptions);
  }
}
