/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;

// FIXME: [Clean Architecture] put in ResourceException. This exists solely to aid the Rest layer
// (maps to 404).
public class ResourceNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "resource.not_found";

  public ResourceNotFoundException(@Nonnull String resourceId) {
    super(MESSAGE_ID, resourceId);
  }

  public ResourceNotFoundException(@Nonnull ResourceId resourceId) {
    super(MESSAGE_ID, resourceId.asString());
  }
}
