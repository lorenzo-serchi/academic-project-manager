/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */
import { CapabilityDto } from '../../generated/models/capability-dto';
import { Capability } from '../../../types/capability';
import { ProblemTypeDto } from '../../generated/models/problem-type-dto';
import { ErrorType } from '../../../types/error-type';

export function toDomainCapability(capabilityDto: CapabilityDto): Capability {
  const denialReasons = capabilityDto.denialReasons;
  return {
    value: capabilityDto.value,
    denialReasons: denialReasons?.map(denialReason => ({
      type: mapType(denialReason.type),
      text: denialReason.detail,
    })),
  };
}

function mapType(type?: string) {
  if (type === undefined) return undefined;
  if (!Object.values(ProblemTypeDto).includes(type as ProblemTypeDto)) return undefined;
  return problemTypeMap[type as ProblemTypeDto];
}

const problemTypeMap: Record<ProblemTypeDto, ErrorType> = {
  [ProblemTypeDto.HttpsExampleOrgErrorsNotFound]: ErrorType.NotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsConflict]: ErrorType.Conflict,
  [ProblemTypeDto.HttpsExampleOrgErrorsBadRequest]: ErrorType.BadRequest,
  [ProblemTypeDto.HttpsExampleOrgErrorsForbidden]: ErrorType.Forbidden,
  [ProblemTypeDto.HttpsExampleOrgErrorsInternal]: ErrorType.Internal,
  [ProblemTypeDto.HttpsExampleOrgErrorsUnauthorized]: ErrorType.Unauthorized,
  [ProblemTypeDto.HttpsExampleOrgErrorsAnnouncementNotFound]: ErrorType.AnnouncementNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsAssignmentNotFound]: ErrorType.AssignmentNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsAssignmentAlreadyPublished]:
    ErrorType.AssignmentAlreadyPublished,
  [ProblemTypeDto.HttpsExampleOrgErrorsAssignmentAlreadyArchived]:
    ErrorType.ResourceAlreadyArchived,
  [ProblemTypeDto.HttpsExampleOrgErrorsAssignmentActiveNotPublishable]:
    ErrorType.AssignmentActiveNotPublishable,
  [ProblemTypeDto.HttpsExampleOrgErrorsAssignmentArchivedProgressNotChangeable]:
    ErrorType.AssignmentArchivedProgressNotChangeable,
  [ProblemTypeDto.HttpsExampleOrgErrorsAssignmentArchivedAdvisorsNotChangeable]:
    ErrorType.AssignmentArchivedAdvisorsNotChangeable,
  [ProblemTypeDto.HttpsExampleOrgErrorsAssignmentAdvisorAlreadyAdvising]:
    ErrorType.AssignmentAdvisorAlreadyAdvising,
  [ProblemTypeDto.HttpsExampleOrgErrorsAssignmentAdvisorsLimitReached]:
    ErrorType.AssignmentAdvisorsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsAssignmentsProgressReviewNotFound]:
    ErrorType.AssignmentsProgressReviewNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsAssignmentsProgressReviewNotCreatableForArchivedAssignment]:
    ErrorType.AssignmentsProgressReviewNotCreatableForArchivedAssignment,
  [ProblemTypeDto.HttpsExampleOrgErrorsFaqNotFound]: ErrorType.FaqNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsFaqExistsWithQuestion]: ErrorType.FaqExistsWithQuestion,
  [ProblemTypeDto.HttpsExampleOrgErrorsFaqAlreadyDrafted]: ErrorType.FaqAlreadyDrafted,
  [ProblemTypeDto.HttpsExampleOrgErrorsFaqAlreadyNotDrafted]: ErrorType.FaqAlreadyNotDrafted,
  [ProblemTypeDto.HttpsExampleOrgErrorsFaqLabelAlreadyAssigned]: ErrorType.FaqLabelAlreadyAssigned,
  [ProblemTypeDto.HttpsExampleOrgErrorsFaqLabelsLimitReached]: ErrorType.FaqLabelsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsInboxNotFound]: ErrorType.InboxNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsInboxEntryNotFound]: ErrorType.InboxEntryNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsInboxEntryAlreadySeen]: ErrorType.InboxEntryAlreadySeen,
  [ProblemTypeDto.HttpsExampleOrgErrorsLabelNotFound]: ErrorType.LabelNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsLabelExistsWithName]: ErrorType.LabelExistsWithName,
  [ProblemTypeDto.HttpsExampleOrgErrorsLabelColorInvalidFormat]: ErrorType.LabelColorInvalidFormat,
  [ProblemTypeDto.HttpsExampleOrgErrorsLabelChildrenLimitReached]:
    ErrorType.LabelChildrenLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsLabelDepthLimitReached]: ErrorType.LabelDepthLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsProjectExistsWithName]: ErrorType.ProjectExistsWithName,
  [ProblemTypeDto.HttpsExampleOrgErrorsRequestNotFound]: ErrorType.RequestNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsRequestPendingExists]: ErrorType.PendingRequestExists,
  [ProblemTypeDto.HttpsExampleOrgErrorsRequestAlreadyReviewed]: ErrorType.RequestAlreadyReviewed,
  [ProblemTypeDto.HttpsExampleOrgErrorsRequestAlreadyAccepted]: ErrorType.RequestAlreadyAccepted,
  [ProblemTypeDto.HttpsExampleOrgErrorsRequestAlreadyDenied]: ErrorType.RequestAlreadyDenied,
  [ProblemTypeDto.HttpsExampleOrgErrorsRequestTaskAssignmentRequestableOnlyByLeaderOfVerifiedAndUnassignedTeamInSpace]:
    ErrorType.TaskAssignmentRequestableOnlyByLeaderOfVerifiedAndUnassignedTeam,
  [ProblemTypeDto.HttpsExampleOrgErrorsRequestTeamVerificationRequestableOnlyByLeader]:
    ErrorType.TeamVerificationRequestableOnlyByTeamLeader,
  [ProblemTypeDto.HttpsExampleOrgErrorsRequestAssignmentProgressReviewRequestableOnlyByLeaderOrAdvisors]:
    ErrorType.AssignmentProgressReviewRequestableOnlyByLeaderOrAdvisors,
  [ProblemTypeDto.HttpsExampleOrgErrorsRequestReviewableOnlyByOrganizer]:
    ErrorType.RequestReviewableOnlyByOrganizer,
  [ProblemTypeDto.HttpsExampleOrgErrorsRequestReviewableOnlyByTeamLeader]:
    ErrorType.RequestReviewableOnlyByTeamLeader,
  [ProblemTypeDto.HttpsExampleOrgErrorsRequestTaskAssignmentRequestableOnlyByTeamLeader]:
    ErrorType.TaskAssignmentRequestableOnlyByTeamLeader,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCommentNotFound]: ErrorType.ResourceCommentNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCommentCreatableOnlyByParticipants]:
    ErrorType.ResourceCommentCreatableOnlyByParticipants,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCommentNotCreatableOnFolders]:
    ErrorType.ResourceCommentNotCreatableOnFolders,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCommentNotCreatableOnDeletedResource]:
    ErrorType.ResourceCommentNotCreatableOnDeletedResource,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCommentNotCreatableOnArchivedResource]:
    ErrorType.ResourceCommentNotCreatableOnArchivedResource,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCommentNotCreatableInArchivedAssignment]:
    ErrorType.ResourceCommentNotCreatableInArchivedAssignment,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCommentNotChangeableOnDeletedResource]:
    ErrorType.ResourceCommentNotChangeableOnDeletedResource,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCommentNotChangeableOnArchivedResource]:
    ErrorType.ResourceCommentNotChangeableOnArchivedResource,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCommentNotChangeableInArchivedAssignment]:
    ErrorType.ResourceCommentNotChangeableInArchivedAssignment,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCommentNotDeletableOnArchivedResource]:
    ErrorType.ResourceCommentNotDeletableOnArchivedResource,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceNotFound]: ErrorType.ResourceNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceExistsWithName]: ErrorType.ResourceExistsWithName,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceAlreadyArchived]: ErrorType.ResourceAlreadyArchived,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceAlreadyDeleted]: ErrorType.ResourceAlreadyDeleted,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceNotCreatableInArchivedAssignment]:
    ErrorType.ResourceNotCreatableInArchivedAssignment,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceChildrenLimitReached]:
    ErrorType.ResourceChildrenLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceDepthLimitReached]:
    ErrorType.ResourceDepthLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceNotCreatableInTargetFolder]:
    ErrorType.ResourceNotCreatableInTargetFolder,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceRootNotCreatable]:
    ErrorType.ResourceRootNotCreatable,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceFilesMustHaveData]:
    ErrorType.ResourceFilesMustHaveData,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceFolderCannotHaveData]:
    ErrorType.ResourceFolderCannotHaveData,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceInvalidName]: ErrorType.ResourceInvalidName,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceOnlyFoldersCanHaveChildren]:
    ErrorType.ResourceOnlyFoldersCanHaveChildren,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCreatableOnlyByParticipants]:
    ErrorType.ResourceCreatableOnlyByParticipants,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceNotMovableToTargetFolder]:
    ErrorType.ResourceNotMovableToTargetFolder,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceNonUserCreatedFolderNotChangeable]:
    ErrorType.ResourceNonUserCreatedFolderNotChangeable,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceLabelAlreadyAssigned]:
    ErrorType.ResourceLabelAlreadyAssigned,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceFoldersCannotHaveLabels]:
    ErrorType.ResourceFoldersCannotHaveLabels,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceDeletedLabelsUnchangeable]:
    ErrorType.ResourceDeletedLabelsUnchangeable,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceLabelsLimitReached]:
    ErrorType.ResourceLabelsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsResourceCommentsLimitReached]:
    ErrorType.ResourceCommentsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceNotFound]: ErrorType.SpaceNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceExistsWithName]: ErrorType.SpaceExistsWithName,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceAlreadyLocked]: ErrorType.SpaceAlreadyLocked,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceAlreadyUnlocked]: ErrorType.SpaceAlreadyUnlocked,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceAlreadyDiscoverable]:
    ErrorType.SpaceAlreadyDiscoverable,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceAlreadyHidden]: ErrorType.SpaceAlreadyHidden,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpacePasswordsMatch]: ErrorType.SpacePasswordsMatch,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceCandidatePasswordTooWeak]:
    ErrorType.SpaceCandidatePasswordInvalid,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceCandidatePasswordTooLong]:
    ErrorType.SpaceCandidatePasswordTooLong,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceCandidatePasswordInvalid]:
    ErrorType.SpaceCandidatePasswordInvalid,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceAdvisorPasswordTooWeak]:
    ErrorType.SpaceAdvisorPasswordTooWeak,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceAdvisorPasswordTooLong]:
    ErrorType.SpaceAdvisorPasswordTooLong,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceAdvisorPasswordInvalid]:
    ErrorType.SpaceAdvisorPasswordInvalid,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceTaskProposalsNotAllowedInSpace]:
    ErrorType.TaskProposalsNotAllowedInSpace,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceAnnouncementsLimitReached]:
    ErrorType.SpaceAnnouncementsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceLabelsLimitReached]: ErrorType.SpaceLabelsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMembersLimitReached]:
    ErrorType.SpaceMembersLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceFaqsLimitReached]: ErrorType.SpaceFaqsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceTasksLimitReached]: ErrorType.SpaceTasksLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceTeamsLimitReached]: ErrorType.SpaceTeamsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceAssignmentsLimitReached]:
    ErrorType.SpaceAssignmentsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberNotFound]: ErrorType.SpaceMemberNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberExistsWithUser]:
    ErrorType.SpaceMemberExistsWithUser,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberAlreadyLeft]: ErrorType.SpaceMemberAlreadyLeft,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberHasNotLeft]: ErrorType.SpaceMemberHasNotLeft,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberActiveCannotLeave]:
    ErrorType.SpaceMemberActiveCannotLeave,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberNotCreatableInLockedSpace]:
    ErrorType.SpaceMemberNotCreatableInLockedSpace,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberSpacePasswordInvalid]:
    ErrorType.SpaceMemberSpacePasswordInvalid,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberSpaceRoleInvalid]:
    ErrorType.SpaceMemberSpaceRoleInvalid,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberOnlyAdvisorsCanAdvise]:
    ErrorType.SpaceMemberOnlyAdvisorsCanAdvise,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberActiveAdvisoriesLimitTooLow]:
    ErrorType.SpaceMemberActiveAdvisoriesLimitTooLow,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberActiveAdvisoriesLimitReached]:
    ErrorType.SpaceMemberActiveAdvisoriesLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsSpaceMemberOrganizerCannotLeave]:
    ErrorType.SpaceMemberOrganizerCannotLeave,
  [ProblemTypeDto.HttpsExampleOrgErrorsTasksNotFound]: ErrorType.TasksNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsTaskExistsWithTitle]: ErrorType.TaskExistsWithTitle,
  [ProblemTypeDto.HttpsExampleOrgErrorsTaskAlreadyDrafted]: ErrorType.TaskAlreadyDrafted,
  [ProblemTypeDto.HttpsExampleOrgErrorsTaskAlreadyUndrafted]: ErrorType.TaskAlreadyUndrafted,
  [ProblemTypeDto.HttpsExampleOrgErrorsTaskAlreadyAssigned]: ErrorType.TaskAlreadyAssigned,
  [ProblemTypeDto.HttpsExampleOrgErrorsTaskAssignedTitleNotChangeable]:
    ErrorType.TaskAssignedTitleNotChangeable,
  [ProblemTypeDto.HttpsExampleOrgErrorsTaskAssignedStatementNotChangeable]:
    ErrorType.TaskAssignedStatementNotChangeable,
  [ProblemTypeDto.HttpsExampleOrgErrorsTaskAssignedDraftedStatusNotChangeable]:
    ErrorType.TaskAssignedDraftedStatusNotChangeable,
  [ProblemTypeDto.HttpsExampleOrgErrorsTaskUndraftedCreatableOnlyByOrganizer]:
    ErrorType.TaskUndraftedCreatableOnlyByOrganizer,
  [ProblemTypeDto.HttpsExampleOrgErrorsTaskLabelAlreadyAssigned]:
    ErrorType.TaskLabelAlreadyAssigned,
  [ProblemTypeDto.HttpsExampleOrgErrorsTaskLabelsLimitReached]: ErrorType.TaskLabelsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamNotFound]: ErrorType.TeamNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamAlreadyVerified]: ErrorType.TeamAlreadyVerified,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamAlreadyDiscoverable]: ErrorType.TeamAlreadyDiscoverable,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamAlreadyHidden]: ErrorType.TeamAlreadyHidden,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamAlreadyAssigned]: ErrorType.TeamAlreadyAssigned,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamUnverifiedNotAssignable]:
    ErrorType.TeamUnverifiedNotAssignable,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamNotCreatableInLockedSpace]:
    ErrorType.TeamNotCreatableInLockedSpace,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamCreatorSpaceRoleNotAllowed]:
    ErrorType.TeamCreatorSpaceRoleNotAllowed,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamNotUnverifiable]: ErrorType.TeamNotUnverifiable,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamMembersLimitReached]: ErrorType.TeamMembersLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamMemberNotFound]: ErrorType.TeamMemberNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamMemberExists]: ErrorType.TeamMemberExists,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamMemberSpaceRoleMustBeCandidate]:
    ErrorType.TeamMemberSpaceRoleMustBeCandidate,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamMemberPublishingConsentAlreadyGiven]:
    ErrorType.TeamMemberPublishingConsentAlreadyGiven,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamMemberPublishingConsentAlreadyWithheld]:
    ErrorType.TeamMemberPublishingConsentAlreadyWithheld,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamMemberVerifiedTeamNotLeavable]:
    ErrorType.TeamMemberVerifiedTeamNotLeavable,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamMemberVerifiedNotJoinable]:
    ErrorType.TeamMemberVerifiedNotJoinable,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamMemberLeaderCannotLeave]:
    ErrorType.TeamMemberLeaderCannotLeave,
  [ProblemTypeDto.HttpsExampleOrgErrorsTeamMemberCandidateTeamMembershipsLimitReached]:
    ErrorType.TeamMemberCandidateTeamMembershipsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicNotFound]: ErrorType.TopicNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicExistsWithTitle]: ErrorType.TopicExistsWithTitle,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicAlreadyLocked]: ErrorType.TopicAlreadyLocked,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicAlreadyUnlocked]: ErrorType.TopicAlreadyUnlocked,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicNotCreatableInArchivedAssignment]:
    ErrorType.TopicNotCreatableInArchivedAssignment,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicLockedTitleNotChangeable]:
    ErrorType.TopicLockedTitleNotChangeable,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicLockedBodyNotChangeable]:
    ErrorType.TopicLockedBodyNotChangeable,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicCreatableOnlyByParticipants]:
    ErrorType.TopicCreatableOnlyByParticipants,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicMessagesLimitReached]:
    ErrorType.TopicMessagesLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicLabelAlreadyAssigned]:
    ErrorType.TopicLabelAlreadyAssigned,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicLabelsLimitReached]: ErrorType.TopicLabelsLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicMessageNotFound]: ErrorType.TopicMessageNotFound,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicMessageNotDeletableInArchivedAssignment]:
    ErrorType.TopicMessageNotDeletableInArchivedAssignment,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicMessageNotCreatableInLockedTopic]:
    ErrorType.TopicMessageNotCreatableInLockedTopic,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicMessageCreatableOnlyByParticipants]:
    ErrorType.TopicMessageCreatableOnlyByParticipants,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicMessageDepthLimitReached]:
    ErrorType.TopicMessageDepthLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicMessageRepliesLimitReached]:
    ErrorType.TopicMessageRepliesLimitReached,
  [ProblemTypeDto.HttpsExampleOrgErrorsTopicMessageTextNotChangeableInLockedTopic]:
    ErrorType.TopicMessageTextNotChangeableInLockedTopic,
  [ProblemTypeDto.HttpsExampleOrgErrorsUserNotFound]: ErrorType.UserNotFound,
} as const;
