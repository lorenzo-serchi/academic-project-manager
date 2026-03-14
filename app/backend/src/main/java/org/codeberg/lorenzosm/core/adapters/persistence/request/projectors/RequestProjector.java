/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.request.projectors;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.inject.Inject;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.util.ArrayList;
import java.util.Set;
import java.util.function.ToLongFunction;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.core.adapters.persistence.user.UserProjector;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestCursor;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.RequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.RequestType;
import org.codeberg.lorenzosm.core.domain.model.request.Request_;

@Dependent
public class RequestProjector {

  private static final String TYPE_ALIAS = "request-type";
  private final Instance<AbstractRequestProjector> existingProjectors;
  private final UserProjector userProjector;

  @Inject
  RequestProjector(
      @Nonnull Instance<AbstractRequestProjector> projectors,
      @Nonnull UserProjector userProjector) {
    this.existingProjectors = projectors;
    this.userProjector = userProjector;
  }

  public static @Nonnull ToLongFunction<Tuple> getIdFunction() {
    return AbstractRequestProjector.getIdFunction();
  }

  @Nonnull
  public static RequestCursor extractCursor(@Nonnull Tuple tuple) {
    return AbstractRequestProjector.extractCursor(tuple);
  }

  public @Nonnull Selection<?>[] project(
      @Nonnull Root<Request> request, @Nonnull CriteriaBuilder cb) {
    final ArrayList<Selection<?>> selections = new ArrayList<>();
    final Set<AbstractRequestProjector> projectors =
        existingProjectors.stream().collect(Collectors.toSet());
    for (AbstractRequestProjector projector : projectors) {
      selections.addAll(projector.project(request, cb));
    }
    selections.addAll(AbstractRequestProjector.project(request, userProjector, cb));
    final Selection<?> typeSelection = request.get(Request_.type).alias(TYPE_ALIAS);
    selections.add(typeSelection);
    return selections.toArray(new Selection<?>[0]);
  }

  public @Nonnull RequestEntityDto fromTuple(@Nonnull Tuple tuple) {
    return switch (tuple.get(TYPE_ALIAS, RequestType.class)) {
      case ASSIGNMENT_PROGRESS_REVIEW ->
          CDI.current()
              .select(AssignmentProgressReviewRequestProjector.class)
              .get()
              .fromTuple(tuple);
      case TASK_ASSIGNMENT ->
          CDI.current().select(TaskAssignmentRequestProjector.class).get().fromTuple(tuple);
      case TEAM_JOIN -> CDI.current().select(TeamJoinRequestProjector.class).get().fromTuple(tuple);
      case TEAM_VERIFICATION ->
          CDI.current().select(TeamVerificationRequestProjector.class).get().fromTuple(tuple);
    };
  }
}
