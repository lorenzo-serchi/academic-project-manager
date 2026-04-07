/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.assignment;

import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.assignmentHasHonorsStatus;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.assignmentIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.assignmentIsCreatedBefore;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.assignmentIsLastActiveAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.assignmentIsLastActiveBefore;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.assignmentPublishedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.assignmentScoreIsGreaterThanOrEqualTo;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.assignmentScoreIsLessThan;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.assignmentTaskHasLabels;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.spaceOfAssignmentHasIdIn;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.usersAreAdvising;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.exceptions.RestException;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.rest.util.JsonPatchUtil;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRules;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.assignment.dto.AddAdvisorToAssignmentRequest;
import org.codeberg.lorenzosm.core.adapters.rest.assignment.dto.AssignmentSortRuleDto.AssignmentSortFieldDto;
import org.codeberg.lorenzosm.core.adapters.rest.assignment.dto.GetAssignmentRequest;
import org.codeberg.lorenzosm.core.adapters.rest.assignment.dto.ListAssignmentsRequest;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AddAdvisorToAssignmentCommand;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentCursor;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSortRule;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSortRule.AssignmentSortField;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.GetAssignmentQuery;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.UpdateAssignmentCommand;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.exceptions.UserNotFoundException;

@Dependent
public class AssignmentRequestMapper {

  private final IdMapper idMapper;
  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper<Assignment, AssignmentCursor> paginationRequestMapper;
  private final JsonPatchUtil jsonPatchUtil;

  @Inject
  AssignmentRequestMapper(
      @Nonnull IdMapper idMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper<Assignment, AssignmentCursor> paginationRequestMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.idMapper = idMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  AddAdvisorToAssignmentCommand toCommand(
      @Nonnull AddAdvisorToAssignmentRequest request, @Nonnull String assignmentIdString) {
    final AssignmentId assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            assignmentIdString, AssignmentId::of, AssignmentNotFoundException::new);
    final UserId advisorUserId =
        idMapper.toDomainThrowingOnInvalid(
            request.advisorUserId(), UserId::of, UserNotFoundException::new);
    return new AddAdvisorToAssignmentCommand(assignmentId, advisorUserId);
  }

  @Nonnull
  UpdateAssignmentCommand toCommand(
      @Nonnull AssignmentDto existingAssignment, @Nonnull JsonMergePatch jsonMergePatch) {
    final AssignmentDto desired =
        jsonPatchUtil.mergePatchDto(existingAssignment, jsonMergePatch, AssignmentDto.class);

    var update =
        UpdateAssignmentCommand.newBuilder()
            .assignmentId(AssignmentId.of(existingAssignment.getId()));

    // ensure immutable fields didn't change
    if (!Objects.equals(desired.getId(), existingAssignment.getId())) {
      throw RestException.ofImmutableField(AssignmentDto.ID_KEY);
    }
    if (!Objects.equals(desired.getTaskId(), existingAssignment.getTaskId())) {
      throw RestException.ofImmutableField(AssignmentDto.TASK_ID_KEY);
    }
    if (!Objects.equals(desired.getTaskTitle(), existingAssignment.getTaskTitle())) {
      throw RestException.ofImmutableField(AssignmentDto.TASK_TITLE_KEY);
    }
    if (!Objects.equals(desired.getTeam(), existingAssignment.getTeam())) {
      throw RestException.ofImmutableField(AssignmentDto.TEAM_KEY);
    }
    if (!Objects.equals(desired.getAdvisors(), existingAssignment.getAdvisors())) {
      throw RestException.ofImmutableField(AssignmentDto.ADVISORS_KEY);
    }
    if (!Objects.equals(desired.getEndedAt(), existingAssignment.getEndedAt())) {
      throw RestException.ofImmutableField(AssignmentDto.ENDED_AT_KEY);
    }
    if (!Objects.equals(desired.getLastActiveAt(), existingAssignment.getLastActiveAt())) {
      throw RestException.ofImmutableField(AssignmentDto.LAST_ACTIVE_AT_KEY);
    }
    if (!Objects.equals(desired.getCreatedAt(), existingAssignment.getCreatedAt())) {
      throw RestException.ofImmutableField(AssignmentDto.CREATED_AT_KEY);
    }

    // map changed fields to the update command
    if (!Objects.equals(desired.getProgress(), existingAssignment.getProgress())) {
      update.progress(AssignmentProgress.of(desired.getProgress()));
    }
    if (!Objects.equals(desired.getScore(), existingAssignment.getScore())) {
      final AssignmentScore score =
          desired.getScore() != null
              ? AssignmentScore.of(desired.getScore().getValue())
                  .withHonors(desired.getScore().getHonors())
                  .build()
              : null;
      update.score(score);
    }
    if (!Objects.equals(desired.getPublished(), existingAssignment.getPublished())) {
      update.published(desired.getPublished());
    }

    return update.build();
  }

  @Nonnull
  GetAssignmentQuery toQuery(@Nonnull GetAssignmentRequest request) {
    final AssignmentId assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            request.assignmentId(), AssignmentId::of, AssignmentNotFoundException::new);
    return new GetAssignmentQuery(assignmentId);
  }

  @Nonnull
  Query<Assignment, AssignmentCursor> toQuery(@Nonnull ListAssignmentsRequest request) {
    final var query =
        Query.newBuilder(
            paginationRequestMapper.toQuery(request.paginationRequest(), AssignmentCursor.class));

    // map filters
    final var filters = SpecificationBuilder.<Assignment>newBuilder();

    if (!request.spaceIds().isEmpty()) {
      final Set<SpaceId> spaceIds =
          idMapper.toDomainSkippingInvalid(request.spaceIds(), SpaceId::of);
      filters.and(spaceOfAssignmentHasIdIn(spaceIds));
    }
    if (!request.advisorUserIds().isEmpty()) {
      final Set<UserId> advisorUserIds =
          idMapper.toDomainSkippingInvalid(request.advisorUserIds(), UserId::of);
      filters.and(usersAreAdvising(advisorUserIds));
    }
    if (request.published() != null) {
      filters.and(assignmentPublishedStatusIs(request.published()));
    }
    if (request.createdAfterOrAt() != null) {
      filters.and(assignmentIsCreatedAfterOrAt(request.createdAfterOrAt()));
    }
    if (request.createdBefore() != null) {
      filters.and(assignmentIsCreatedBefore(request.createdBefore()));
    }
    if (request.lastActiveAfterOrAt() != null) {
      filters.and(assignmentIsLastActiveAfterOrAt(request.lastActiveAfterOrAt()));
    }
    if (request.lastActiveBefore() != null) {
      filters.and(assignmentIsLastActiveBefore(request.lastActiveBefore()));
    }
    if (request.scoreGreaterThanOrEqual() != null) {
      filters.and(assignmentScoreIsGreaterThanOrEqualTo(request.scoreGreaterThanOrEqual()));
    }
    if (request.scoreLessThan() != null) {
      filters.and(assignmentScoreIsLessThan(request.scoreLessThan()));
    }
    if (request.honors() != null) {
      filters.and(assignmentHasHonorsStatus(request.honors()));
    }
    if (!request.labelIds().isEmpty()) {
      final Set<LabelId> labelIds =
          idMapper.toDomainSkippingInvalid(request.labelIds(), LabelId::of);
      filters.and(assignmentTaskHasLabels(labelIds));
    }
    query.filter(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      final SortRules<Assignment> sortRules =
          sortRuleMapper.toDomain(
              request.sortRules(), AssignmentSortFieldDto.class, this::mapSortRule);
      if (sortRules != null) {
        query.sortBy(sortRules);
      }
    }

    return query.build();
  }

  private @Nonnull FieldSortRule<Assignment> mapSortRule(
      @Nonnull AssignmentSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final AssignmentSortField spaceSortField =
        switch (sortFieldDto) {
          case PROGRESS -> AssignmentSortField.PROGRESS;
          case ASSIGNED_AT -> AssignmentSortField.ASSIGNED_AT;
          case LAST_ACTIVE_AT -> AssignmentSortField.LAST_ACTIVE_AT;
          case SCORE -> AssignmentSortField.SCORE;
        };
    return new AssignmentSortRule(spaceSortField, sortDirection);
  }
}
