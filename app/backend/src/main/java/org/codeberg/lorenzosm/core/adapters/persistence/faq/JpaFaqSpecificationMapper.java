/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.faq;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceUtils;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.ByDrafted;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.ByFaqIdIn;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.BySpaceIdIs;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.BySpaceWhereUserIsMember;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSpecification.BySpaceWhereUserIsOrganizer;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq_;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;

@Dependent
public class JpaFaqSpecificationMapper extends JpaBaseSpecificationMapper<Faq> {

  private final JpaSpaceUtils spaceUtils;

  public JpaFaqSpecificationMapper(@Nonnull JpaSpaceUtils spaceUtils) {this.spaceUtils = spaceUtils;}

  @Override
  protected @Nonnull JpaSpecification<Faq> toJpaSpecification(@Nonnull LeafSpecification<Faq> spec) {
    if (spec instanceof FaqSpecification faqSpecification) {
      return switch (faqSpecification) {
        case ByFaqIdIn byFaqIdIn -> toJpa(byFaqIdIn);
        case BySpaceIdIs bySpaceIdIs -> toJpa(bySpaceIdIs);
        case ByDrafted byDrafted -> toJpa(byDrafted);
        case BySpaceWhereUserIsOrganizer bySpaceWhereUserIsOrganizer ->
            toJpa(bySpaceWhereUserIsOrganizer);
        case BySpaceWhereUserIsMember bySpaceWhereUserIsMember -> toJpa(bySpaceWhereUserIsMember);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull ByFaqIdIn s) {
    return (faq, cq, cb) -> faq.get(Faq_.faqId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull BySpaceIdIs s) {
    return (faq, cq, cb) -> cb.equal(faq.join(Faq_.space).get(Space_.spaceId), s.spaceId());
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull ByDrafted s) {
    return (faq, cq, cb) -> cb.equal(faq.get(Faq_.drafted), s.value());
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull BySpaceWhereUserIsOrganizer s) {
    return (faq, cq, cb) ->
        faq.get(Faq_.space)
            .in(spaceUtils.getSpacesWhereUserIsOrganizer(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Faq> toJpa(@Nonnull BySpaceWhereUserIsMember s) {
    return (faq, cq, cb) ->
        faq.get(Faq_.space)
            .in(spaceUtils.getSpacesWhereUserIsMember(s.userId(), cq, cb));
  }
}
