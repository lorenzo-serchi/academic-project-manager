/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.request.projectors;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.inject.Inject;
import java.time.Clock;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.bundle.JpaRootProjectionBundle;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.projector.JpaRootProjector;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.ListOptionalField;
import org.codeberg.lorenzosm.projectmanager.common.util.TypeRef;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.user.JpaUserProjectionBundle;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.request.RequestEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request_;

@Dependent
public class JpaRequestProjectionBundle
    implements JpaRootProjectionBundle<
        Request,
        RequestEntityDto,
        RequestCursor,
        JpaBasicProjection,
        ListOptionalField,
        RequestListQuery> {

  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};
  private static final String TYPE_ALIAS = "request_type";

  private final Clock clock;
  private final Set<AbstractRequestProjector> exitingSubtypeProjectors;
  private final JpaUserProjectionBundle userProjectionBundle;

  @Inject
  public JpaRequestProjectionBundle(
      @Nonnull Clock clock,
      @Nonnull Instance<AbstractRequestProjector> exitingSubtypeProjectors,
      @Nonnull JpaUserProjectionBundle userProjectionBundle) {
    this.clock = clock;
    this.exitingSubtypeProjectors = exitingSubtypeProjectors.stream().collect(Collectors.toSet());
    this.userProjectionBundle = userProjectionBundle;
  }

  @Override
  public @Nonnull JpaRootProjector<Request, RequestListQuery, ListOptionalField, JpaBasicProjection>
      getProjector() {
    return (request, query, optionalFieldsJob, ctx) ->
        AbstractRequestProjector.projectBaseFields(request, userProjectionBundle, ctx)
            .addSelection(request.get(Request_.type).alias(TYPE_ALIAS))
            // add selections for subtypes
            .addSelections(
                exitingSubtypeProjectors.stream()
                    .map(
                        subtypeProjector ->
                            subtypeProjector.projectAdditionalFields(request, query, ctx))
                    .flatMap(List::stream)
                    .toList())
            .build();
  }

  @Override
  public @Nonnull TypeRef<JpaBasicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<RequestEntityDto> getEntityDtoExtractor() {
    return (proj, tuple) ->
        switch (proj.get(TYPE_ALIAS, RequestType.class, tuple)) {
          case ASSIGNMENT_PROGRESS_REVIEW ->
              CDI.current()
                  .select(AssignmentProgressReviewRequestProjector.class)
                  .get()
                  .toEntityDto(proj, tuple);
          case TASK_ASSIGNMENT ->
              CDI.current()
                  .select(TaskAssignmentRequestProjector.class)
                  .get()
                  .toEntityDto(proj, tuple);
          case TEAM_JOIN ->
              CDI.current().select(TeamJoinRequestProjector.class).get().toEntityDto(proj, tuple);
          case TEAM_VERIFICATION ->
              CDI.current()
                  .select(TeamVerificationRequestProjector.class)
                  .get()
                  .toEntityDto(proj, tuple);
        };
  }

  @Override
  public @Nonnull JpaCursorExtractor<RequestCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        AbstractRequestProjector.extractCursor(proj, sortRules, tuple, clock.instant());
  }
}
