/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.faq;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.adapters.persistence.label.LabelEntityDtoPartial;
import org.codeberg.lorenzosm.core.adapters.persistence.label.LabelProjector;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq_;

@Dependent
public class JpaFaqUtils {

  private static final String LABEL_ALIAS = "label";
  private static final String FAQ_DB_ID_ALIAS = "faq-id";
  private final LabelProjector labelProjector;

  @Inject
  public JpaFaqUtils(@Nonnull LabelProjector labelProjector) {
    this.labelProjector = labelProjector;
  }

  public @Nonnull Map<Long, Set<LabelEntityDto>> getFaqLabels(
      @Nonnull Set<Long> faqIds, @Nonnull EntityManager em) {
    // fetch the (label, faq-db-id) tuples
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Tuple> cq = cb.createTupleQuery();
    final Root<Faq> faq = cq.from(Faq.class);
    faq.join(Faq_.labels);
    final List<Tuple> rows =
        em.createQuery(
                cq.select(
                        cb.tuple(
                            labelProjector.project(faq.join(Faq_.labels), cb).alias(LABEL_ALIAS),
                            faq.get(AbstractBaseEntity_.id).alias(FAQ_DB_ID_ALIAS)))
                    .distinct(true)
                    .where(faq.get(AbstractBaseEntity_.id).in(faqIds)))
            .getResultList();

    // collect the labels in a map keyed by the faq DB id
    final Map<Long, Set<LabelEntityDto>> labels = new HashMap<>();
    for (Tuple tuple : rows) {
      final Long faqId = tuple.get(FAQ_DB_ID_ALIAS, Long.class);
      final LabelEntityDtoPartial labelPartial =
          tuple.get(LABEL_ALIAS, LabelEntityDtoPartial.class);
      final LabelEntityDto label =
          new LabelEntityDto(
              labelPartial.id(),
              labelPartial.labelId(),
              labelPartial.name(),
              labelPartial.description(),
              labelPartial.color(),
              labelPartial.childrenCount(),
              labelPartial.parentLabelId(),
              null);
      labels.compute(
          faqId,
          (ignored, labelSet) -> {
            if (labelSet == null) {
              return new HashSet<>(Set.of(label));
            } else {
              labelSet.add(label);
              return labelSet;
            }
          });
    }
    return labels;
  }
}
