/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.label;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Expression;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceUtils;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.ByHasParent;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.ByLabelIdIn;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.ByName;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.ByNameContains;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.BySpaceIdIs;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.BySpaceWhereUserIsMember;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName_;
import org.codeberg.lorenzosm.core.domain.model.label.Label_;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;

@Dependent
public class JpaLabelSpecificationMapper extends JpaBaseSpecificationMapper<Label> {

  private final JpaSpaceUtils spaceUtils;
  private final JpaUtils jpaUtils;

  @Inject
  public JpaLabelSpecificationMapper(
      @Nonnull JpaSpaceUtils spaceUtils, @Nonnull JpaUtils jpaUtils) {
    this.spaceUtils = spaceUtils;
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected @Nonnull JpaSpecification<Label> toJpaSpecification(
      @Nonnull LeafSpecification<Label> spec) {
    if (spec instanceof LabelSpecification labelSpecification) {
      return switch (labelSpecification) {
        case BySpaceIdIs bySpaceIdIs -> toJpa(bySpaceIdIs);
        case ByNameContains byNameContains -> toJpa(byNameContains);
        case ByName byName -> toJpa(byName);
        case BySpaceWhereUserIsMember bySpaceWhereUserIsMember -> toJpa(bySpaceWhereUserIsMember);
        case ByLabelIdIn byLabelIdIn -> toJpa(byLabelIdIn);
        case ByHasParent byHasParent -> toJpa(byHasParent);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull BySpaceIdIs s) {
    return (label, cq, cb) -> cb.equal(label.join(Label_.space).get(Space_.spaceId), s.spaceId());
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByLabelIdIn s) {
    return (label, cq, cb) -> label.get(Label_.labelId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByName s) {
    return (label, cq, cb) -> cb.equal(label.get(Label_.name), s.value());
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByNameContains s) {
    return (label, cq, cb) -> {
      final Expression<String> labelName =
          cb.lower(label.get(Label_.name).get(LabelName_.nameText));

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(labelName, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull BySpaceWhereUserIsMember s) {
    return (label, cq, cb) ->
        label.get(Label_.space).in(spaceUtils.getSpacesWhereUserIsMember(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Label> toJpa(@Nonnull ByHasParent s) {
    return (label, cq, cb) ->
        s.value()
            ? label.get(Label_.parentLabel).isNotNull()
            : label.get(Label_.parentLabel).isNull();
  }
}
