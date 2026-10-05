/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;

public record LabelFetchQuery(
    @Nonnull LabelIdExt labelId, @Nonnull LabelFetchOptions fetchOptions) {

  public LabelFetchQuery {
    Objects.requireNonNull(labelId);
    Objects.requireNonNull(fetchOptions);
  }
}
