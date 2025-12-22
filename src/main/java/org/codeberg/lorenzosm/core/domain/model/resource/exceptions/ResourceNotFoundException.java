/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;

public class ResourceNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "resource.not_found";

  public ResourceNotFoundException(@Nonnull String entityId) {
    super(MESSAGE_ID, entityId);
  }

  public ResourceNotFoundException(@Nonnull ResourceId resourceId) {
    super(MESSAGE_ID, resourceId.asString());
  }
}
