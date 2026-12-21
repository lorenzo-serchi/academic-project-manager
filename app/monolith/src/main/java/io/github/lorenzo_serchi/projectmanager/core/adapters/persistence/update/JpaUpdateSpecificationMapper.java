/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.update;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateSpecification.ByTypeIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update_;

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
