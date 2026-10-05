/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, effect, inject, input } from '@angular/core';
import { Fieldset } from 'primeng/fieldset';
import { Panel } from 'primeng/panel';
import { LabelComponent } from '../../../../shared/components/domain/label/label.component';
import { Label } from '../../../../types/domain/label/label';
import { Button } from 'primeng/button';
import { MessageService } from 'primeng/api';
import { InputText } from 'primeng/inputtext';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AutoFocus } from 'primeng/autofocus';
import { Textarea } from 'primeng/textarea';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { Subject } from 'rxjs';
import { LabelService } from '../../../../api/services/label/label.service';
import { SpaceLabelsStore } from '../space-labels-store.service';

@Component({
  selector: 'app-label-detail',
  imports: [
    Fieldset,
    Panel,
    LabelComponent,
    Button,
    InputText,
    ReactiveFormsModule,
    FormsModule,
    AutoFocus,
    Textarea,
  ],
  templateUrl: './label-detail.view.html',
  styleUrl: './label-detail.view.css',
})
export class LabelDetailView {
  // inputs
  public readonly labelMovedSubject =
    input.required<Subject<{ oldLabel: Label; newLabel: Label }>>();
  protected readonly MaterialSymbol = MaterialSymbol;
  // name update
  protected updatedLabelName = '';
  protected isChangingLabelName = false;
  // description update
  protected updatedLabelDescription = '';
  protected isChangingLabelDescription = false;
  private readonly labelService = inject(LabelService);
  private readonly spaceLabelsStore = inject(SpaceLabelsStore);
  protected readonly label = this.spaceLabelsStore.selectedLabel;
  private readonly messageService = inject(MessageService);

  constructor() {
    effect(() => {
      const label = this.label();
      if (label !== null) {
        this.updatedLabelName = label.name;
        this.updatedLabelDescription = label.description;
        this.spaceLabelsStore.getCapabilitiesFor(label.id).subscribe();
      }
    });
  }

  protected startChangingName(): void {
    this.isChangingLabelName = true;
  }

  protected updateName(): void {
    this.isChangingLabelName = false;
    const label = this.label();
    if (label === null) {
      console.warn('Label is not set');
    } else if (this.updatedLabelName !== label.name) {
      this.labelService
        .updateLabel(label.id, { name: this.updatedLabelName })
        .subscribe(updatedLabel => {
          this.labelMovedSubject().next({ oldLabel: label, newLabel: updatedLabel });
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Label name updated',
          });
        });
    }
  }

  protected startChangingDescription(): void {
    this.isChangingLabelDescription = true;
  }

  protected stopChangingDescription(): void {
    this.isChangingLabelDescription = false;
    this.updatedLabelDescription = this.label()?.description ?? '';
  }

  protected updateDescription(): void {
    this.isChangingLabelDescription = false;
    const label = this.label();
    if (label === null) {
      console.warn('Label is not set');
    } else if (this.updatedLabelDescription !== label.description) {
      this.labelService
        .updateLabel(label.id, { description: this.updatedLabelDescription })
        .subscribe(updatedLabel => {
          this.labelMovedSubject().next({ oldLabel: label, newLabel: updatedLabel });
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Label description updated',
          });
        });
    }
  }
}
