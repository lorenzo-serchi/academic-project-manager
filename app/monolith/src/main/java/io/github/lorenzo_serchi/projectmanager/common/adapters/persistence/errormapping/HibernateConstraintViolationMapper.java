/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.errormapping;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationException;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.project.ProjectException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicException;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;

// FIXME [portability] This relies on the fact that PostgreSQL reports the name of the constraint
//  associated with the error (see: https://www.postgresql.org/docs/18/errcodes-appendix.html), and
//  that Hibernate maps it to org.hibernate.exception.ConstraintViolationException
@Dependent
public class HibernateConstraintViolationMapper {

  @Nonnull
  RuntimeException toApplicationException(@Nonnull ConstraintViolationException cve) {
    if (cve.getKind() == ConstraintKind.UNIQUE) {
      final String constraintName = cve.getConstraintName();
      if (constraintName != null) {
        return toDomainException(UniqueConstraintType.fromString(constraintName));
      } else {
        return ApplicationException.ofConflict(cve);
      }
    } else {
      return ApplicationException.ofPersistence(cve);
    }
  }

  // TODO [feature] there should be a way to parse the value that caused the violation in order to
  //  pass it to the DomainException for a more complete error message (e.g., the name of the space
  //  that already exists)
  private @Nonnull DomainException toDomainException(@Nonnull UniqueConstraintType type) {
    return switch (type) {
      case ASSIGNMENT_PROGRESS_REVIEW_REQUEST_REVIEWED_AT_ASSIGNMENT_ID,
          TASK_ASSIGNMENT_REQUEST_REVIEWED_AT_TEAM_ID_TASK_ID,
          TEAM_JOIN_REQUEST_REVIEWED_AT_REQUESTER_ID_TEAM_ID,
          TEAM_VERIFICATION_REQUEST_REVIEWED_AT_TEAM_ID ->
          RequestException.ofPendingRequestAlreadyExists();
      case FAQ_QUESTION_SPACE_ID -> FaqException.ofQuestionAlreadyExistsInSpace();
      case LABEL_NAME_SPACE_ID_TOMBSTONED_AT -> LabelException.ofLabelWithNameAlreadyExists();
      case PROJECT_TITLE_CREATOR_ID -> ProjectException.ofProjectWithNameAlreadyExists();
      case RESOURCE_NAME_PARENT_FOLDER_ID -> ResourceException.ofResourceWithNameAlreadyExists();
      case SPACE_MEMBER_USER_ID_SPACE_ID -> SpaceMemberException.ofUserAlreadyJoined();
      case SPACE_NAME -> SpaceException.ofExistsWithName();
      case SPACE_STATISTIC_SPACE_ID_TYPE -> SpaceStatisticException.ofExistsWithType();
      case TASK_TITLE_SPACE_ID -> TaskException.ofTaskWithTitleAlreadyExists();
      case TEAM_MEMBER_SPACE_MEMBER_ID_TEAM_ID -> TeamMemberException.ofAlreadyExists();
      case TOPIC_LABEL_ASSIGNMENT_TOPIC_ID_LABEL_ID -> TopicException.ofLabelAlreadyAssigned();
      case TASK_LABEL_ASSIGNMENT_TASK_ID_LABEL_ID -> TaskException.ofLabelAlreadyAssigned();
      case FAQ_LABEL_ASSIGNMENT_FAQ_ID_LABEL_ID -> FaqException.ofLabelAlreadyAssigned();
      case RESOURCE_LABEL_ASSIGNMENT_RESOURCE_ID_LABEL_ID ->
          ResourceException.ofLabelAlreadyAssigned();
      case UQ_ASSIGNMENT_ADVISORY_ASSIGNMENT_ID_ADVISOR_ID ->
          AssignmentException.ofAdvisorAlreadyAdded();
      case TOPIC_TITLE_ASSIGNMENT_ID -> TopicException.ofTopicWithTitleAlreadyExists();
      case INBOX_SUBSCRIPTION_INBOX_ID_TYPE -> InboxException.ofSubscriptionWithTypeExists();
      case INBOX_ENTRY_INBOX_ID_UPDATE_ID -> InboxException.ofUpdateAlreadyExistsInInbox();
      case ASSIGNMENT_TEAM_ID -> TeamException.ofAlreadyAssigned();
      case ASSIGNMENT_TASK_ID -> TaskException.ofAlreadyAssigned();
    };
  }
}
