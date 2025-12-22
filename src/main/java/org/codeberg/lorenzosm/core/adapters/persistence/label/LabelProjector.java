/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.label;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Selection;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;
import org.codeberg.lorenzosm.core.domain.model.label.Label_;

@Dependent
public class LabelProjector {

  private static final String LABEL_DB_ID_ALIAS = "label-db-id";
  private static final String LABEL_ID_ALIAS = "label-id";
  private static final String LABEL_NAME_ALIAS = "label_name";

  /** Selects basic fields of a label. */
  @Nonnull
  public Selection<LabelEntityDto> project(
      @Nonnull From<?, Label> label, @Nonnull CriteriaBuilder cb) {
    return cb.construct(
        LabelEntityDto.class,
        label.get(AbstractBaseEntity_.id).alias(LABEL_DB_ID_ALIAS),
        label.get(Label_.labelId).alias(LABEL_ID_ALIAS),
        label.get(Label_.name).alias(LABEL_NAME_ALIAS));
  }

  // FIXME: this is not type-safe
  @Nonnull
  public LabelEntityDto fromTuple(@Nonnull Tuple tuple) {
    return new LabelEntityDto(
        tuple.get(LABEL_DB_ID_ALIAS, Long.class),
        tuple.get(LABEL_ID_ALIAS, LabelId.class),
        tuple.get(LABEL_NAME_ALIAS, LabelName.class));
  }
}
