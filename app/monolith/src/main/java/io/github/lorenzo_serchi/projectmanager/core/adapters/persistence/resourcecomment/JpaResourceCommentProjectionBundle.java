/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resourcecomment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentSortRule.ResourceCommentSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentText;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

@ApplicationScoped
public class JpaResourceCommentProjectionBundle
    implements JpaProjectionBundle<
        ResourceComment,
        ResourceCommentEntityDtoPartial,
        ResourceCommentCursor,
        JpaBasicProjection,
        ListOptionalField,
        ResourceCommentListQuery> {

  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};

  // non-optional fields
  private static final String DB_ID_ALIAS = "comment_id";
  private static final String COMMENT_ID_ALIAS = "comment_commentId";
  private static final String TEXT_ALIAS = "comment_text";
  private static final String CREATED_AT_ALIAS = "comment_createdAt";
  private static final String MODIFIED_AT_ALIAS = "comment_modifiedAt";
  private static final String CREATOR_ALIAS = "comment_creator";

  private final Clock clock;
  private final JpaSpaceMemberProjectionBundle spaceMemberProjectionBundle;

  @Inject
  public JpaResourceCommentProjectionBundle(
      @Nonnull Clock clock, @Nonnull JpaSpaceMemberProjectionBundle spaceMemberProjectionBundle) {
    this.clock = clock;
    this.spaceMemberProjectionBundle = spaceMemberProjectionBundle;
  }

  @Override
  public @Nonnull JpaProjector<
          ResourceComment, ResourceCommentListQuery, ListOptionalField, JpaBasicProjection>
      getProjector() {
    return (comment, query, optionalFieldsJob, ctx) -> {
      final Join<?, SpaceMember> commentCreator = ctx.join(comment, ResourceComment_.creator);
      return JpaBasicProjection.newBuilder()
          .addSelections(
              comment.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
              comment.get(ResourceComment_.commentId).alias(COMMENT_ID_ALIAS),
              comment.get(ResourceComment_.text).alias(TEXT_ALIAS),
              comment.get(ResourceComment_.createdAt).alias(CREATED_AT_ALIAS),
              comment.get(ResourceComment_.modifiedAt).alias(MODIFIED_AT_ALIAS),
              comment.get(ResourceComment_.creator).alias(CREATOR_ALIAS))
          .addProjection(
              spaceMemberProjectionBundle.projectIncludingFields(
                  commentCreator, ctx, Set.of(SpaceMemberListOptionalField.USER)),
              spaceMemberProjectionBundle.getProjectionType(),
              CREATOR_ALIAS)
          .build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaBasicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<ResourceCommentEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new ResourceCommentEntityDtoPartial(
            // non-optional fields
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(COMMENT_ID_ALIAS, ResourceCommentIdExt.class, tuple),
            proj.get(TEXT_ALIAS, ResourceCommentText.class, tuple),
            proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
            proj.get(MODIFIED_AT_ALIAS, Instant.class, tuple),
            spaceMemberProjectionBundle.extractEntityDto(
                proj.get(CREATOR_ALIAS, spaceMemberProjectionBundle.getProjectionType()), tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<ResourceCommentCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        ResourceCommentCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(ResourceCommentSortField.CREATED_AT)),
            clock.instant());
  }
}
