/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, input, output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SpaceRole } from '../../../../types/domain/space-member/space-role';
import { ButtonDirective } from 'primeng/button';
import { RelativeTimePipe } from '../../../pipes/relative-time.pipe';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { InboxEntry } from '../../../../types/domain/inbox-entry/inbox-entry';
import { UpdateType } from '../../../../types/domain/inbox-entry/update-type';
import { AssignmentCreatedPayload } from '../../../../types/domain/inbox-entry/payloads/assignment-created-payload';
import { AssignmentProgressReviewedPayload } from '../../../../types/domain/inbox-entry/payloads/assignment-progress-reviewed-payload';
import { RequestResolvedPayload } from '../../../../types/domain/inbox-entry/payloads/request-resolved-payload';
import { StudentJoinedSpacePayload } from '../../../../types/domain/inbox-entry/payloads/student-joined-space-payload';
import { TeamPayload } from '../../../../types/domain/inbox-entry/payloads/team-payload';
import { TaskActionRequestedPayload } from '../../../../types/domain/inbox-entry/payloads/task-action-requested-payload';
import { TeamActionRequestedPayload } from '../../../../types/domain/inbox-entry/payloads/team-action-requested-payload';
import { AnnouncementCreatedPayload } from '../../../../types/domain/inbox-entry/payloads/announcement-created-payload';

interface Notification {
  title: string;
  message: string;
  icon?: string;
  seen: boolean;
  createdAt: Date;
  routerLink: string;
}

@Component({
  selector: 'app-notification',
  imports: [RouterLink, RelativeTimePipe, ButtonDirective],
  templateUrl: './notification.component.html',
  styleUrl: './notification.component.css',
})
export class NotificationComponent {
  public readonly update = input.required<InboxEntry>();
  public readonly viewed = output<void>();
  public readonly dismissed = output<void>();
  protected readonly notification = computed<Notification | undefined>(() =>
    this.toNotification(this.update()),
  );
  protected readonly MaterialSymbol = MaterialSymbol;

  protected onViewed() {
    this.viewed.emit();
  }

  protected onDismissed() {
    this.dismissed.emit();
  }

  private toNotification(update: InboxEntry): Notification | undefined {
    const common = {
      seen: update.seen,
      createdAt: update.createdAt,
    };
    switch (update.type) {
      case UpdateType.AssignmentCreated: {
        const payload = update.payload as AssignmentCreatedPayload;
        return {
          ...common,
          title: 'Assignment created',
          message:
            'You were assigned to the task ' +
            payload.taskTitle +
            ' in the space ' +
            payload.spaceName +
            '.',
          icon: MaterialSymbol.Assignment,
          routerLink: '/assignments/' + payload.assignmentId,
        };
      }
      case UpdateType.AssignmentProgressReviewRequested: {
        const payload = update.payload as AssignmentProgressReviewedPayload;
        return {
          ...common,
          title: 'Assignment progress reviewed',
          message: 'Your task ' + payload.taskTitle + ' has been reviewed.',
          icon: MaterialSymbol.RateReview,
          routerLink: '/assignments/' + payload.assignmentId,
        };
      }
      case UpdateType.AssignmentProgressReviewed: {
        const payload = update.payload as AssignmentProgressReviewedPayload;
        return {
          ...common,
          title: 'Assignment progress reviewed',
          message:
            'Your assignment progress for the task ' + payload.taskTitle + ' has been reviewed',
          icon: MaterialSymbol.FactCheck,
          routerLink: '/assignments/' + payload.assignmentId,
        };
      }
      // TODO [ux] implement a more descriptive message (e.g., who accepted, type of request, ...)
      case UpdateType.RequestAccepted: {
        const payload = update.payload as RequestResolvedPayload;
        return {
          ...common,
          title: 'Request accepted',
          message: 'One of your requests in the space ' + payload.spaceName + ' was accepted.',
          icon: MaterialSymbol.Check,
          routerLink: '/requests/' + payload.requestId,
        };
      }
      // TODO [ux] implement a more descriptive message (e.g., reason for cancellation, ...)
      case UpdateType.RequestCancelled: {
        const payload = update.payload as RequestResolvedPayload;
        return {
          ...common,
          title: 'Request cancelled',
          message: 'One of your requests in the space ' + payload.spaceName + ' was cancelled.',
          icon: MaterialSymbol.Close,
          routerLink: '/requests/' + payload.requestId,
        };
      }
      // TODO [ux] implement a more descriptive message (e.g., reason of denial, ...)
      case UpdateType.RequestDenied: {
        const payload = update.payload as RequestResolvedPayload;
        return {
          ...common,
          title: 'Request denied',
          message: 'One of your requests  in the space ' + payload.spaceName + ' has been denied.',
          icon: MaterialSymbol.ThumbDown,
          routerLink: '/requests/' + payload.requestId,
        };
      }
      case UpdateType.StudentJoinedSpace: {
        const payload = update.payload as StudentJoinedSpacePayload;
        return {
          ...common,
          title: 'A student joined one of your spaces',
          message:
            payload.student.fullName +
            ' joined ' +
            payload.spaceName +
            ' as ' +
            (() => {
              switch (payload.role) {
                case SpaceRole.Organizer:
                case SpaceRole.Advisor:
                  return 'an ';
                default:
                  return 'a ';
              }
            })() +
            payload.role.toLowerCase() +
            '.',
          icon: MaterialSymbol.GroupAdd,
          routerLink: '/spaces/' + payload.spaceId + '/members',
        };
      }
      case UpdateType.SuccessfullyJoinedTeam: {
        const payload = update.payload as TeamPayload;
        return {
          ...common,
          title: 'Successfully joined team',
          message:
            'The request you made to join the team ' +
            '#' +
            payload.teamId.slice(0, 8) +
            ' has been accepted',
          icon: MaterialSymbol.GroupAdd,
          routerLink: '/spaces/' + payload.spaceId + '/teams/' + payload.teamId,
        };
      }
      case UpdateType.TaskAssignmentRequested: {
        const payload = update.payload as TaskActionRequestedPayload;
        return {
          ...common,
          title: 'Task assignment requested',
          message:
            payload.requester.fullName +
            ' requested the task ' +
            payload.taskTitle +
            ' in the space ' +
            payload.spaceName +
            '.',
          icon: MaterialSymbol.Question,
          routerLink: '/spaces/' + payload.spaceId + '/tasks/' + payload.taskId,
        };
      }
      case UpdateType.TeamJoinRequested: {
        const payload = update.payload as TeamActionRequestedPayload;
        return {
          ...common,
          title: 'Someone wants to join your team',
          message:
            payload.requester.fullName +
            ' would like to join your team in the space ' +
            payload.spaceName,
          icon: MaterialSymbol.Question,
          routerLink: '/spaces/' + payload.spaceId + '/teams/' + payload.teamId,
        };
      }
      case UpdateType.TeamVerificationRequested: {
        const payload = update.payload as TeamActionRequestedPayload;
        return {
          ...common,
          title: 'A team requested verification',
          message:
            payload.requester.fullName +
            ' requested verification of their team in the space ' +
            payload.spaceName +
            '.',
          icon: MaterialSymbol.Question,
          routerLink: '/spaces/' + payload.spaceId + '/teams/' + payload.teamId,
        };
      }
      // TODO [ux] implement a more descriptive message (e.g., which space the team belongs to)
      case UpdateType.TeamVerified: {
        // FIXME [maintainability]: the matching of 'update type' to 'payload type' is brittle
        const payload = update.payload as TeamPayload;
        return {
          ...common,
          title: 'Your team has been verified',
          message: 'Your team in the space ' + payload.spaceName + ' has been verified.',
          icon: MaterialSymbol.Verified,
          routerLink: '/spaces/' + payload.spaceId + '/teams/' + payload.teamId,
        };
      }
      case UpdateType.AssignmentMilestoneCreated:
        // TODO [feature] implement
        break;
      case UpdateType.TopicCreated:
        // TODO [feature] implement
        break;
      case UpdateType.ResourceCreated:
        // TODO [feature] implement
        break;
      case UpdateType.AnnouncementCreated: {
        const payload = update.payload as AnnouncementCreatedPayload;
        return {
          ...common,
          title: 'An announcement has been created',
          message:
            'An announcement with the title ' +
            payload.announcementTitle +
            ' has been created in the space ' +
            payload.spaceName +
            '.',
          icon: MaterialSymbol.Campaign,
          routerLink: '/spaces/' + payload.spaceId + '/home',
        };
      }
    }
    // FIXME [maintainability] use a logger instead
    console.error('[notification] Unhandled update type: ' + update.type);
    return undefined;
  }
}
