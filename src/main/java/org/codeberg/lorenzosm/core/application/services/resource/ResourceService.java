/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.resource;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.core.application.dto.resource.in.CreateResourceCommand;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourceDto;

public interface ResourceService {

  @Nonnull
  ResourceDto createResource(@Nonnull CreateResourceCommand createCommand);
}
