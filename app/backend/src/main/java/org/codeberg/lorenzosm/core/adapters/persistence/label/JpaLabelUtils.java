/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.label;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toSet;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.Map;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.Label_;

@Dependent
public class JpaLabelUtils {

  private static final String CHILD_LABEL_ALIAS = "label";
  private static final String PARENT_LABEL_DB_ID_ALIAS = "parent_label-db_id";
  private final LabelProjector labelProjector;

  @Inject
  public JpaLabelUtils(@Nonnull LabelProjector labelProjector) {
    this.labelProjector = labelProjector;
  }

  public @Nonnull Map<Long, Set<LabelEntityDtoPartial>> getChildrenLabels(
      @Nonnull Set<Long> parentLabelIds, @Nonnull EntityManager em) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Tuple> cq = cb.createTupleQuery();
    final Root<Label> label = cq.from(Label.class);
    return em.createQuery(
            cq.select(
                    cb.tuple(
                        label.get(AbstractBaseEntity_.id).alias(PARENT_LABEL_DB_ID_ALIAS),
                        labelProjector
                            .project(label.join(Label_.childrenLabels), cb)
                            .alias(CHILD_LABEL_ALIAS)))
                .where(label.get(AbstractBaseEntity_.id).in(parentLabelIds)))
        .getResultStream()
        .collect(
            groupingBy(
                tuple -> tuple.get(PARENT_LABEL_DB_ID_ALIAS, Long.class),
                mapping(t -> t.get(CHILD_LABEL_ALIAS, LabelEntityDtoPartial.class), toSet())));
  }
}
