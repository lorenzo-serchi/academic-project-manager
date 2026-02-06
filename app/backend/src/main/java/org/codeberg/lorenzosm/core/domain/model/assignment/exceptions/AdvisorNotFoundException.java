/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// FIXME: [Clean Architecture] put in RequestException. This exists solely to aid the Rest layer
// (maps to 404).
public class AdvisorNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "assignment.advisor.not_found";

  public AdvisorNotFoundException(@Nonnull UserId advisorUserId) {
    super(MESSAGE_ID, advisorUserId.asString());
  }
}
