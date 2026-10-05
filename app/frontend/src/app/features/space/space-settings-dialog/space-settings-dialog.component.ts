import { Component, inject, input, OnInit, output, signal } from '@angular/core';
import { DialogComponent } from '../../../shared/components/util/dialog/dialog.component';
import {
  FormBuilder,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { SpaceService } from '../../../api/services/space/space.service';
import { ActiveSpaceStore } from '../../../core/stores/space/active-space.store';
import { IftaLabel } from 'primeng/iftalabel';
import { ToggleSwitch } from 'primeng/toggleswitch';
import { ButtonDirective } from 'primeng/button';
import { InputText } from 'primeng/inputtext';
import { Message } from 'primeng/message';
import { Password } from 'primeng/password';

interface SpaceUpdateForm {
  name: FormControl<string | null>;
  discoverable: FormControl<boolean | null>;
  locked: FormControl<boolean | null>;
  candidatePassword: FormControl<string | null>;
  advisorPassword: FormControl<string | null>;
  allowTaskProposals: FormControl<boolean | null>;
  teamMembershipsLimit: FormControl<number | null>;
}

@Component({
  selector: 'app-space-settings-dialog',
  imports: [
    DialogComponent,
    ReactiveFormsModule,
    IftaLabel,
    ToggleSwitch,
    ButtonDirective,
    InputText,
    Message,
    Password,
  ],
  templateUrl: './space-settings-dialog.component.html',
  styleUrl: './space-settings-dialog.component.css',
})
export class SpaceSettingsDialogComponent implements OnInit {
  public visible = input<boolean>(false);
  public settingsSaved = output<void>();
  public visibleChange = output<boolean>();
  protected spaceUpdateFormSubmitted = signal(false);
  protected readonly nameMaxLength = SpaceService.nameMaxLength;
  protected spaceUpdateForm!: FormGroup<SpaceUpdateForm>;
  private readonly spaceService = inject(SpaceService);
  private readonly activeSpaceStore = inject(ActiveSpaceStore);
  private readonly fb = inject(FormBuilder);
  private readonly space = this.activeSpaceStore.space;

  constructor() {
    this.activeSpaceStore.requireFields(['preferences']);
  }

  ngOnInit(): void {
    this.spaceUpdateForm = this.fb.group({
      name: [
        this.space()?.name ?? '',
        [Validators.required, Validators.maxLength(this.nameMaxLength)],
      ],
      discoverable: [this.space()?.discoverable ?? false, Validators.required],
      locked: [this.space()?.locked ?? false, Validators.required],
      advisorPassword: this.fb.control<string | null>(null),
      candidatePassword: this.fb.control<string | null>(null),
      allowTaskProposals: this.fb.control<boolean>(
        this.space()?.preferences?.allowTaskProposal ?? false,
        Validators.required,
      ),
      teamMembershipsLimit: this.fb.control<number>(
        this.space()?.preferences?.teamMembershipsLimit ?? 0,
        Validators.required,
      ),
    });
  }

  protected saveSettings(): void {
    const spaceId = this.space()?.id;
    if (spaceId && this.spaceUpdateForm.valid) {
      this.spaceUpdateFormSubmitted.set(true);
      // FIXME [performance] don't perform api call if nothing changed
      this.spaceService
        .updateSpace(
          spaceId,
          {
            name: this.spaceUpdateForm.controls.name.value ?? undefined,
            discoverable: this.spaceUpdateForm.controls.discoverable.value ?? undefined,
            locked: this.spaceUpdateForm.controls.locked.value ?? undefined,
            candidatePassword: this.spaceUpdateForm.controls.candidatePassword.value ?? undefined,
            advisorPassword: this.spaceUpdateForm.controls.advisorPassword.value ?? undefined,
            allowTaskProposals: this.spaceUpdateForm.controls.allowTaskProposals.value ?? undefined,
            teamMembershipsLimit:
              this.spaceUpdateForm.controls.teamMembershipsLimit.value ?? undefined,
          },
          {
            fieldsToInclude:
              this.spaceUpdateForm.controls.allowTaskProposals.value !== undefined ||
              this.spaceUpdateForm.controls.teamMembershipsLimit.value !== undefined
                ? ['preferences']
                : [],
          },
        )
        .subscribe(space => {
          this.activeSpaceStore.set(space);
          this.spaceUpdateFormSubmitted.set(false);
          this.settingsSaved.emit();
        });
    }
  }

  protected resetForm(): void {
    this.spaceUpdateForm.reset({
      name: this.space()?.name ?? '',
      discoverable: this.space()?.discoverable ?? false,
      locked: this.space()?.locked ?? false,
      candidatePassword: null,
      advisorPassword: null,
    });
  }
}
