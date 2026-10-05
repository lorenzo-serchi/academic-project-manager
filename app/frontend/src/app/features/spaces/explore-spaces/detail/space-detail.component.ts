/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, effect, inject, input } from '@angular/core';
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
import { DatePipe } from '@angular/common';
import { Fieldset } from 'primeng/fieldset';
import { InputNumber } from 'primeng/inputnumber';
import { UserCardComponent } from '../../../../shared/components/util/user-card/user-card.component';
import { Space } from '../../../../types/domain/space/space';
import { SpaceMemberCreationCommand } from '../../../../api/services/space-member/command/space-member-creation-command';
import { SpaceJoinRole } from '../../../../api/services/space-member/command/space-join-role';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { ChipComponent } from '../../../../shared/components/util/chip/chip.component';
import { ErrorType } from '../../../../types/error-type';
import { LoggedOutBannerComponent } from '../../../../shared/components/util/logged-out-panel/logged-out-banner.component';
import { BannerComponent } from '../../../../shared/components/util/banner/banner.component';
import { SpaceMemberService } from '../../../../api/services/space-member/space-member.service';
import { RoleService } from '../../../../core/services/auth/roles/role.service';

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
    ChipComponent,
    LoggedOutBannerComponent,
    BannerComponent,
    RouterLink,
  ],
  templateUrl: './space-detail.component.html',
  styleUrl: './space-detail.component.css',
})
export class SpaceDetailComponent {
  public readonly space = input<Space | undefined>(undefined);
  protected readonly MaterialSymbol = MaterialSymbol;
  protected readonly candidateForm: FormGroup<JoinSpaceAsCandidateForm>;
  protected candidateFormSubmitted = false;
  protected readonly advisorForm: FormGroup<JoinSpaceAsAdvisorForm>;
  protected advisorFormSubmitted = false;
  protected readonly userCanJoin = computed(() => this.space()?.capabilities?.canJoin?.value);
  protected readonly userMustAuthenticate = computed(() =>
    this.space()?.capabilities?.canJoin?.denialReasons?.some(
      r => r.type === ErrorType.Unauthorized,
    ),
  );
  protected readonly cannotJoinBecauseOfLockedSpace = computed(() =>
    this.space()?.capabilities?.canJoin?.denialReasons?.some(
      r => r.type === ErrorType.SpaceMemberNotCreatableInLockedSpace,
    ),
  );
  private readonly spaceMemberService = inject(SpaceMemberService);
  private readonly roleService = inject(RoleService);
  protected readonly userCanViewSpace = computed(() => this.roleService.isAdmin());
  private readonly messageService = inject(MessageService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  constructor() {
    this.candidateForm = this.fb.group({
      password: new FormControl<string>('', Validators.required),
    }) as FormGroup<JoinSpaceAsCandidateForm>;
    this.advisorForm = this.fb.group({
      password: new FormControl<string>('', Validators.required),
      maxAdvisableTasks: new FormControl<number>(5, [Validators.max(100), Validators.min(0)]),
    }) as FormGroup<JoinSpaceAsAdvisorForm>;
    effect(() => {
      this.space();
      this.candidateForm.reset();
      this.advisorForm.reset();
    });
  }

  protected submitAdvisorForm(): void {
    this.advisorFormSubmitted = true;
    if (this.advisorForm.valid) {
      const space = this.space();
      if (space == undefined) {
        console.warn('Space is not set');
      } else {
        const joinSpaceRequest: SpaceMemberCreationCommand = {
          spaceId: space.id,
          password: this.advisorForm.controls.password.value,
          role: SpaceJoinRole.Advisor,
          activeAdvisoriesLimit: this.advisorForm.controls.maxAdvisableTasks.value,
        };
        this.joinSpace(joinSpaceRequest);
      }
    }
  }

  protected submitCandidateForm(): void {
    this.candidateFormSubmitted = true;
    if (this.candidateForm.valid) {
      const space = this.space();
      if (space != undefined) {
        const joinSpaceRequest: SpaceMemberCreationCommand = {
          spaceId: space.id,
          password: this.candidateForm.controls.password.value,
          role: SpaceJoinRole.Candidate,
        };
        this.joinSpace(joinSpaceRequest);
      }
    }
  }

  private joinSpace(spaceMemberCreationCmd: SpaceMemberCreationCommand): void {
    const space = this.space();
    if (space != undefined) {
      this.spaceMemberService.createSpaceMember(spaceMemberCreationCmd).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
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
