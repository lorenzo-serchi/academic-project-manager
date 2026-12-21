/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.inboxentry;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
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
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntryCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntrySortRule.InboxEntrySortField;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.InboxEntryEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update_;

@ApplicationScoped
public class JpaInboxEntryProjectionBundle
    implements JpaProjectionBundle<
        InboxEntry,
        InboxEntryEntityDto,
        InboxEntryCursor,
        JpaBasicProjection,
        ListOptionalField,
        InboxEntryListQuery> {

  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};

  // non-optional fields
  private static final String DB_ID_ALIAS = "inboxEntry_id";
  private static final String UPDATE_ID_ALIAS = "inboxEntry_updateId";
  private static final String UPDATE_TYPE_ALIAS = "inboxEntry_updateType";
  private static final String UPDATE_PAYLOAD_ALIAS = "inboxEntry_updatePayload";
  private static final String UPDATE_CREATED_AT_ALIAS = "inboxEntry_updateCreatedAt";
  private static final String SEEN_ALIAS = "inboxEntry_seen";

  private final Clock clock;
  private final EntityManager em;

  @Inject
  public JpaInboxEntryProjectionBundle(@Nonnull Clock clock, @Nonnull EntityManager em) {
    this.clock = clock;
    this.em = em;
  }

  @Override
  public @Nonnull JpaProjector<
          InboxEntry, InboxEntryListQuery, ListOptionalField, JpaBasicProjection>
      getProjector() {
    return (inboxEntry, query, optionalFieldsJob, ctx) -> {
      final CriteriaBuilder cb = em.getCriteriaBuilder();
      final Join<InboxEntry, Update> inboxEntryUpdate = ctx.join(inboxEntry, InboxEntry_.update);
      return JpaBasicProjection.newBuilder()
          .addSelections(
              inboxEntry.get(InboxEntry_.inboxEntryId).alias(DB_ID_ALIAS),
              inboxEntryUpdate.get(Update_.updateId).alias(UPDATE_ID_ALIAS),
              inboxEntryUpdate.get(Update_.type).alias(UPDATE_TYPE_ALIAS),
              inboxEntryUpdate.get(Update_.payload).alias(UPDATE_PAYLOAD_ALIAS),
              inboxEntryUpdate.get(Update_.createdAt).alias(UPDATE_CREATED_AT_ALIAS),
              cb.selectCase()
                  .when(inboxEntry.get(InboxEntry_.seenAt).isNotNull(), true)
                  .otherwise(false)
                  .alias(SEEN_ALIAS))
          .build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaBasicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<InboxEntryEntityDto> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new InboxEntryEntityDto(
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(UPDATE_ID_ALIAS, UpdateIdExt.class, tuple),
            proj.get(UPDATE_TYPE_ALIAS, UpdateType.class, tuple),
            proj.get(UPDATE_PAYLOAD_ALIAS, String.class, tuple),
            proj.get(UPDATE_CREATED_AT_ALIAS, Instant.class, tuple),
            proj.get(SEEN_ALIAS, Boolean.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<InboxEntryCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        InboxEntryCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, InboxEntryId.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(UPDATE_CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(InboxEntrySortField.CREATED_AT)),
            clock.instant());
  }
}
