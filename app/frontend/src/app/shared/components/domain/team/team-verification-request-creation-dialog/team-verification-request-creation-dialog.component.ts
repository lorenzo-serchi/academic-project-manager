import { Component, inject, signal } from '@angular/core';
import { FormBuilder, FormControl, FormGroup, Validators } from '@angular/forms';
import { TeamService } from '../../../../../api/services/team/team.service';
import { finalize } from 'rxjs';

interface TeamVerificationForm {
  message: FormControl<string>;
}

@Component({
  selector: 'app-team-verification-request-creation-dialog',
  imports: [],
  templateUrl: './team-verification-request-creation-dialog.component.html',
  styleUrl: './team-verification-request-creation-dialog.component.css',
})
export class TeamVerificationRequestCreationDialogComponent {
  readonly teamVerificationForm: FormGroup<TeamVerificationForm>;
  protected readonly teamVerificationFormSubmitted = signal(false);
  private readonly teamService = inject(TeamService);
  private readonly fb = inject(FormBuilder);

  constructor() {
    this.teamVerificationForm = this.fb.nonNullable.group({
      message: ['', [Validators.required, Validators.maxLength(this.requestMessageMaxLength)]],
    });
  }

  resetTeamVerificationForm() {
    this.teamVerificationFormVisible.set(false);
    this.teamVerificationForm.reset();
  }

  requestVerification() {
    this.teamVerificationFormSubmitted.set(true);
    const teamId = this.team()?.id;
    if (teamId !== undefined) {
      if (this.teamVerificationForm.valid) {
        this.requestService
          .requestTeamVerification(teamId, this.teamVerificationForm.controls.message.value)
          .pipe(finalize(() => this.resetTeamVerificationForm()))
          .subscribe(() => {
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Request sent',
            });
          });
      }
    }
  }
}
