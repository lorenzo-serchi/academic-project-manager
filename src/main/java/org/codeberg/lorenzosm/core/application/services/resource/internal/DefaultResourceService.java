/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.resource.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.transaction.Transactional;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.core.application.dto.resource.in.CreateResourceCommand;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourceDto;
import org.codeberg.lorenzosm.core.application.services.resource.ResourceService;

@Dependent
public class DefaultResourceService implements ResourceService {

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull ResourceDto createResource(@Nonnull CreateResourceCommand createCommand) {
    // TODO: implement
    throw new UnsupportedOperationException();
  }
}
