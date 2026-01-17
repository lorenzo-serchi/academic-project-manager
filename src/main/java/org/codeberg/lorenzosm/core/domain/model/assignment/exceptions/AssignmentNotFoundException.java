/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;

// FIXME: [Clean Architecture] put in AssignmentException. This exists solely to aid the Rest layer
// (maps to 404).
public class AssignmentNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "assignment.not_found";

  public AssignmentNotFoundException(@Nonnull String assignmentId) {
    super(MESSAGE_ID, assignmentId);
  }

  public AssignmentNotFoundException(@Nonnull AssignmentId assignmentId) {
    super(MESSAGE_ID, assignmentId.asString());
  }
}
