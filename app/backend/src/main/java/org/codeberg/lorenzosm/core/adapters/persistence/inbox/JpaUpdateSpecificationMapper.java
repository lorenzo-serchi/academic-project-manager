/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.inbox;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSpecification;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSpecification.BySeen;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSpecification.ByUpdateType;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSpecification.ByUser;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update_;

@Dependent
public class JpaUpdateSpecificationMapper extends JpaBaseSpecificationMapper<Update> {

  @Override
  protected final @Nonnull JpaSpecification<Update> toJpaSpecification(
      @Nonnull LeafSpecification<Update> spec) {
    if (spec instanceof UpdateSpecification updateSpecification) {
      return switch (updateSpecification) {
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case BySeen bySeen -> toJpa(bySeen);
        case ByUpdateType byUpdateType -> toJpa(byUpdateType);
        case ByUser byUser -> toJpa(byUser);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Update> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (update, cq, cb) -> cb.greaterThanOrEqualTo(update.get(Update_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Update> toJpa(@Nonnull ByCreatedBefore s) {
    return (update, cq, cb) -> cb.lessThan(update.get(Update_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Update> toJpa(@Nonnull BySeen s) {
    return (update, cq, cb) ->
        s.value() ? update.get(Update_.seenAt).isNotNull() : update.get(Update_.seenAt).isNull();
  }

  private @Nonnull JpaSpecification<Update> toJpa(@Nonnull ByUpdateType s) {
    return (update, cq, cb) -> cb.equal(update.get(Update_.type), s.type());
  }

  private @Nonnull JpaSpecification<Update> toJpa(@Nonnull ByUser s) {
    return (update, cq, cb) -> cb.equal(update.get(Update_.userId), s.userId());
  }
}
