/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, input, output } from '@angular/core';
import { UpdateType } from '../../model/inbox/update-type';
import { PrimeIcons } from 'primeng/api';
import { Update } from '../../model/inbox/update';
import { TeamActionRequestedPayload } from '../../model/inbox/payloads/team-action-requested-payload';
import { RouterLink } from '@angular/router';
import { TaskActionRequestedPayload } from '../../model/inbox/payloads/task-action-requested-payload';
import { AssignmentProgressReviewedPayload } from '../../model/inbox/payloads/assignment-progress-reviewed-payload';
import { RequestResolvedPayload } from '../../model/inbox/payloads/request-resolved-payload';
import { TeamStatusPayload } from '../../model/inbox/payloads/team-status-payload';
import { StudentJoinedSpacePayload } from '../../model/inbox/payloads/student-joined-space-payload';
import { SpaceRole } from '../../model/space-member/space-role';
import { Button } from 'primeng/button';
import { Panel } from 'primeng/panel';
import { RelativeTimePipe } from '../../../core/pipes/relative-time.pipe';
import { AssignmentCreatedPayload } from '../../model/inbox/payloads/assignment-created-payload';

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
  imports: [RouterLink, Button, Panel, RelativeTimePipe],
  templateUrl: './notification.component.html',
  styleUrl: './notification.component.css',
})
export class NotificationComponent {
  viewed = output<Update>();
  closed = output<Update>();
  readonly update = input.required<Update>();
  readonly notification = computed<Notification | undefined>(() =>
    this.toNotification(this.update()),
  );

  private toNotification(update: Update): Notification | undefined {
    switch (update.type) {
      case UpdateType.AssignmentCreated: {
        const payload = update.payload as AssignmentCreatedPayload;
        return {
          title: 'Assignment created',
          message:
            'You were assigned to the task ' +
            payload.taskTitle +
            ' in the space ' +
            payload.spaceName +
            '.',
          icon: PrimeIcons.BRIEFCASE,
          seen: update.seen,
          createdAt: update.createdAt,
          routerLink: '/assignments/' + payload.assignmentId,
        };
      }
      case UpdateType.AssignmentProgressReviewRequested: {
        const payload = update.payload as AssignmentProgressReviewedPayload;
        return {
          title: 'Assignment progress reviewed',
          message: 'Your task ' + payload.taskTitle + ' has been reviewed.',
          icon: PrimeIcons.EYE,
          seen: update.seen,
          createdAt: update.createdAt,
          routerLink: '/assignments/' + payload.assignmentId,
        };
      }
      case UpdateType.AssignmentProgressReviewed: {
        const payload = update.payload as AssignmentProgressReviewedPayload;
        return {
          title: 'Assignment progress reviewed',
          message:
            'Your assignment progress for the task ' + payload.taskTitle + ' has been reviewed',
          icon: PrimeIcons.PERCENTAGE,
          seen: update.seen,
          createdAt: update.createdAt,
          routerLink: '/assignments/' + payload.assignmentId,
        };
      }
      // TODO: implement a more descriptive message (e.g., who accepted, type of request, ...)
      case UpdateType.RequestAccepted: {
        const payload = update.payload as RequestResolvedPayload;
        return {
          title: 'Request accepted',
          message: 'One of your requests in the space ' + payload.spaceName + ' was accepted.',
          icon: PrimeIcons.CHECK,
          seen: update.seen,
          createdAt: update.createdAt,
          routerLink: '/requests/' + payload.requestId,
        };
      }
      // TODO: implement a more descriptive message (e.g., reason for cancellation, ...)
      case UpdateType.RequestCancelled: {
        const payload = update.payload as RequestResolvedPayload;
        return {
          title: 'Request cancelled',
          message: 'One of your requests in the space ' + payload.spaceName + ' was cancelled.',
          icon: PrimeIcons.TIMES,
          seen: update.seen,
          createdAt: update.createdAt,
          routerLink: '/requests/' + payload.requestId,
        };
      }
      // TODO: implement a more descriptive message (e.g., reason of denial, ...)
      case UpdateType.RequestDenied: {
        const payload = update.payload as RequestResolvedPayload;
        return {
          title: 'Request denied',
          message: 'One of your requests  in the space ' + payload.spaceName + ' has been denied.',
          icon: PrimeIcons.BAN,
          seen: update.seen,
          createdAt: update.createdAt,
          routerLink: '/requests/' + payload.requestId,
        };
      }
      case UpdateType.StudentJoinedSpace: {
        const payload = update.payload as StudentJoinedSpacePayload;
        return {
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
          icon: PrimeIcons.USER_PLUS,
          seen: update.seen,
          createdAt: update.createdAt,
          routerLink: '/spaces/' + payload.spaceId + '/members',
        };
      }
      case UpdateType.TaskAssignmentRequested: {
        const payload = update.payload as TaskActionRequestedPayload;
        return {
          title: 'Task assignment requested',
          message:
            payload.requester.fullName +
            ' requested the task ' +
            payload.taskTitle +
            ' in the space ' +
            payload.spaceName +
            '.',
          icon: PrimeIcons.QUESTION_CIRCLE,
          seen: update.seen,
          createdAt: update.createdAt,
          routerLink: '/requests/' + payload.requestId,
        };
      }
      case UpdateType.TeamJoinRequested: {
        const payload = update.payload as TeamActionRequestedPayload;
        return {
          title: 'Someone wants to join your team',
          message:
            payload.requester.fullName +
            ' would like to join your team in the space ' +
            payload.spaceName,
          icon: PrimeIcons.QUESTION_CIRCLE,
          seen: update.seen,
          createdAt: update.createdAt,
          routerLink: '/requests/' + payload.requestId,
        };
      }
      case UpdateType.TeamVerificationRequested: {
        const payload = update.payload as TeamActionRequestedPayload;
        return {
          title: 'A team requested verification',
          message:
            payload.requester.fullName +
            ' requested verification of their team in the space ' +
            payload.spaceName +
            '.',
          icon: PrimeIcons.QUESTION_CIRCLE,
          seen: update.seen,
          createdAt: update.createdAt,
          routerLink: '/requests/' + payload.requestId,
        };
      }
      // TODO: implement a more descriptive message (e.g., which space the team belongs to)
      case UpdateType.TeamVerified: {
        // FIXME [maintainability]: the matching of 'update type' to 'payload type' is brittle
        const payload = update.payload as TeamStatusPayload;
        return {
          title: 'Your team has been verified',
          message: 'Your team in the space ' + payload.spaceName + ' has been verified.',
          icon: PrimeIcons.VERIFIED,
          seen: update.seen,
          createdAt: update.createdAt,
          routerLink: '/spaces/' + payload.spaceId + '/teams/' + payload.teamId,
        };
      }
      case UpdateType.AssignmentMilestoneCreated:
        // TODO
        break;
      case UpdateType.TopicCreated:
        // TODO
        break;
      case UpdateType.ResourceCreated:
        // TODO
        break;
    }
    // FIXME use a logger instead
    console.error('[notification] Unhandled update type: ' + update.type);
    return undefined;
  }

  protected onViewed(update: Update) {
    this.viewed.emit(update);
  }

  protected onClosed(update: Update) {
    this.closed.emit(update);
  }
}
