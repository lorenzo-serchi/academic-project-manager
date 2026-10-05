import { Component, inject, input, output, signal } from '@angular/core';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { TeamService } from '../../../../api/services/team/team.service';
import { MessageService } from 'primeng/api';
import { ActiveSpaceStore } from '../../../../core/stores/space/active-space.store';
import { Team } from '../../../../types/domain/team/team';
import { DialogComponent } from '../../../../shared/components/util/dialog/dialog.component';
import { ToggleSwitch } from 'primeng/toggleswitch';
import { Button } from 'primeng/button';

interface TeamCreationForm {
  discoverable: FormControl<boolean>;
  creatorPublishingConsent: FormControl<boolean>;
}

@Component({
  selector: 'app-team-creation-dialog',
  imports: [DialogComponent, ReactiveFormsModule, ToggleSwitch, Button],
  templateUrl: './team-creation-dialog.component.html',
  styleUrl: './team-creation-dialog.component.css',
})
export class TeamCreationDialogComponent {
  // inputs
  public readonly visible = input<boolean>(false);
  // outputs
  public readonly teamCreated = output<Team>();
  public readonly visibleChange = output<boolean>();
  // creation form
  protected readonly teamCreationForm: FormGroup<TeamCreationForm>;
  protected readonly teamCreationFormSubmitted = signal<boolean>(false);
  private readonly teamService = inject(TeamService);
  private readonly fb = inject(FormBuilder);
  private readonly messageService = inject(MessageService);
  private readonly space = inject(ActiveSpaceStore).space;

  constructor() {
    this.teamCreationForm = this.fb.nonNullable.group({
      discoverable: [true],
      creatorPublishingConsent: [true],
    });
  }

  protected resetTeamCreationForm(): void {
    this.teamCreationForm.reset();
    this.teamCreationFormSubmitted.set(false);
  }

  protected createTeam(): void {
    this.teamCreationFormSubmitted.set(true);
    const spaceId = this.space()?.id;
    if (spaceId !== undefined) {
      if (this.teamCreationForm.valid) {
        this.teamService
          .createTeam({
            spaceId: spaceId,
            discoverable: this.teamCreationForm.controls.discoverable.value,
            creatorPublishingConsent: this.teamCreationForm.controls.creatorPublishingConsent.value,
          })
          .subscribe(team => {
            this.resetTeamCreationForm();
            this.teamCreated.emit(team);
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Team created',
            });
          });
      }
    }
  }
}
