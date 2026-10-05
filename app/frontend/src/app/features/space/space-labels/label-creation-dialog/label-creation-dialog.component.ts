import { Component, inject, input, output, signal } from '@angular/core';
import { DialogComponent } from '../../../../shared/components/util/dialog/dialog.component';
import {
  FormBuilder,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { LabelService } from '../../../../api/services/label/label.service';
import { randomRgbColor } from '../../../../util/color-utils';
import { LabelComponent } from '../../../../shared/components/domain/label/label.component';
import { Message } from 'primeng/message';
import { ColorPicker } from 'primeng/colorpicker';
import { Textarea } from 'primeng/textarea';
import { Button } from 'primeng/button';
import { Label } from '../../../../types/domain/label/label';
import { Space } from '../../../../types/domain/space/space';
import { MessageService } from 'primeng/api';
import { InputText } from 'primeng/inputtext';

interface LabelCreationForm {
  name: FormControl<string>;
  description: FormControl<string>;
  color: FormControl<string | null>;
}

@Component({
  selector: 'app-label-creation-dialog',
  imports: [
    DialogComponent,
    ReactiveFormsModule,
    LabelComponent,
    Message,
    ColorPicker,
    Textarea,
    Button,
    InputText,
  ],
  templateUrl: './label-creation-dialog.component.html',
  styleUrl: './label-creation-dialog.component.css',
})
export class LabelCreationDialogComponent {
  public space = input.required<Space>();
  public parentLabel = input<Label | null>();
  public visible = input<boolean>(false);
  public labelCreated = output<Label>();
  public visibleChange = output<boolean>();
  protected readonly labelNameMaxLength = LabelService.nameMaxLength;
  protected readonly labelDescriptionMaxLength = LabelService.descriptionMaxLength;
  protected readonly labelCreationForm: FormGroup<LabelCreationForm>;
  protected readonly labelCreationFormSubmitted = signal(false);
  private readonly labelsService = inject(LabelService);
  private readonly fb = inject(FormBuilder);
  private readonly messageService = inject(MessageService);

  constructor() {
    this.labelCreationForm = this.fb.group({
      name: this.fb.control('', {
        nonNullable: true,
        validators: [Validators.required, Validators.maxLength(this.labelNameMaxLength)],
      }),
      description: this.fb.control('', {
        nonNullable: true,
        validators: [Validators.required, Validators.maxLength(this.labelDescriptionMaxLength)],
      }),
      color: this.fb.control<string | null>(randomRgbColor()),
    });
  }

  protected createLabel(): void {
    if (this.labelCreationForm.valid) {
      this.labelsService
        .createLabel({
          spaceId: this.space().id,
          name: this.labelCreationForm.controls.name.value,
          description: this.labelCreationForm.controls.description.value,
          color: this.labelCreationForm.controls.color.value ?? undefined,
          parentLabelId: this.parentLabel()?.id,
        })
        .subscribe(label => {
          this.labelCreated.emit(label);
          this.resetLabelCreationForm();
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Label created',
          });
        });
    }
  }

  protected resetLabelCreationForm(): void {
    this.labelCreationFormSubmitted.set(false);
    this.labelCreationForm.reset({
      color: randomRgbColor(),
    });
  }
}
