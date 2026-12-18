import { Component, computed, inject, input, output } from '@angular/core';
import { Request } from '../../../../types/domain/request/request';
import { Panel } from 'primeng/panel';
import { RequestStatus } from '../../../../types/domain/request/request-status';
import { RequestType } from '../../../../types/domain/request/request-type';
import { MessageService } from 'primeng/api';
import { RelativeTimePipe } from '../../../pipes/relative-time.pipe';
import { Button } from 'primeng/button';
import { Router } from '@angular/router';
import { TaskAssignmentRequest } from '../../../../types/domain/request/task-assignment-request';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { User } from '../../../../types/domain/user/user';
import { RequestService } from '../../../../api/services/request/request.service';

interface UIAppRequest {
  uiMessage: string;
  requesterMessage: string;
  requester: User;
  status: RequestStatus;
  createdAt: Date;
  icon: string;
  accept: () => void;
  acceptLabel: string;
}

@Component({
  selector: 'app-request',
  imports: [Panel, RelativeTimePipe, Button],
  templateUrl: './request.component.html',
  styleUrl: './request.component.css',
})
export class RequestComponent {
  readonly appRequest = input.required<Request>();
  readonly afterAction = output<void>();
  readonly request = computed(() => this.toUI(this.appRequest()));
  private readonly requestService = inject(RequestService);
  private readonly messageService = inject(MessageService);
  private readonly router = inject(Router);

  private toUI(request: Request): UIAppRequest {
    const common = {
      requesterMessage: request.message,
      requester: request.requester,
      status: request.status,
      createdAt: request.createdAt,
    };
    switch (request.type) {
      case RequestType.AssignmentProgressReview:
        return {
          ...common,
          // TODO [feature] full name should be hoverable
          uiMessage: request.requester.fullName + ' requested an assignment progress review',
          icon: MaterialSymbol.RateReview,
          accept: () => {
            // TODO [feature] implement
            throw new Error();
          },
          acceptLabel: 'Review',
        };
      case RequestType.TeamJoin:
        return {
          ...common,
          uiMessage: request.requester.fullName + ' requested to join the team',
          icon: MaterialSymbol.GroupAdd,
          accept: () => {
            this.requestService.reviewTeamJoinRequest(request.id, true).subscribe(() => {
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: 'User joined the team',
              });
              this.afterAction.emit();
            });
          },
          acceptLabel: 'Accept',
        };
      case RequestType.TaskAssignment: {
        const taskAssignmentRequest = request as TaskAssignmentRequest;
        return {
          ...common,
          // TODO [feature] full name should be hoverable
          uiMessage:
            request.requester.fullName +
            ' (team #' +
            taskAssignmentRequest.teamId.slice(0, 8) +
            ') requested the task',
          icon: MaterialSymbol.Question,
          accept: () => {
            this.requestService.reviewTaskAssignmentRequest(request.id, true).subscribe(request => {
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: 'Assignment created',
              });
              this.router.navigate(['/assignments/', request.assignmentId]);
              this.afterAction.emit();
            });
          },
          acceptLabel: 'Assign',
        };
      }
      case RequestType.TeamVerification:
        return {
          ...common,
          // TODO [feature] full name should be hoverable
          uiMessage: request.requester.fullName + ' requested verification of their team',
          icon: MaterialSymbol.Question,
          accept: () => {
            this.requestService.reviewTeamVerificationRequest(request.id, true).subscribe(() => {
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: 'Team verified',
              });
              this.afterAction.emit();
            });
          },
          acceptLabel: 'Verify',
        };
    }
  }
}
