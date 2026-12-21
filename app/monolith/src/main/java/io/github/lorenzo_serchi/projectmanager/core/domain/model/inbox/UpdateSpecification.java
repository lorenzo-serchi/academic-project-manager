/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;

public sealed interface UpdateSpecification extends LeafSpecification<Update> {

  static @Nonnull ByIdIn updateIdIs(@Nonnull UpdateIdExt id) {
    return new ByIdIn(Set.of(id));
  }

  static @Nonnull ByIdIn updateIdIsIn(@Nonnull Set<UpdateIdExt> ids) {
    return new ByIdIn(Set.copyOf(ids));
  }

  static @Nonnull ByTypeIn updateTypeIsIn(@Nonnull Set<UpdateType> types) {
    return new ByTypeIn(Set.copyOf(types));
  }

  record ByIdIn(@Nonnull Set<UpdateIdExt> ids) implements UpdateSpecification {}

  record ByTypeIn(@Nonnull Set<UpdateType> types) implements UpdateSpecification {}
}
