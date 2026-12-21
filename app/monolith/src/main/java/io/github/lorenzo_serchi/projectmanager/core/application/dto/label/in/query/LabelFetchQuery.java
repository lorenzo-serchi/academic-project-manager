/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;

public record LabelFetchQuery(
    @Nonnull LabelIdExt labelId, @Nonnull LabelFetchOptions fetchOptions) {

  public LabelFetchQuery {
    Objects.requireNonNull(labelId);
    Objects.requireNonNull(fetchOptions);
  }
}
