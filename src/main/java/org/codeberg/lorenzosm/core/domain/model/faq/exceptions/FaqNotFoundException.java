/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.faq.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqId;

// FIXME: [Clean Architecture] put in FaqException. This exists solely to aid the Rest layer
// (maps to 404).
public class FaqNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "task.not_found";

  public FaqNotFoundException(@Nonnull FaqId faqId) {
    super(MESSAGE_ID, faqId.asString());
  }

  public FaqNotFoundException(@Nonnull String faqId) {
    super(MESSAGE_ID, faqId);
  }
}
