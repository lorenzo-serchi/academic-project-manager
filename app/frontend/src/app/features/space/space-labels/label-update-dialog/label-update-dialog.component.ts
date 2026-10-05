import { Component, effect, inject, input, output, signal } from '@angular/core';
import { DialogComponent } from '../../../../shared/components/util/dialog/dialog.component';
import { LabelComponent } from '../../../../shared/components/domain/label/label.component';
import {
  FormBuilder,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { LabelService } from '../../../../api/services/label/label.service';
import { Label } from '../../../../types/domain/label/label';
import { MessageService } from 'primeng/api';
import { Message } from 'primeng/message';
import { ColorPicker } from 'primeng/colorpicker';
import { Textarea } from 'primeng/textarea';
import { Button } from 'primeng/button';
import { InputText } from 'primeng/inputtext';

interface LabelUpdateForm {
  name: FormControl<string>;
  description: FormControl<string>;
  color: FormControl<string | null>;
}

@Component({
  selector: 'app-label-update-dialog',
  imports: [
    DialogComponent,
    LabelComponent,
    ReactiveFormsModule,
    Message,
    ColorPicker,
    Textarea,
    Button,
    InputText,
  ],
  templateUrl: './label-update-dialog.component.html',
  styleUrl: './label-update-dialog.component.css',
})
export class LabelUpdateDialogComponent {
  public label = input.required<Label>();
  public visible = input<boolean>(false);
  public labelUpdated = output<Label>();
  public visibleChange = output<boolean>();
  protected readonly labelService = inject(LabelService);
  protected readonly messageService = inject(MessageService);
  protected readonly labelNameMaxLength = LabelService.nameMaxLength;
  protected readonly labelDescriptionMaxLength = LabelService.descriptionMaxLength;
  protected readonly selectedLabelUpdateForm: FormGroup<LabelUpdateForm>;
  protected readonly selectedLabelUpdateFormSubmitted = signal(false);
  private readonly fb = inject(FormBuilder);

  constructor() {
    this.selectedLabelUpdateForm = this.fb.group({
      name: this.fb.control('', {
        nonNullable: true,
        validators: [Validators.required, Validators.maxLength(this.labelNameMaxLength)],
      }),
      description: this.fb.control('', {
        nonNullable: true,
        validators: [Validators.required, Validators.maxLength(this.labelDescriptionMaxLength)],
      }),
      color: this.fb.control<string | null>(null),
    });
    effect(() => {
      this.label();
      this.resetLabelUpdateForm();
    });
  }

  protected resetLabelUpdateForm(): void {
    this.selectedLabelUpdateFormSubmitted.set(false);
    this.selectedLabelUpdateForm.reset({
      name: this.label().name,
      description: this.label().description,
      color: this.label().color,
    });
  }

  protected updateSelectedLabel(): void {
    if (this.selectedLabelUpdateForm.valid) {
      this.labelService
        .updateLabel(this.label().id, {
          name: this.selectedLabelUpdateForm.controls.name.value,
          description: this.selectedLabelUpdateForm.controls.description.value,
          color: this.selectedLabelUpdateForm.controls.color.value ?? undefined,
        })
        .subscribe(label => {
          this.labelUpdated.emit(label);
          this.resetLabelUpdateForm();
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Label updated',
          });
        });
    }
  }
}
