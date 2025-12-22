/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.label.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;

public record GetLabelQuery(@Nonnull LabelId labelId) {

  public GetLabelQuery {
    Objects.requireNonNull(labelId);
  }
}
