/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

public final class ResourceFactory extends DomainModelFactory {

  private ResourceFactory(){}

  public static @Nonnull Resource.Builder initializeResource(
      @Nonnull Assignment assignment,
      @Nonnull ResourceName name,
      @Nonnull SpaceMember creator){
    return Resource.newBuilder(ResourceId.of(randomId()), assignment, name, creator);
  }
}
