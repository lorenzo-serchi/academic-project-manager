import { Component, inject, input, output, signal } from '@angular/core';
import {
  FormBuilder,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { RequestService } from '../../../../../api/services/request/request.service';
import { finalize } from 'rxjs';
import { Team } from '../../../../../types/domain/team/team';
import { MessageService } from 'primeng/api';
import { DialogComponent } from '../../../util/dialog/dialog.component';
import { Message } from 'primeng/message';
import { ToggleSwitch } from 'primeng/toggleswitch';
import { Button } from 'primeng/button';
import { InputText } from 'primeng/inputtext';

interface TeamJoinForm {
  message: FormControl<string>;
  publishingConsent: FormControl<boolean>;
}

@Component({
  selector: 'app-team-join-request-creation-dialog',
  imports: [DialogComponent, ReactiveFormsModule, Message, ToggleSwitch, Button, InputText],
  templateUrl: './team-join-request-creation-dialog.component.html',
  styleUrl: './team-join-request-creation-dialog.component.css',
})
export class TeamJoinRequestCreationDialogComponent {
  // inputs
  public readonly team = input.required<Team>();
  public readonly visible = input<boolean>(false);
  // outputs
  public readonly teamJoinRequestCreated = output<void>();
  public readonly visibleChange = output<boolean>();
  protected readonly requestService = inject(RequestService);
  protected readonly messageService = inject(MessageService);
  protected readonly teamJoinForm: FormGroup<TeamJoinForm>;
  protected readonly requestMessageMaxLength = RequestService.messageMaxLength;
  protected readonly teamJoinFormSubmitted = signal(false);
  private readonly fb = inject(FormBuilder);

  constructor() {
    this.teamJoinForm = this.fb.nonNullable.group({
      message: ['', [Validators.required, Validators.maxLength(this.requestMessageMaxLength)]],
      publishingConsent: [true],
    });
  }

  resetTeamJoinForm() {
    this.teamJoinFormSubmitted.set(false);
    this.teamJoinForm.reset();
  }

  joinTeam() {
    if (this.teamJoinForm.valid) {
      this.requestService
        .requestTeamJoin({
          teamId: this.team().id,
          message: this.teamJoinForm.controls.message.value,
          publishingConsent: this.teamJoinForm.controls.publishingConsent.value,
        })
        .pipe(finalize(() => this.resetTeamJoinForm()))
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
