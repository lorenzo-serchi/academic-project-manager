/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.label.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;

// FIXME: [Clean Architecture] put in LabelException. This exists solely to aid the Rest layer
// (maps to 404).
public class LabelNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "label.not_found";

  public LabelNotFoundException(@Nonnull String labelId) {
    super(MESSAGE_ID, labelId);
  }

  public LabelNotFoundException(@Nonnull LabelId labelId) {
    super(MESSAGE_ID, labelId.asString());
  }
}
