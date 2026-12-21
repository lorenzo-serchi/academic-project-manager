/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resource;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.AbstractTreeNode_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodeName_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodePath_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceSortRule.ResourceSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.FolderType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceData_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task_;

@ApplicationScoped
public class JpaResourceProjectionBundle
    implements JpaProjectionBundle<
        Resource,
        ResourceEntityDtoPartial,
        ResourceCursor,
        JpaResourceProjection,
        ResourceListOptionalField,
        ResourceListQuery> {

  // non-optional fields
  static final String DB_ID_ALIAS = "resource_id";
  private static final TypeRef<JpaResourceProjection> PROJECTION_TYPE =
      new TypeRef<JpaResourceProjection>() {};
  private static final String RESOURCE_ID_ALIAS = "resource_resourceId";
  private static final String IS_FOLDER_ALIAS = "resource_isFolder";
  private static final String FOLDER_TYPE_ALIAS = "resource_folderType";
  private static final String NAME_ALIAS = "resource_name";
  private static final String FULL_PATH_ALIAS = "resource_fullPath";
  private static final String MEDIA_TYPE_ALIAS = "resource_mediaType";
  private static final String SIZE_ALIAS = "resource_size";
  private static final String CREATED_AT_ALIAS = "resource_createdAt";
  private static final String CHILDREN_COUNT_ALIAS = "resource_childrenCount";
  private static final String DELETED_AT_ALIAS = "resource_deletedAt";
  private static final String ARCHIVED_AT_ALIAS = "resource_archivedAt";
  // optional fields
  private static final String CREATOR_ALIAS = "resource_creator";
  private static final String ASSIGNMENT_ID_ALIAS = "resource_assignmentId";
  private static final String ASSIGNMENT_SCORE_ALIAS = "resource_assignmentScore";
  private static final String TASK_TITLE_ALIAS = "resource_taskTitle";
  private static final String PARENT_FOLDER_RESOURCE_ID_ALIAS = "resource_parentFolder_resourceId";
  // fields for cursor
  private static final String DEPTH_ALIAS = "resource_depth";
  private static final String TEXT_SEARCH_QUERY_RELEVANCE_ALIAS =
      "resource_textSearchQueryRelevance";

  private final Clock clock;
  private final JpaSpaceMemberProjectionBundle spaceMemberProjectionBundle;
  private final JpaUtils jpaUtils;

  @Inject
  public JpaResourceProjectionBundle(
      @Nonnull Clock clock,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaSpaceMemberProjectionBundle spaceMemberProjectionBundle) {
    this.clock = clock;
    this.spaceMemberProjectionBundle = spaceMemberProjectionBundle;
    this.jpaUtils = jpaUtils;
  }

  @Override
  public @Nonnull JpaProjector<
          Resource, ResourceListQuery, ResourceListOptionalField, JpaResourceProjection>
      getProjector() {
    return (resource, query, optionalFieldsJob, ctx) -> {
      final String textSearchQuery = query != null ? query.textSearchQuery() : null;
      // non-optional fields
      final var proj =
          JpaResourceProjection.newBuilder(textSearchQuery)
              .addSelections(
                  resource.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                  resource.get(Resource_.resourceId).alias(RESOURCE_ID_ALIAS),
                  resource.get(Resource_.folder).alias(IS_FOLDER_ALIAS),
                  resource.get(Resource_.folderType).alias(FOLDER_TYPE_ALIAS),
                  resource
                      .get(AbstractTreeNode_.name)
                      .get(DefaultTreeNodeName_.nameText)
                      .alias(NAME_ALIAS),
                  resource
                      .get(AbstractTreeNode_.fullPath)
                      .get(DefaultTreeNodePath_.pathText)
                      .alias(FULL_PATH_ALIAS),
                  resource.get(Resource_.data).get(ResourceData_.mediaType).alias(MEDIA_TYPE_ALIAS),
                  resource.get(Resource_.data).get(ResourceData_.size).alias(SIZE_ALIAS),
                  resource.get(Resource_.createdAt).alias(CREATED_AT_ALIAS),
                  resource.get(AbstractTreeNode_.childrenCount).alias(CHILDREN_COUNT_ALIAS),
                  resource.get(Resource_.deletedAt).alias(DELETED_AT_ALIAS),
                  resource.get(Resource_.archivedAt).alias(ARCHIVED_AT_ALIAS));
      // optional fields
      for (ResourceListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
        switch (fieldToInclude) {
          case CREATOR -> {
            proj.addProjection(
                spaceMemberProjectionBundle.projectIncludingFields(
                    ctx.join(resource, Resource_.creator),
                    ctx,
                    Set.of(SpaceMemberListOptionalField.USER)),
                spaceMemberProjectionBundle.getProjectionType(),
                CREATOR_ALIAS);
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case ASSIGNMENT_ID -> {
            final Join<Resource, Assignment> resourceAssignment =
                ctx.join(resource, Resource_.assignment);
            proj.addSelection(
                resourceAssignment.get(Assignment_.assignmentId).alias(ASSIGNMENT_ID_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case ASSIGNMENT_SCORE -> {
            final Join<Resource, Assignment> resourceAssignment =
                ctx.join(resource, Resource_.assignment);
            proj.addSelection(
                resourceAssignment.get(Assignment_.score).alias(ASSIGNMENT_SCORE_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case TASK_TITLE -> {
            final Join<Resource, Assignment> resourceAssignment =
                ctx.join(resource, Resource_.assignment);
            final Join<Assignment, Task> resourceTask =
                ctx.join(resourceAssignment, Assignment_.task);
            proj.addSelection(resourceTask.get(Task_.title).alias(TASK_TITLE_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case PARENT_ID -> {
            final Join<?, Resource> resourceParent =
                ctx.join(resource, Resource_.parentFolder, JoinType.LEFT);
            proj.addSelection(
                resourceParent.get(Resource_.resourceId).alias(PARENT_FOLDER_RESOURCE_ID_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
        }
      }
      // required fields for cursor
      // FIXME [performance] no need to fetch the depth if no sorting is being done based on it...
      proj.addSelection(resource.get(AbstractTreeNode_.depth).alias(DEPTH_ALIAS));
      if (textSearchQuery != null) {
        proj.addSelection(
            jpaUtils
                .trigramSimilarity(
                    resource.get(AbstractTreeNode_.fullPath).get(DefaultTreeNodePath_.pathText),
                    textSearchQuery)
                .alias(TEXT_SEARCH_QUERY_RELEVANCE_ALIAS));
      }
      return proj.build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaResourceProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<ResourceEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new ResourceEntityDtoPartial(
            // non-optional fields
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(RESOURCE_ID_ALIAS, ResourceIdExt.class, tuple),
            proj.get(IS_FOLDER_ALIAS, Boolean.class, tuple),
            proj.get(FOLDER_TYPE_ALIAS, FolderType.class, tuple),
            ResourceName.of(proj.get(NAME_ALIAS, String.class, tuple)),
            proj.get(FULL_PATH_ALIAS, String.class, tuple),
            proj.get(MEDIA_TYPE_ALIAS, String.class, tuple),
            proj.get(SIZE_ALIAS, Integer.class, tuple),
            proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
            proj.get(CHILDREN_COUNT_ALIAS, Byte.class, tuple),
            proj.get(DELETED_AT_ALIAS, Instant.class, tuple),
            proj.get(ARCHIVED_AT_ALIAS, Instant.class, tuple),
            // optional fields
            spaceMemberProjectionBundle.extractEntityDtoOrNull(
                proj.getOrNull(CREATOR_ALIAS, spaceMemberProjectionBundle.getProjectionType()),
                tuple),
            proj.getOrNull(ASSIGNMENT_ID_ALIAS, AssignmentIdExt.class, tuple),
            proj.getOrNull(ASSIGNMENT_SCORE_ALIAS, AssignmentScore.class, tuple),
            proj.getOrNull(TASK_TITLE_ALIAS, TaskTitle.class, tuple),
            proj.getOrNull(PARENT_FOLDER_RESOURCE_ID_ALIAS, ResourceIdExt.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<ResourceCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        ResourceCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(TEXT_SEARCH_QUERY_RELEVANCE_ALIAS, Double.class, tuple),
                sortRules.getDirectionForSimilarityOrNull()),
            FieldCursor.ofNullable(
                proj.get(DEPTH_ALIAS, Byte.class, tuple),
                sortRules.getDirectionForFieldOrNull(ResourceSortField.DEPTH)),
            FieldCursor.ofNullable(
                proj.get(NAME_ALIAS, ResourceName.class, tuple).getText(),
                sortRules.getDirectionForFieldOrNull(ResourceSortField.NAME)),
            FieldCursor.ofNullable(
                proj.get(SIZE_ALIAS, Integer.class, tuple),
                sortRules.getDirectionForFieldOrNull(ResourceSortField.SIZE)),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(ResourceSortField.CREATED_AT)),
            clock.instant());
  }
}
