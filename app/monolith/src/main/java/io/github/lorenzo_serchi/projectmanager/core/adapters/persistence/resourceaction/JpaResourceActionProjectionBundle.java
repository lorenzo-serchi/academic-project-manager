/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resourceaction;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import java.time.Clock;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionSortRule.ResourceActionSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceActionEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class JpaResourceActionProjectionBundle
    implements JpaProjectionBundle<
        ResourceAction,
        ResourceActionEntityDto,
        ResourceActionCursor,
        JpaBasicProjection,
        ListOptionalField,
        ResourceActionListQuery> {

  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};

  // non-optional fields
  private static final String DB_ID_ALIAS = "resourceAction_id";
  private static final String ACTION_ID_ALIAS = "resourceAction_actionId";
  private static final String TYPE_ALIAS = "resourceAction_type";
  private static final String RESOURCE_ID_ALIAS = "resourceAction_resourceId";
  private static final String OLD_PARENT_ID_ALIAS = "resourceAction_oldParentId";
  private static final String OLD_NAME_ALIAS = "resourceAction_oldName";
  private static final String NEW_PARENT_ID_ALIAS = "resourceAction_newParentId";
  private static final String NEW_NAME_ALIAS = "resourceAction_newName";
  private static final String ACTOR_USER_ID_ALIAS = "resourceAction_actorUserId";
  private static final String TIMESTAMP_ALIAS = "resourceAction_timestamp";

  private final Clock clock;

  @Inject
  public JpaResourceActionProjectionBundle(@Nonnull Clock clock) {
    this.clock = clock;
  }

  @Override
  public @Nonnull JpaProjector<
          ResourceAction, ResourceActionListQuery, ListOptionalField, JpaBasicProjection>
      getProjector() {
    return (resourceAction, query, optionalFieldsJob, ctx) -> {
      final Join<ResourceAction, Resource> actionResource =
          ctx.join(resourceAction, ResourceAction_.resource);
      return JpaBasicProjection.newBuilder()
          .addSelections(
              resourceAction.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
              resourceAction.get(ResourceAction_.actionId).alias(ACTION_ID_ALIAS),
              resourceAction.get(ResourceAction_.type).alias(TYPE_ALIAS),
              actionResource.get(Resource_.resourceId).alias(RESOURCE_ID_ALIAS),
              resourceAction.get(ResourceAction_.oldParentId).alias(OLD_PARENT_ID_ALIAS),
              resourceAction.get(ResourceAction_.oldName).alias(OLD_NAME_ALIAS),
              resourceAction.get(ResourceAction_.newParentId).alias(NEW_PARENT_ID_ALIAS),
              resourceAction.get(ResourceAction_.newName).alias(NEW_NAME_ALIAS),
              resourceAction.get(ResourceAction_.actorUserId).alias(ACTOR_USER_ID_ALIAS),
              resourceAction.get(ResourceAction_.timestamp).alias(TIMESTAMP_ALIAS))
          .build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaBasicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<ResourceActionEntityDto> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new ResourceActionEntityDto(
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(ACTION_ID_ALIAS, ResourceActionIdExt.class, tuple),
            proj.get(TYPE_ALIAS, ResourceActionType.class, tuple),
            proj.get(RESOURCE_ID_ALIAS, ResourceIdExt.class, tuple),
            proj.get(OLD_PARENT_ID_ALIAS, ResourceIdExt.class, tuple),
            proj.get(OLD_NAME_ALIAS, ResourceName.class, tuple),
            proj.get(NEW_PARENT_ID_ALIAS, ResourceIdExt.class, tuple),
            proj.get(NEW_NAME_ALIAS, ResourceName.class, tuple),
            proj.get(ACTOR_USER_ID_ALIAS, UserIdExt.class, tuple),
            proj.get(TIMESTAMP_ALIAS, Instant.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<ResourceActionCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        ResourceActionCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(TIMESTAMP_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(ResourceActionSortField.TIMESTAMP)),
            clock.instant());
  }
}
