/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import java.time.Clock;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.AbstractTreeNode_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodeName_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule.LabelSortField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelColor;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space_;

@ApplicationScoped
public class JpaLabelProjectionBundle
    implements JpaProjectionBundle<
        Label,
        LabelEntityDtoPartial,
        LabelCursor,
        JpaBasicProjection,
        LabelListOptionalField,
        LabelListQuery> {

  // non-optional fields
  static final String DB_ID_ALIAS = "label_id";
  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};
  private static final String ID_ALIAS = "label_labelId";
  private static final String NAME_ALIAS = "label_name";
  private static final String DESCRIPTION_ALIAS = "label_description";
  private static final String CREATED_AT_ALIAS = "label_createdAt";
  private static final String MODIFIED_AT_ALIAS = "label_modifiedAt";
  private static final String COLOR_ALIAS = "label_color";
  private static final String PARENT_LABEL_DB_ID_ALIAS = "label_parentLabelDbId";
  private static final String CHILDREN_COUNT_ALIAS = "label_childrenCount";
  // optional fields
  private static final String SPACE_ID_ALIAS = "label_spaceId";
  private static final String PARENT_LABEL_ID_ALIAS = "label_parentLabelId";
  // fields for cursor
  private static final String DEPTH_ALIAS = "label_depth";

  private final Clock clock;

  @Inject
  public JpaLabelProjectionBundle(@Nonnull Clock clock) {
    this.clock = clock;
  }

  @Override
  public @Nonnull JpaProjector<Label, LabelListQuery, LabelListOptionalField, JpaBasicProjection>
      getProjector() {
    return (label, query, optionalFieldsJob, ctx) -> {

      // non-optional fields
      final Join<Label, Label> labelParent = ctx.join(label, Label_.parentLabel, JoinType.LEFT);
      final var proj =
          JpaBasicProjection.newBuilder()
              .addSelections(
                  label.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                  label.get(Label_.labelId).alias(ID_ALIAS),
                  label
                      .get(AbstractTreeNode_.name)
                      .get(DefaultTreeNodeName_.nameText)
                      .alias(NAME_ALIAS),
                  label.get(Label_.description).alias(DESCRIPTION_ALIAS),
                  label.get(Label_.createdAt).alias(CREATED_AT_ALIAS),
                  label.get(Label_.modifiedAt).alias(MODIFIED_AT_ALIAS),
                  label.get(Label_.color).alias(COLOR_ALIAS),
                  labelParent.get(AbstractBaseEntity_.id).alias(PARENT_LABEL_DB_ID_ALIAS),
                  label.get(AbstractTreeNode_.childrenCount).alias(CHILDREN_COUNT_ALIAS));

      // optional fields
      for (LabelListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
        switch (fieldToInclude) {
          case SPACE_ID -> {
            final Join<Label, Space> labelSpace = label.join(Label_.space);
            proj.addSelection(labelSpace.get(Space_.spaceId).alias(SPACE_ID_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case PARENT_ID -> {
            proj.addSelection(labelParent.get(Label_.labelId).alias(PARENT_LABEL_ID_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
        }
      }

      // fields for cursor
      // FIXME [performance] no need to fetch the depth if no sorting is being done based on it...
      proj.addSelection(label.get(AbstractTreeNode_.depth).alias(DEPTH_ALIAS));

      return proj.build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaBasicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<LabelEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new LabelEntityDtoPartial(
            // non-optional fields
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(ID_ALIAS, LabelIdExt.class, tuple),
            LabelName.of(proj.get(NAME_ALIAS, String.class, tuple)),
            proj.get(DESCRIPTION_ALIAS, LabelDescription.class, tuple),
            proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
            proj.get(MODIFIED_AT_ALIAS, Instant.class, tuple),
            proj.get(COLOR_ALIAS, LabelColor.class, tuple),
            proj.get(PARENT_LABEL_DB_ID_ALIAS, Long.class, tuple),
            proj.get(CHILDREN_COUNT_ALIAS, Byte.class, tuple),
            // optional fields
            proj.getOrNull(SPACE_ID_ALIAS, SpaceIdExt.class, tuple),
            proj.getOrNull(PARENT_LABEL_ID_ALIAS, LabelIdExt.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<LabelCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        LabelCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(DEPTH_ALIAS, Byte.class, tuple),
                sortRules.getDirectionForFieldOrNull(LabelSortField.DEPTH)),
            FieldCursor.ofNullable(
                proj.get(NAME_ALIAS, String.class, tuple),
                sortRules.getDirectionForFieldOrNull(LabelSortField.NAME)),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(LabelSortField.CREATED_AT)),
            clock.instant());
  }
}
