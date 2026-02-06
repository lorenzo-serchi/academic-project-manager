/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, OnInit } from '@angular/core';
import { TableModule } from 'primeng/table';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { SpaceMembersService } from '../../../../core/services/space-members/space-members.service';
import { UserCardComponent } from '../../../../shared/components/user-card/user-card.component';
import { ActivatedRoute } from '@angular/router';
import { DatePipe } from '@angular/common';
import { Fieldset } from 'primeng/fieldset';
import { SpaceMember } from '../../../../shared/model/space-member/space-member';
import { SpaceRole } from '../../../../shared/model/space-member/space-role';
import { Page } from '../../../../shared/model/page';

@Component({
  selector: 'app-space-members',
  imports: [TableModule, InfiniteScrollDirective, UserCardComponent, DatePipe, Fieldset],
  templateUrl: './space-members.view.html',
  styleUrl: './space-members.view.css',
})
export class SpaceMembersView implements OnInit {
  spaceId = '';
  candidates: SpaceMember[] = [];
  advisors: SpaceMember[] = [];
  private candidatesCursor: string | undefined;
  private advisorCursor: string | undefined;
  private readonly spaceMembersService = inject(SpaceMembersService);
  private readonly route = inject(ActivatedRoute);

  ngOnInit(): void {
    this.spaceId = this.route.snapshot.parent?.paramMap.get('id') ?? '';
    if (!this.spaceId) throw new Error('Space id not found');
    this.spaceMembersService
      .listSpaceMembers({
        space_id_in: [this.spaceId],
        space_role: SpaceRole.Candidate,
      })
      .subscribe({
        next: (page: Page<SpaceMember>) => {
          this.candidates = page.data;
          this.candidatesCursor = page.nextCursor;
        },
      });
    this.spaceMembersService
      .listSpaceMembers({
        space_id_in: [this.spaceId],
        space_role: SpaceRole.Advisor,
      })
      .subscribe({
        next: (page: Page<SpaceMember>) => {
          this.advisors = page.data;
          this.advisorCursor = page.nextCursor;
        },
      });
  }

  loadMoreCandidates() {
    if (this.candidatesCursor) {
      this.spaceMembersService
        .listSpaceMembers({
          space_id_in: [this.spaceId],
          space_role: SpaceRole.Candidate,
        })
        .subscribe({
          next: (page: Page<SpaceMember>) => {
            this.candidates = [...this.candidates, ...(page.data ?? [])];
            this.candidatesCursor = page.nextCursor;
          },
        });
    }
  }

  loadMoreAdvisors() {
    if (this.advisorCursor) {
      this.spaceMembersService
        .listSpaceMembers({
          space_id_in: [this.spaceId],
          space_role: SpaceRole.Advisor,
        })
        .subscribe({
          next: (page: Page<SpaceMember>) => {
            this.advisors = [...this.advisors, ...(page.data ?? [])];
            this.advisorCursor = page.nextCursor;
          },
        });
    }
  }
}
