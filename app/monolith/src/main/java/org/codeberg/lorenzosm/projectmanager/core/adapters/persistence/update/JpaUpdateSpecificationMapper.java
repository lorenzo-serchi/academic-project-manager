/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.update;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.UpdateSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.UpdateSpecification.ByIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.UpdateSpecification.ByTypeIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Update_;

@ApplicationScoped
public class JpaUpdateSpecificationMapper extends JpaBaseSpecificationMapper<Update, Long> {

  @Override
  protected @Nonnull JpaSpecification<Update> toJpaSpecification(
      @Nonnull LeafSpecification<Update> spec) {
    if (spec instanceof UpdateSpecification updateSpecification) {
      return switch (updateSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByTypeIn byTypeIn -> toJpa(byTypeIn);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Update> toJpa(@Nonnull ByIdIn s) {
    return (update, cb, ctx) -> update.get(Update_.updateId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Update> toJpa(@Nonnull ByTypeIn s) {
    return (update, cb, ctx) -> update.get(Update_.type).in(s.types());
  }
}
