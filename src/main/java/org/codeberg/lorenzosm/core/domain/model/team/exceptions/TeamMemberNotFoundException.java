/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.exceptions;

import java.io.Serial;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;

public class TeamMemberNotFoundException extends EntityNotFoundException {

  @Serial
  private static final long serialVersionUID = -8529305249988614307L;

  private static final String MESSAGE_ID = "team_member.not_found";

  public TeamMemberNotFoundException() {
    super(MESSAGE_ID);
  }
}
