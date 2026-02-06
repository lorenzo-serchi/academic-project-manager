/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;

// FIXME: [Clean Architecture] put in SpaceMemberException. This exists solely to aid the Rest layer
// (maps to 404).
public class SpaceMemberNotFoundException extends EntityNotFoundException {

  @Serial
  private static final long serialVersionUID = -9145038642408311811L;

  private static final String MESSAGE_ID = "space_member.not_found";

  public SpaceMemberNotFoundException(@Nonnull SpaceMemberId spaceMemberId) {
    super(MESSAGE_ID, spaceMemberId.asString());
  }

  public SpaceMemberNotFoundException(@Nonnull String spaceMemberId) {
    super(MESSAGE_ID, spaceMemberId);
  }

  public SpaceMemberNotFoundException() {
    super(MESSAGE_ID);
  }
}
