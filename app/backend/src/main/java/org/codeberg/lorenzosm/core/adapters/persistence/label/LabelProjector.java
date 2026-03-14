/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.label;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Selection;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelColor;
import org.codeberg.lorenzosm.core.domain.model.label.LabelDescription;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;
import org.codeberg.lorenzosm.core.domain.model.label.Label_;

@Dependent
public class LabelProjector {

  private static final String LABEL_DB_ID_ALIAS = "label-id";
  private static final String LABEL_ID_ALIAS = "label-label_id";
  private static final String LABEL_NAME_ALIAS = "label-name";
  private static final String LABEL_DESCRIPTION_ALIAS = "label-description";
  private static final String LABEL_COLOR_ALIAS = "label-color";
  private static final String LABEL_PARENT_LABEL_ID_ALIAS = "label-parent_label_id";
  private static final String LABEL_CHILDREN_COUNT_ALIAS = "label-children_count";
  private static final String LABEL_CREATED_AT = "label-created_at";

  /** Selects basic fields of a label. */
  public @Nonnull Selection<LabelEntityDtoPartial> project(
      @Nonnull From<?, Label> label, @Nonnull CriteriaBuilder cb) {
    return cb.construct(
        LabelEntityDtoPartial.class,
        label.get(AbstractBaseEntity_.id).alias(LABEL_DB_ID_ALIAS),
        label.get(Label_.labelId).alias(LABEL_ID_ALIAS),
        label.get(Label_.name).alias(LABEL_NAME_ALIAS),
        label.get(Label_.description).alias(LABEL_DESCRIPTION_ALIAS),
        label.get(Label_.color).alias(LABEL_COLOR_ALIAS),
        label
            .join(Label_.parentLabel, JoinType.LEFT)
            .get(Label_.labelId)
            .alias(LABEL_PARENT_LABEL_ID_ALIAS),
        label.get(Label_.childrenCount).alias(LABEL_CHILDREN_COUNT_ALIAS),
        label.get(Label_.createdAt).alias(LABEL_CREATED_AT));
  }

  @Nonnull
  public LabelEntityDtoPartial fromTuple(@Nonnull Tuple tuple) {
    return new LabelEntityDtoPartial(
        tuple.get(LABEL_DB_ID_ALIAS, Long.class),
        tuple.get(LABEL_ID_ALIAS, LabelId.class),
        tuple.get(LABEL_NAME_ALIAS, LabelName.class),
        tuple.get(LABEL_DESCRIPTION_ALIAS, LabelDescription.class),
        tuple.get(LABEL_COLOR_ALIAS, LabelColor.class),
        tuple.get(LABEL_PARENT_LABEL_ID_ALIAS, LabelId.class),
        tuple.get(LABEL_CHILDREN_COUNT_ALIAS, Integer.class),
        tuple.get(LABEL_CREATED_AT, Instant.class));
  }
}
