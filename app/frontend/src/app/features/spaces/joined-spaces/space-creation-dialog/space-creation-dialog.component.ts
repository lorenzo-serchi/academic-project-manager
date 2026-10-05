import { Component, inject, input, output, signal } from '@angular/core';
import { Button } from 'primeng/button';
import { DialogComponent } from '../../../../shared/components/util/dialog/dialog.component';
import {
  FormBuilder,
  FormControl,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { InputText } from 'primeng/inputtext';
import { Message } from 'primeng/message';
import { Password } from 'primeng/password';
import { Textarea } from 'primeng/textarea';
import { SpaceService } from '../../../../api/services/space/space.service';
import { MessageService } from 'primeng/api';
import { Space } from '../../../../types/domain/space/space';
import { ToggleSwitch } from 'primeng/toggleswitch';

interface SpaceCreationForm {
  name: FormControl<string>;
  advisorPassword: FormControl<string>;
  candidatePassword: FormControl<string>;
  description: FormControl<string | null>;
  discoverable: FormControl<boolean | null>;
  locked: FormControl<boolean | null>;
}

@Component({
  selector: 'app-space-creation-dialog',
  imports: [
    Button,
    DialogComponent,
    FormsModule,
    InputText,
    Message,
    Password,
    ReactiveFormsModule,
    Textarea,
    ToggleSwitch,
  ],
  templateUrl: './space-creation-dialog.component.html',
  styleUrl: './space-creation-dialog.component.css',
})
export class SpaceCreationDialogComponent {
  // inputs
  public readonly visible = input<boolean>(false);
  // outputs
  public readonly spaceCreated = output<Space>();
  public readonly visibleChange = output<boolean>();
  // creation form
  protected readonly spaceCreationForm: FormGroup<SpaceCreationForm>;
  protected readonly spaceCreationFormSubmitted = signal(false);
  protected readonly spaceNameMaxLength = SpaceService.nameMaxLength;
  protected readonly spaceDescriptionMaxLength = SpaceService.descriptionMaxLength;
  private readonly spaceService = inject(SpaceService);
  private readonly messageService = inject(MessageService);
  private readonly fb = inject(FormBuilder);

  constructor() {
    this.spaceCreationForm = this.fb.group({
      name: this.fb.control<string>('', {
        nonNullable: true,
        validators: [Validators.required, Validators.maxLength(this.spaceNameMaxLength)],
      }),
      advisorPassword: this.fb.control('', {
        nonNullable: true,
        validators: [Validators.required],
      }),
      candidatePassword: this.fb.control('', {
        nonNullable: true,
        validators: [Validators.required],
      }),
      description: ['', Validators.maxLength(this.spaceDescriptionMaxLength)],
      discoverable: [true],
      locked: [false],
    });
  }

  protected resetSpaceCreationForm(): void {
    this.spaceCreationForm.reset();
    this.spaceCreationFormSubmitted.set(false);
  }

  protected createSpace(): void {
    this.spaceCreationFormSubmitted.set(true);
    if (this.spaceCreationForm.valid) {
      this.spaceService
        .createSpace({
          name: this.spaceCreationForm.controls.name.value,
          advisorPassword: this.spaceCreationForm.controls.advisorPassword.value,
          candidatePassword: this.spaceCreationForm.controls.candidatePassword.value,
          description: this.spaceCreationForm.controls.description.value ?? undefined,
          discoverable: this.spaceCreationForm.controls.discoverable.value ?? undefined,
          locked: this.spaceCreationForm.controls.locked.value ?? undefined,
        })
        .subscribe(space => {
          this.resetSpaceCreationForm();
          this.spaceCreated.emit(space);
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Space created',
          });
        });
    }
  }
}
