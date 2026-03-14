/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.resource.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;

public record GetResourceQuery(
    @Nonnull ResourceId resourceId,
    @Nonnull Query<Resource, ResourceCursor> childrenResourcesQuery) {

  public GetResourceQuery {
    Objects.requireNonNull(resourceId);
    Objects.requireNonNull(childrenResourcesQuery);
  }
}
