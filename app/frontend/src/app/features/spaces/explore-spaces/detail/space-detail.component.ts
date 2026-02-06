/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, input, OnChanges, SimpleChanges } from '@angular/core';
import { PanelModule } from 'primeng/panel';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { ScrollPanelModule } from 'primeng/scrollpanel';
import { Router, RouterLink } from '@angular/router';
import { DialogModule } from 'primeng/dialog';
import { AvatarModule } from 'primeng/avatar';
import { PasswordModule } from 'primeng/password';
import {
  FormControl,
  FormGroup,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { IftaLabelModule } from 'primeng/iftalabel';
import { MessageModule } from 'primeng/message';
import { SelectModule } from 'primeng/select';
import { InputGroupModule } from 'primeng/inputgroup';
import { FluidModule } from 'primeng/fluid';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { RolesService } from '../../../../core/services/roles/roles.service';
import { SpaceMembersService } from '../../../../core/services/space-members/space-members.service';
import { DatePipe } from '@angular/common';
import { Fieldset } from 'primeng/fieldset';
import { InputNumber } from 'primeng/inputnumber';
import { UserCardComponent } from '../../../../shared/components/user-card/user-card.component';
import { Space } from '../../../../shared/model/space/space';
import { JoinSpaceRequest } from '../../../../shared/model/space-member/join-space-request';
import { JoinSpaceRole } from '../../../../shared/model/space-member/join-space-role';

interface JoinSpaceAsCandidateForm {
  password: FormControl<string>;
}

interface JoinSpaceAsAdvisorForm {
  password: FormControl<string>;
  maxAdvisableTasks: FormControl<number>;
}

@Component({
  selector: 'app-space-detail',
  imports: [
    PanelModule,
    CardModule,
    ButtonModule,
    ScrollPanelModule,
    DialogModule,
    AvatarModule,
    PasswordModule,
    ReactiveFormsModule,
    IftaLabelModule,
    MessageModule,
    SelectModule,
    InputGroupModule,
    FluidModule,
    ToastModule,
    DatePipe,
    Fieldset,
    InputNumber,
    UserCardComponent,
    RouterLink,
  ],
  templateUrl: './space-detail.component.html',
  styleUrl: './space-detail.component.css',
})
export class SpaceDetailComponent implements OnChanges {
  space = input<Space | undefined>(undefined);
  rolesService = inject(RolesService);
  candidateFormSubmitted = false;
  candidateForm: FormGroup<JoinSpaceAsCandidateForm>;
  advisorFormSubmitted = false;
  advisorForm: FormGroup<JoinSpaceAsAdvisorForm>;
  private readonly messageService = inject(MessageService);
  private readonly router = inject(Router);
  private readonly spaceMembersService = inject(SpaceMembersService);
  private readonly fb = inject(NonNullableFormBuilder);

  constructor() {
    this.candidateForm = this.fb.group({
      password: new FormControl<string>('', Validators.required),
    }) as FormGroup<JoinSpaceAsCandidateForm>;
    this.advisorForm = this.fb.group({
      password: new FormControl<string>('', Validators.required),
      maxAdvisableTasks: new FormControl<number>(5, [Validators.max(100), Validators.min(0)]),
    }) as FormGroup<JoinSpaceAsAdvisorForm>;
  }

  ngOnChanges(changes: SimpleChanges<SpaceDetailComponent>) {
    if (changes['space']) {
      this.candidateForm.reset();
      this.advisorForm.reset();
    }
  }

  isInvalid(controlName: string) {
    const control = this.candidateForm.get(controlName);
    return control?.invalid && (control.touched || this.candidateFormSubmitted);
  }

  submitAdvisorForm() {
    this.advisorFormSubmitted = true;
    if (this.advisorForm.valid) {
      const space = this.space();
      if (space != undefined) {
        const joinSpaceRequest: JoinSpaceRequest = {
          spaceId: space.id,
          password: this.advisorForm.controls.password.value,
          role: JoinSpaceRole.Advisor,
          maxAdvisableTasks: this.advisorForm.controls.maxAdvisableTasks.value,
        };
        this.joinSpace(joinSpaceRequest);
      }
    }
  }

  submitCandidateForm() {
    this.candidateFormSubmitted = true;
    if (this.candidateForm.valid) {
      const space = this.space();
      if (space != undefined) {
        const joinSpaceRequest: JoinSpaceRequest = {
          spaceId: space.id,
          password: this.candidateForm.controls.password.value,
          role: JoinSpaceRole.Candidate,
        };
        this.joinSpace(joinSpaceRequest);
      }
    }
  }

  private joinSpace(joinSpaceRequest: JoinSpaceRequest) {
    const space = this.space();
    if (space != undefined) {
      this.spaceMembersService.joinSpace(joinSpaceRequest).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Space joined',
            detail: 'Successfully joined space',
          });
          this.router.navigate(['spaces', space.id], {
            state: { spaceId: space.id },
          });
        },
      });
    }
  }
}
