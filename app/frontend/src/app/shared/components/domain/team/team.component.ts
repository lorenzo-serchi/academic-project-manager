import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Tooltip } from 'primeng/tooltip';
import { UserCardComponent } from '../../util/user-card/user-card.component';
import { Tab, TabList, TabPanel, TabPanels, Tabs } from 'primeng/tabs';
import { Card } from 'primeng/card';
import { RelativeTimePipe } from '../../../pipes/relative-time.pipe';
import { Button } from 'primeng/button';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { Request } from '../../../../types/domain/request/request';
import { RequestType } from '../../../../types/domain/request/request-type';
import { RequestComponent } from '../request/request.component';
import { RequestStatus } from '../../../../types/domain/request/request-status';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { RequestService } from '../../../../api/services/request/request.service';
import { ActiveSpaceStore } from '../../../../core/stores/space/active-space.store';
import { TeamService } from '../../../../api/services/team/team.service';
import { Team } from '../../../../types/domain/team/team';
import { TeamFetchOptionalField } from '../../../../api/services/team/query/team-fetch-optional-field';
import { TeamStatus } from '../../../../types/domain/team/team-status';
import { TeamJoinRequestCreationDialogComponent } from './team-join-request-creation-dialog/team-join-request-creation-dialog.component';
import { AuthService } from '../../../../core/services/auth/auth.service';
import { ErrorType } from '../../../../types/error-type';

@Component({
  selector: 'app-team',
  imports: [
    Tooltip,
    UserCardComponent,
    Tabs,
    TabList,
    Tab,
    TabPanels,
    TabPanel,
    Card,
    RelativeTimePipe,
    Button,
    FormsModule,
    ReactiveFormsModule,
    RequestComponent,
    TeamJoinRequestCreationDialogComponent,
  ],
  templateUrl: './team.component.html',
  styleUrl: './team.component.css',
})
export class TeamComponent implements OnInit {
  protected readonly authService = inject(AuthService);
  protected readonly activeSpaceStore = inject(ActiveSpaceStore);
  protected readonly team = signal<Team | undefined>(undefined);
  protected readonly teamLeader = computed(() => this.team()?.leader);
  protected readonly MaterialSymbol = MaterialSymbol;
  // pending team join requests
  protected readonly teamJoinRequests = signal<Request[]>([]);
  // team verification
  protected readonly userCanVerify = computed(() => this.team()?.capabilities?.canVerify.value);
  // team verification requesting
  protected readonly userCanRequestTeamVerification = computed(
    () => this.team()?.capabilities?.canRequestVerification.value,
  );
  protected readonly teamVerificationFormVisible = signal<boolean>(false);
  // team join requesting
  protected readonly userCanRequestTeamJoin = computed(
    () => this.team()?.capabilities?.canJoin.value,
  );
  protected readonly userCannotRequestTeamJoinDueToVerifiedTeam = computed(
    () =>
      this.team()?.capabilities?.canJoin?.denialReasons?.some(
        reason => reason.type === ErrorType.TeamMemberVerifiedNotJoinable,
      ) ?? false,
  );
  protected readonly teamJoinFormVisible = signal<boolean>(false);
  protected readonly teamJoinRequestCreated = signal<boolean>(false);
  private readonly teamService = inject(TeamService);
  private readonly requestService = inject(RequestService);
  private readonly messageService = inject(MessageService);
  private readonly route = inject(ActivatedRoute);
  private readonly space = this.activeSpaceStore.space;
  private readonly spaceOrganizerUserId = computed(() => this.space()?.organizer?.id);

  constructor() {
    this.activeSpaceStore.requireFields(['organizer']);
  }

  ngOnInit() {
    this.loadTeam();
    this.loadRequests();
  }

  protected showTeamJoinForm(): void {
    this.teamJoinFormVisible.set(true);
  }

  protected verifyTeam(): void {
    const teamId = this.team()?.id;
    if (teamId !== undefined) {
      this.teamService.updateTeam(teamId, { status: TeamStatus.Verified }).subscribe(team => {
        this.team.set(team);
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Team verified',
        });
      });
    }
  }

  protected toggleTeamDiscoverability(): void {
    const currentDiscoverableStatus = this.team()?.discoverable;
    const teamId = this.team()?.id;
    if (teamId !== undefined) {
      this.teamService
        .updateTeam(teamId, { discoverable: !currentDiscoverableStatus })
        .subscribe(teamResponse => {
          this.team.set(teamResponse);
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Team updated',
          });
        });
    }
  }

  protected reloadRequests() {
    this.loadRequests();
  }

  private loadTeam(): void {
    const teamId = this.route.snapshot.paramMap.get('id');
    if (!teamId) throw new Error('Team identifier could not be obtained from current route');
    this.teamService
      .getTeam({
        id: teamId,
        fetchOptions: {
          fieldsToInclude: [TeamFetchOptionalField.Capabilities, TeamFetchOptionalField.Members],
        },
      })
      .subscribe(this.team.set);
  }

  private loadRequests() {
    const userId = this.authService.user()?.id;
    const teamId = this.team()?.id;
    if (userId !== undefined && teamId !== undefined) {
      if (userId === this.teamLeader()?.id || userId == this.spaceOrganizerUserId()) {
        this.requestService
          .listRequests({
            targetTeamId: teamId,
            status: RequestStatus.Pending,
            typeIn: [RequestType.TeamJoin, RequestType.TeamVerification],
          })
          .subscribe(requestsPage => {
            this.teamJoinRequests.set(
              requestsPage.items.filter(request => {
                if (userId == this.spaceOrganizerUserId()) {
                  return request.type === RequestType.TeamVerification;
                } else if (userId === this.teamLeader()?.id) {
                  return request.type === RequestType.TeamJoin;
                } else {
                  return false;
                }
              }),
            );
          });
      }
    }
  }
}
