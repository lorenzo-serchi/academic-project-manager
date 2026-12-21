/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.errormappers;

import io.quarkiverse.httpproblem.HttpProblem;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.ProblemTypeDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.i18n.LocalizationService;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.Problem.BadRequestProblem;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.Problem.ConflictProblem;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.Problem.ForbiddenProblem;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.Problem.InternalProblem;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.Problem.NotFoundProblem;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.Problem.UnauthorizedProblem;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementException.AnnouncementError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException.AssignmentError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewException.AssignmentProgressReviewError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqException.FaqError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxException.InboxError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException.LabelError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.project.ProjectException.ProjectError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestException.RequestError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException.ResourceError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentException.ResourceCommentError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException.SpaceError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException.SpaceMemberError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException.TaskError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException.TeamError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberException.TeamMemberError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicException.TopicError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageException.TopicMessageError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserException.UserError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// FIXME [portability] this uses a Quarkus specific extension.
//  (see: https://quarkus.io/extensions/io.quarkiverse.httpproblem/quarkus-http-problem/)

/** Mapper for converting domain errors to RFC 9457 compatible {@code problem details}. */
@RequestScoped
public class DefaultHttpProblemMapper implements HttpProblemMapper {

  private static final Logger log = LoggerFactory.getLogger(DefaultHttpProblemMapper.class);
  private static final Set<DomainError> NOT_FOUND_ERRORS;
  private static final Set<DomainError> CONFLICT_ERRORS;

  /**
   * Map that associates each {@link DomainError} to its corresponding {@link ProblemTypeDto}.
   *
   * <p>Not including a Domain Error here will hide it to the client.
   *
   * @see <a href="https://www.rfc-editor.org/rfc/rfc9457.html">RFC 9457</a>
   */
  private static final Map<DomainError, ProblemTypeDto> BY_DOMAIN_ERROR;

  static {
    // set Domain Errors mapped to 404
    NOT_FOUND_ERRORS =
        Set.of(
            AnnouncementError.NOT_FOUND,
            AssignmentError.NOT_FOUND,
            AssignmentProgressReviewError.NOT_FOUND,
            FaqError.NOT_FOUND,
            InboxError.NOT_FOUND,
            InboxError.ENTRY_NOT_FOUND,
            LabelError.NOT_FOUND,
            RequestError.NOT_FOUND,
            ResourceCommentError.NOT_FOUND,
            ResourceError.NOT_FOUND,
            SpaceError.NOT_FOUND,
            SpaceMemberError.NOT_FOUND,
            SpaceMemberError.NOT_FOUND_FOR_USER,
            SpaceMemberError.NOT_FOUND_NO_KEY,
            TaskError.NOT_FOUND,
            TeamError.NOT_FOUND,
            TeamError.NOT_FOUND_NO_KEY,
            TeamMemberError.NOT_FOUND,
            TopicError.NOT_FOUND,
            TopicMessageError.NOT_FOUND,
            UserError.NOT_FOUND);

    // set Domain Errors mapped to 409
    CONFLICT_ERRORS =
        Set.of(
            FaqError.EXISTS_WITH_QUESTION,
            InboxError.ENTRY_EXISTS_WITH_UPDATE,
            LabelError.EXISTS_WITH_NAME,
            ProjectError.EXISTS_WITH_NAME,
            RequestError.EXISTS_WITH_PENDING_STATUS,
            ResourceError.EXISTS_WITH_NAME,
            SpaceError.EXISTS_WITH_NAME,
            SpaceMemberError.EXISTS_WITH_USER,
            TaskError.EXISTS_WITH_TITLE,
            TeamMemberError.EXISTS,
            TopicError.EXISTS_WITH_TITLE);

    // set Domain Errors that are visible to the client...
    Map<DomainError, ProblemTypeDto> m = new HashMap<>(256);
    // ... announcement errors
    m.put(AnnouncementError.NOT_FOUND, ProblemTypeDto.ANNOUNCEMENT_NOT_FOUND);
    // ... assignment errors
    m.put(AssignmentError.NOT_FOUND, ProblemTypeDto.ASSIGNMENT_NOT_FOUND);
    m.put(AssignmentError.ALREADY_PUBLISHED, ProblemTypeDto.ASSIGNMENT_ALREADY_PUBLISHED);
    m.put(AssignmentError.ALREADY_ARCHIVED, ProblemTypeDto.ASSIGNMENT_ALREADY_ARCHIVED);
    m.put(AssignmentError.ACTIVE_NOT_PUBLISHABLE, ProblemTypeDto.ACTIVE_ASSIGNMENT_NOT_PUBLISHABLE);
    m.put(
        AssignmentError.ARCHIVED_PROGRESS_NOT_CHANGEABLE,
        ProblemTypeDto.PROGRESS_NOT_CHANGEABLE_FOR_ARCHIVED_ASSIGNMENT);
    m.put(
        AssignmentError.ARCHIVED_ADVISORS_NOT_CHANGEABLE,
        ProblemTypeDto.ADVISORS_NOT_CHANGEABLE_FOR_ARCHIVED_ASSIGNMENT);
    m.put(
        AssignmentError.ADVISOR_ALREADY_ADVISING,
        ProblemTypeDto.ADVISOR_ALREADY_ADVISING_ASSIGNMENT);
    m.put(AssignmentError.ADVISORS_LIMIT_REACHED, ProblemTypeDto.ASSIGNMENT_ADVISORS_LIMIT_REACHED);
    // ... assignment progress review errors
    m.put(AssignmentProgressReviewError.NOT_FOUND, ProblemTypeDto.PROGRESS_REVIEW_NOT_FOUND);
    m.put(
        AssignmentProgressReviewError.NOT_CREATABLE_FOR_ARCHIVED_ASSIGNMENT,
        ProblemTypeDto.PROGRESS_REVIEW_NOT_CREATABLE_FOR_ARCHIVED_ASSIGNMENT);
    // ... FAQ errors
    m.put(FaqError.NOT_FOUND, ProblemTypeDto.FAQ_NOT_FOUND);
    m.put(FaqError.EXISTS_WITH_QUESTION, ProblemTypeDto.FAQ_EXISTS_WITH_QUESTION);
    m.put(FaqError.ALREADY_DRAFTED, ProblemTypeDto.FAQ_ALREADY_DRAFTED);
    m.put(FaqError.ALREADY_NOT_DRAFTED, ProblemTypeDto.FAQ_ALREADY_NOT_DRAFTED);
    m.put(FaqError.LABEL_ALREADY_ASSIGNED, ProblemTypeDto.FAQ_LABEL_ALREADY_ASSIGNED);
    m.put(FaqError.LABELS_LIMIT_REACHED, ProblemTypeDto.FAQ_LABELS_LIMIT_REACHED);
    // ... inbox errors
    m.put(InboxError.NOT_FOUND, ProblemTypeDto.INBOX_NOT_FOUND);
    m.put(InboxError.ENTRY_NOT_FOUND, ProblemTypeDto.INBOX_ENTRY_NOT_FOUND);
    m.put(InboxError.ENTRY_ALREADY_SEEN, ProblemTypeDto.INBOX_ENTRY_ALREADY_SEEN);
    // ... label errors
    m.put(LabelError.NOT_FOUND, ProblemTypeDto.LABEL_NOT_FOUND);
    m.put(LabelError.EXISTS_WITH_NAME, ProblemTypeDto.LABEL_EXISTS_WITH_NAME);
    m.put(LabelError.COLOR_INVALID_FORMAT, ProblemTypeDto.LABEL_COLOR_INVALID_FORMAT);
    m.put(LabelError.CHILDREN_LIMIT_REACHED, ProblemTypeDto.LABEL_CHILDREN_LIMIT_REACHED);
    m.put(LabelError.DEPTH_LIMIT_REACHED, ProblemTypeDto.LABEL_DEPTH_LIMIT_REACHED);
    // ... project errors
    m.put(ProjectError.EXISTS_WITH_NAME, ProblemTypeDto.PROJECT_EXISTS_WITH_NAME);
    // ... request errors
    m.put(RequestError.NOT_FOUND, ProblemTypeDto.REQUEST_NOT_FOUND);
    m.put(RequestError.EXISTS_WITH_PENDING_STATUS, ProblemTypeDto.PENDING_REQUEST_EXISTS);
    m.put(RequestError.ALREADY_REVIEWED, ProblemTypeDto.REQUEST_ALREADY_REVIEWED);
    m.put(RequestError.ALREADY_ACCEPTED, ProblemTypeDto.REQUEST_ALREADY_ACCEPTED);
    m.put(RequestError.ALREADY_DENIED, ProblemTypeDto.REQUEST_ALREADY_DENIED);
    m.put(
        RequestError.SPACE_MEMBER_LEADS_NO_VERIFIED_AND_UNASSIGNED_TEAM_IN_SPACE,
        ProblemTypeDto.ASSIGNMENT_REQUESTABLE_ONLY_BY_LEADER_OF_VERIFIED_AND_UNASSIGNED_TEAM);
    m.put(
        RequestError.VERIFICATION_REQUESTABLE_ONLY_BY_LEADER,
        ProblemTypeDto.TEAM_VERIFICATION_REQUESTABLE_ONLY_BY_LEADER);
    m.put(
        RequestError.PROGRESS_REVIEW_REQUESTABLE_ONLY_BY_LEADER_OR_ADVISORS,
        ProblemTypeDto.ASSIGNMENT_PROGRESS_REVIEW_REQUESTABLE_ONLY_BY_LEADER_OR_ADVISORS);
    m.put(RequestError.REVIEWABLE_ONLY_ORGANIZER, ProblemTypeDto.REVIEWABLE_ONLY_BY_ORGANIZER);
    m.put(RequestError.REVIEWABLE_ONLY_TEAM_LEADER, ProblemTypeDto.REVIEWABLE_ONLY_BY_TEAM_LEADER);
    m.put(
        RequestError.TASK_ASSIGNMENT_REQUESTABLE_ONLY_BY_LEADER,
        ProblemTypeDto.TASK_ASSIGNMENT_REQUESTABLE_ONLY_BY_LEADER);
    // ... resource comment errors
    m.put(ResourceCommentError.NOT_FOUND, ProblemTypeDto.RESOURCE_COMMENT_NOT_FOUND);
    m.put(
        ResourceCommentError.CREATOR_ONLY_PARTICIPANT,
        ProblemTypeDto.RESOURCE_COMMENT_CREATABLE_ONLY_BY_PARTICIPANTS);
    m.put(
        ResourceCommentError.NOT_CREATABLE_ON_FOLDERS,
        ProblemTypeDto.RESOURCE_COMMENT_NOT_CREATABLE_ON_FOLDERS);
    m.put(
        ResourceCommentError.NOT_CREATABLE_ON_DELETED_RESOURCE,
        ProblemTypeDto.RESOURCE_COMMENT_NOT_CREATABLE_ON_DELETED_RESOURCE);
    m.put(
        ResourceCommentError.NOT_CREATABLE_ON_ARCHIVED_RESOURCE,
        ProblemTypeDto.RESOURCE_COMMENT_NOT_CREATABLE_ON_ARCHIVED_RESOURCE);
    m.put(
        ResourceCommentError.NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT,
        ProblemTypeDto.RESOURCE_COMMENT_NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT);
    m.put(
        ResourceCommentError.NOT_CHANGEABLE_ON_DELETED_RESOURCE,
        ProblemTypeDto.RESOURCE_COMMENT_NOT_CHANGEABLE_ON_DELETED_RESOURCE);
    m.put(
        ResourceCommentError.NOT_CHANGEABLE_ON_ARCHIVED_RESOURCE,
        ProblemTypeDto.RESOURCE_COMMENT_NOT_CHANGEABLE_ON_ARCHIVED_RESOURCE);
    m.put(
        ResourceCommentError.NOT_TOMBSTONEABLE_ON_ARCHIVED_RESOURCE,
        ProblemTypeDto.RESOURCE_COMMENT_NOT_DELETABLE_ON_ARCHIVED_RESOURCE);
    m.put(
        ResourceCommentError.NOT_CHANGEABLE_IN_ARCHIVED_ASSIGNMENT,
        ProblemTypeDto.RESOURCE_COMMENT_NOT_CHANGEABLE_IN_ARCHIVED_ASSIGNMENT);
    // ... resource errors
    m.put(ResourceError.NOT_FOUND, ProblemTypeDto.RESOURCE_NOT_FOUND);
    m.put(ResourceError.EXISTS_WITH_NAME, ProblemTypeDto.RESOURCE_EXISTS_WITH_NAME);
    m.put(ResourceError.ALREADY_ARCHIVED, ProblemTypeDto.RESOURCE_ALREADY_ARCHIVED);
    m.put(ResourceError.ALREADY_DELETED, ProblemTypeDto.RESOURCE_ALREADY_DELETED);
    m.put(
        ResourceError.NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT,
        ProblemTypeDto.RESOURCE_NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT);
    m.put(ResourceError.CHILDREN_LIMIT_REACHED, ProblemTypeDto.RESOURCE_CHILDREN_LIMIT_REACHED);
    m.put(ResourceError.DEPTH_LIMIT_REACHED, ProblemTypeDto.RESOURCE_DEPTH_LIMIT_REACHED);
    m.put(
        ResourceError.NOT_CREATABLE_IN_TARGET_FOLDER,
        ProblemTypeDto.RESOURCE_NOT_CREATABLE_IN_TARGET_FOLDER);
    m.put(ResourceError.FOREST_NOT_SUPPORTED, ProblemTypeDto.RESOURCE_ROOT_NOT_CREATABLE);
    m.put(ResourceError.FILES_MUST_HAVE_DATA, ProblemTypeDto.FILES_MUST_HAVE_DATA);
    m.put(ResourceError.FOLDERS_CANNOT_HAVE_DATA, ProblemTypeDto.FOLDERS_CANNOT_HAVE_DATA);
    m.put(ResourceError.INVALID_RESOURCE_NAME, ProblemTypeDto.INVALID_RESOURCE_NAME);
    m.put(ResourceError.BLANK_NAME_ONLY_ROOT, ProblemTypeDto.INVALID_RESOURCE_NAME);
    m.put(ResourceError.CHILDREN_ONLY_FOR_FOLDERS, ProblemTypeDto.ONLY_FOLDERS_CAN_HAVE_CHILDREN);
    m.put(
        ResourceError.CREATOR_ONLY_PARTICIPANT,
        ProblemTypeDto.RESOURCE_CREATABLE_ONLY_BY_PARTICIPANTS);
    m.put(
        ResourceError.NOT_MOVABLE_TO_FOLDER, ProblemTypeDto.RESOURCE_NOT_MOVABLE_TO_TARGET_FOLDER);
    m.put(
        ResourceError.NON_USER_CREATED_FOLDER_NOT_ARCHIVABLE,
        ProblemTypeDto.NON_USER_CREATED_FOLDER_NOT_CHANGEABLE);
    m.put(
        ResourceError.NON_USER_CREATED_FOLDER_NOT_DELETABLE,
        ProblemTypeDto.NON_USER_CREATED_FOLDER_NOT_CHANGEABLE);
    m.put(
        ResourceError.NON_USER_CREATED_FOLDER_NOT_MOVABLE,
        ProblemTypeDto.NON_USER_CREATED_FOLDER_NOT_CHANGEABLE);
    m.put(
        ResourceError.NON_USER_CREATED_FOLDER_NOT_RENAMEABLE,
        ProblemTypeDto.NON_USER_CREATED_FOLDER_NOT_CHANGEABLE);
    m.put(ResourceError.LABEL_ALREADY_ASSIGNED, ProblemTypeDto.RESOURCE_LABEL_ALREADY_ASSIGNED);
    m.put(ResourceError.FOLDERS_CANNOT_HAVE_LABELS, ProblemTypeDto.FOLDERS_CANNOT_HAVE_LABELS);
    m.put(
        ResourceError.DELETED_LABELS_UNCHANGEABLE,
        ProblemTypeDto.LABELS_NOT_CHANGEABLE_ON_DELETED_RESOURCE);
    m.put(ResourceError.LABELS_LIMIT_REACHED, ProblemTypeDto.RESOURCE_LABELS_LIMIT_REACHED);
    m.put(
        ResourceError.COMMENTS_LIMIT_REACHED,
        ProblemTypeDto.RESOURCE_COMMENTS_LABELS_LIMIT_REACHED);
    // ... spaces
    m.put(SpaceError.NOT_FOUND, ProblemTypeDto.SPACE_NOT_FOUND);
    m.put(SpaceError.EXISTS_WITH_NAME, ProblemTypeDto.SPACE_EXISTS_WITH_NAME);
    m.put(SpaceError.ALREADY_LOCKED, ProblemTypeDto.SPACE_ALREADY_LOCKED);
    m.put(SpaceError.ALREADY_UNLOCKED, ProblemTypeDto.SPACE_ALREADY_UNLOCKED);
    m.put(SpaceError.ALREADY_DISCOVERABLE, ProblemTypeDto.SPACE_ALREADY_DISCOVERABLE);
    m.put(SpaceError.ALREADY_HIDDEN, ProblemTypeDto.SPACE_ALREADY_HIDDEN);
    m.put(SpaceError.PASSWORDS_MATCH, ProblemTypeDto.SPACE_PASSWORDS_MATCH);
    m.put(SpaceError.CANDIDATE_PASSWORD_TOO_WEAK, ProblemTypeDto.CANDIDATE_PASSWORD_TOO_WEAK);
    m.put(SpaceError.CANDIDATE_PASSWORD_TOO_LONG, ProblemTypeDto.CANDIDATE_PASSWORD_TOO_LONG);
    m.put(SpaceError.INVALID_CANDIDATE_PASSWORD, ProblemTypeDto.INVALID_CANDIDATE_PASSWORD);
    m.put(SpaceError.ADVISOR_PASSWORD_TOO_WEAK, ProblemTypeDto.ADVISOR_PASSWORD_TOO_WEAK);
    m.put(SpaceError.ADVISOR_PASSWORD_TOO_LONG, ProblemTypeDto.ADVISOR_PASSWORD_TOO_LONG);
    m.put(SpaceError.INVALID_ADVISOR_PASSWORD, ProblemTypeDto.INVALID_ADVISOR_PASSWORD);
    m.put(
        SpaceError.TASK_PROPOSALS_NOT_ALLOWED_IN_SPACE,
        ProblemTypeDto.TASK_PROPOSALS_NOT_ALLOWED_IN_SPACE);
    m.put(SpaceError.ANNOUNCEMENTS_LIMIT_REACHED, ProblemTypeDto.SPACE_ANNOUNCEMENTS_LIMIT_REACHED);
    m.put(SpaceError.LABELS_LIMIT_REACHED, ProblemTypeDto.SPACE_LABELS_LIMIT_REACHED);
    m.put(SpaceError.MEMBERS_LIMIT_REACHED, ProblemTypeDto.SPACE_MEMBERS_LIMIT_REACHED);
    m.put(SpaceError.FAQS_LIMIT_REACHED, ProblemTypeDto.SPACE_FAQS_LIMIT_REACHED);
    m.put(SpaceError.TASKS_LIMIT_REACHED, ProblemTypeDto.SPACE_TASKS_LIMIT_REACHED);
    m.put(SpaceError.TEAMS_LIMIT_REACHED, ProblemTypeDto.SPACE_TEAMS_LIMIT_REACHED);
    m.put(SpaceError.ASSIGNMENTS_LIMIT_REACHED, ProblemTypeDto.SPACE_ASSIGNMENTS_LIMIT_REACHED);
    // ... space members
    m.put(SpaceMemberError.NOT_FOUND, ProblemTypeDto.SPACE_MEMBER_NOT_FOUND);
    m.put(SpaceMemberError.NOT_FOUND_FOR_USER, ProblemTypeDto.SPACE_MEMBER_NOT_FOUND);
    m.put(SpaceMemberError.NOT_FOUND_NO_KEY, ProblemTypeDto.SPACE_MEMBER_NOT_FOUND);
    m.put(SpaceMemberError.EXISTS_WITH_USER, ProblemTypeDto.SPACE_MEMBER_EXISTS_WITH_USER);
    m.put(SpaceMemberError.ALREADY_LEFT, ProblemTypeDto.SPACE_MEMBER_ALREADY_LEFT);
    m.put(SpaceMemberError.HAS_NOT_LEFT, ProblemTypeDto.SPACE_MEMBER_HAS_NOT_LEFT);
    m.put(SpaceMemberError.ACTIVE_CANNOT_LEAVE, ProblemTypeDto.ACTIVE_SPACE_MEMBER_CANNOT_LEAVE);
    m.put(
        SpaceMemberError.NOT_CREATABLE_IN_LOCKED_SPACE,
        ProblemTypeDto.SPACE_MEMBER_NOT_CREATABLE_IN_LOCKED_SPACE);
    m.put(
        SpaceMemberError.NOT_CREATABLE_PASSWORD_INVALID,
        ProblemTypeDto.SPACE_MEMBER_PASSWORD_INVALID);
    m.put(SpaceMemberError.NOT_CREATABLE_INVALID_ROLE, ProblemTypeDto.SPACE_MEMBER_ROLE_INVALID);
    m.put(SpaceMemberError.ONLY_ADVISORS_CAN_ADVISE, ProblemTypeDto.ONLY_ADVISORS_CAN_ADVISE);
    m.put(
        SpaceMemberError.ACTIVE_ADVISORIES_LIMIT_TOO_LOW,
        ProblemTypeDto.ACTIVE_ADVISORIES_LIMIT_TOO_LOW);
    m.put(
        SpaceMemberError.ACTIVE_ADVISORIES_LIMIT_REACHED,
        ProblemTypeDto.ACTIVE_ADVISORIES_LIMIT_REACHED);
    m.put(
        SpaceMemberError.ACTIVE_ADVISORIES_LIMIT_REACHED_NO_VALUE,
        ProblemTypeDto.ACTIVE_ADVISORIES_LIMIT_REACHED);
    m.put(SpaceMemberError.ORGANIZER_CANNOT_LEAVE, ProblemTypeDto.SPACE_ORGANIZER_CANNOT_LEAVE);
    // ... tasks
    m.put(TaskError.NOT_FOUND, ProblemTypeDto.TASK_NOT_FOUND);
    m.put(TaskError.EXISTS_WITH_TITLE, ProblemTypeDto.TASK_EXISTS_WITH_TITLE);
    m.put(TaskError.ALREADY_DRAFTED, ProblemTypeDto.TASK_ALREADY_DRAFTED);
    m.put(TaskError.ALREADY_UNDRAFTED, ProblemTypeDto.TASK_ALREADY_UNDRAFTED);
    m.put(TaskError.ALREADY_ASSIGNED, ProblemTypeDto.TASK_ALREADY_ASSIGNED);
    m.put(
        TaskError.ASSIGNED_TITLE_NOT_CHANGEABLE,
        ProblemTypeDto.TITLE_NOT_CHANGEABLE_FOR_ASSIGNED_TASK);
    m.put(
        TaskError.ASSIGNED_STATEMENT_NOT_CHANGEABLE,
        ProblemTypeDto.STATEMENT_NOT_CHANGEABLE_FOR_ASSIGNED_TASK);
    m.put(
        TaskError.ASSIGNED_DRAFTED_STATUS_NOT_CHANGEABLE,
        ProblemTypeDto.DRAFTED_STATUS_NOT_CHANGEABLE_FOR_ASSIGNED_TASK);
    m.put(
        TaskError.NON_DRAFTED_CREATABLE_ONLY_BY_ORGANIZER,
        ProblemTypeDto.UNDRAFTED_TASK_CREATABLE_ONLY_BY_ORGANIZER);
    m.put(TaskError.LABEL_ALREADY_ASSIGNED, ProblemTypeDto.TASK_LABEL_ALREADY_ASSIGNED);
    m.put(TaskError.LABELS_LIMIT_REACHED, ProblemTypeDto.TASK_LABELS_LIMIT_REACHED);
    // ... teams
    m.put(TeamError.NOT_FOUND, ProblemTypeDto.TEAM_NOT_FOUND);
    m.put(TeamError.NOT_FOUND_NO_KEY, ProblemTypeDto.TEAM_NOT_FOUND);
    m.put(TeamError.ALREADY_VERIFIED, ProblemTypeDto.TEAM_ALREADY_VERIFIED);
    m.put(TeamError.ALREADY_DISCOVERABLE, ProblemTypeDto.TEAM_ALREADY_DISCOVERABLE);
    m.put(TeamError.ALREADY_HIDDEN, ProblemTypeDto.TEAM_ALREADY_HIDDEN);
    m.put(TeamError.ALREADY_ASSIGNED, ProblemTypeDto.TEAM_ALREADY_ASSIGNED);
    m.put(TeamError.UNVERIFIED_NOT_ASSIGNABLE, ProblemTypeDto.UNVERIFIED_TEAM_NOT_ASSIGNABLE);
    m.put(
        TeamError.NOT_CREATABLE_IN_LOCKED_SPACE, ProblemTypeDto.TEAM_NOT_CREATABLE_IN_LOCKED_SPACE);
    m.put(TeamError.CREATOR_SPACE_ROLE_NOT_ALLOWED, ProblemTypeDto.CREATOR_SPACE_ROLE_NOT_ALLOWED);
    m.put(TeamError.VERIFIED_NOT_UNVERIFIABLE, ProblemTypeDto.TEAM_NOT_UNVERIFIABLE);
    m.put(TeamError.MEMBERS_LIMIT_REACHED, ProblemTypeDto.TEAM_MEMBERS_LIMIT_REACHED);
    // ... team members
    m.put(TeamMemberError.NOT_FOUND, ProblemTypeDto.TEAM_MEMBER_NOT_FOUND);
    m.put(TeamMemberError.EXISTS, ProblemTypeDto.TEAM_MEMBER_EXISTS);
    m.put(
        TeamMemberError.SPACE_ROLE_ONLY_CANDIDATE,
        ProblemTypeDto.TEAM_MEMBER_SPACE_ROLE_MUST_BE_CANDIDATE);
    m.put(
        TeamMemberError.ALREADY_GIVEN_PUBLISHING_CONSENT,
        ProblemTypeDto.TEAM_MEMBER_HAS_ALREADY_GIVEN_PUBLISHING_CONSENT);
    m.put(
        TeamMemberError.ALREADY_WITHHELD_PUBLISHING_CONSENT,
        ProblemTypeDto.TEAM_MEMBER_HAS_ALREADY_WITHHELD_PUBLISHING_CONSENT);
    m.put(TeamMemberError.CANNOT_LEAVE_VERIFIED_TEAM, ProblemTypeDto.VERIFIED_TEAM_NOT_LEAVABLE);
    m.put(
        TeamMemberError.NOT_CREATABLE_IN_VERIFIED_TEAM, ProblemTypeDto.VERIFIED_TEAM_NOT_JOINABLE);
    m.put(TeamMemberError.LEADER_CANNOT_LEAVE, ProblemTypeDto.TEAM_LEADER_CANNOT_LEAVE);
    m.put(
        TeamMemberError.TEAM_MEMBERSHIPS_LIMIT_REACHED,
        ProblemTypeDto.CANDIDATE_TEAM_MEMBERSHIPS_LIMIT_REACHED);
    // ... topics
    m.put(TopicError.NOT_FOUND, ProblemTypeDto.TOPIC_NOT_FOUND);
    m.put(TopicError.EXISTS_WITH_TITLE, ProblemTypeDto.TOPIC_EXISTS_WITH_TITLE);
    m.put(TopicError.ALREADY_LOCKED, ProblemTypeDto.TOPIC_ALREADY_LOCKED);
    m.put(TopicError.ALREADY_UNLOCKED, ProblemTypeDto.TOPIC_ALREADY_UNLOCKED);
    m.put(
        TopicError.NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT,
        ProblemTypeDto.TOPIC_NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT);
    m.put(
        TopicError.LOCKED_TITLE_NOT_CHANGEABLE,
        ProblemTypeDto.TOPIC_TITLE_NOT_CHANGEABLE_IN_LOCKED_TOPIC);
    m.put(
        TopicError.LOCKED_BODY_NOT_CHANGEABLE,
        ProblemTypeDto.TOPIC_BODY_NOT_CHANGEABLE_FOR_LOCKED_TOPIC);
    m.put(
        TopicError.CREATABLE_ONLY_BY_PARTICIPANTS,
        ProblemTypeDto.TOPIC_CREATABLE_ONLY_BY_PARTICIPANTS);
    m.put(TopicError.MESSAGES_LIMIT_REACHED, ProblemTypeDto.TOPIC_MESSAGES_LIMIT_REACHED);
    m.put(TopicError.LABEL_ALREADY_ASSIGNED, ProblemTypeDto.TOPIC_LABEL_ALREADY_ASSIGNED);
    m.put(TopicError.LABELS_LIMIT_REACHED, ProblemTypeDto.TOPIC_LABELS_LIMIT_REACHED);
    // ... topic messages
    m.put(TopicMessageError.NOT_FOUND, ProblemTypeDto.TOPIC_MESSAGE_NOT_FOUND);
    m.put(
        TopicMessageError.NOT_TOMBSTONEABLE_IN_ARCHIVED_ASSIGNMENT,
        ProblemTypeDto.TOPIC_MESSAGE_NOT_DELETABLE_IN_ARCHIVED_ASSIGNMENT);
    m.put(
        TopicMessageError.NOT_CREATABLE_IN_LOCKED_TOPIC,
        ProblemTypeDto.TOPIC_MESSAGE_NOT_CREATABLE_IN_LOCKED_TOPIC);
    m.put(
        TopicMessageError.CREATABLE_ONLY_BY_PARTICIPANTS,
        ProblemTypeDto.TOPIC_MESSAGE_CREATABLE_ONLY_BY_PARTICIPANTS);
    m.put(TopicMessageError.DEPTH_LIMIT_REACHED, ProblemTypeDto.TOPIC_MESSAGE_DEPTH_LIMIT_REACHED);
    m.put(
        TopicMessageError.REPLIES_LIMIT_REACHED,
        ProblemTypeDto.TOPIC_MESSAGE_REPLIES_LIMIT_REACHED);
    m.put(
        TopicMessageError.TEXT_NOT_CHANGEABLE_IN_LOCKED_TOPIC,
        ProblemTypeDto.TOPIC_MESSAGE_TEXT_NOT_CHANGEABLE_IN_LOCKED_TOPIC);
    // ... users
    m.put(UserError.NOT_FOUND, ProblemTypeDto.USER_NOT_FOUND);
    BY_DOMAIN_ERROR = Map.copyOf(m);
  }

  private final LocalizationService localizationService;

  @Inject
  public DefaultHttpProblemMapper(LocalizationService localizationService) {
    this.localizationService = localizationService;
  }

  public @Nonnull HttpProblem toProblem(@Nonnull DomainException e) {
    final ProblemTypeDto problemTypeDto = BY_DOMAIN_ERROR.get(e.domainError());

    final String problemDetail;
    if (problemTypeDto != null) {
      problemDetail = localizationService.getLocalizedMessage(e.domainError().errorId(), e.args());
    } else {
      problemDetail = null;
      if (log.isDebugEnabled()) {
        log.warn(
            "Domain error with id '{}' is not mapped to a problem type.",
            e.domainError().errorId());
      }
    }

    if (NOT_FOUND_ERRORS.contains(e.domainError())) {
      return NotFoundProblem.of(
          problemDetail, problemTypeDto == null ? ProblemTypeDto.NOT_FOUND : problemTypeDto);
    }
    if (CONFLICT_ERRORS.contains(e.domainError())) {
      return ConflictProblem.of(
          problemDetail, problemTypeDto == null ? ProblemTypeDto.CONFLICT : problemTypeDto);
    } else {
      return ForbiddenProblem.of(
          problemDetail, problemTypeDto == null ? ProblemTypeDto.FORBIDDEN : problemTypeDto);
    }
  }

  @Override
  public @Nonnull HttpProblem toProblem(@Nonnull WebApplicationException e) {
    return switch (e) {
      case BadRequestException ignored ->
          BadRequestProblem.of(
              this.localizationService.getLocalizedMessage(BadRequestProblem.MESSAGE_ID));
      case NotFoundException ignored ->
          NotFoundProblem.of(
              this.localizationService.getLocalizedMessage(NotFoundProblem.MESSAGE_ID));
      case ForbiddenException ignored ->
          ForbiddenProblem.of(
              this.localizationService.getLocalizedMessage(ForbiddenProblem.MESSAGE_ID));
      case NotAuthorizedException ignored ->
          UnauthorizedProblem.of(
              this.localizationService.getLocalizedMessage(UnauthorizedProblem.MESSAGE_ID));
      default -> InternalProblem.of(InternalProblem.MESSAGE_ID);
    };
  }
}
