/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, OnInit } from '@angular/core';
import { TableModule } from 'primeng/table';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { UserCardComponent } from '../../../shared/components/util/user-card/user-card.component';
import { ActivatedRoute } from '@angular/router';
import { DatePipe } from '@angular/common';
import { Fieldset } from 'primeng/fieldset';
import { SpaceMember } from '../../../types/domain/space-member/space-member';
import { SpaceRole } from '../../../types/domain/space-member/space-role';
import { Page } from '../../../types/page';
import { SpaceMemberService } from '../../../api/services/space-member/space-member.service';
import { SpaceMemberListOptionalField } from '../../../api/services/space-member/query/space-member-list-optional-field';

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
  private readonly spaceMemberService = inject(SpaceMemberService);
  private readonly route = inject(ActivatedRoute);

  ngOnInit(): void {
    this.spaceId = this.route.snapshot.parent?.paramMap.get('id') ?? '';
    if (!this.spaceId) throw new Error('Space id not found');
    this.spaceMemberService
      .listSpaceMembers({
        spaceIdIn: [this.spaceId],
        spaceRole: SpaceRole.Candidate,
        fieldsToInclude: [SpaceMemberListOptionalField.User],
      })
      .subscribe({
        next: (page: Page<SpaceMember>) => {
          this.candidates = page.items;
          this.candidatesCursor = page.nextCursor;
        },
      });
    this.spaceMemberService
      .listSpaceMembers({
        spaceIdIn: [this.spaceId],
        spaceRole: SpaceRole.Advisor,
        fieldsToInclude: [SpaceMemberListOptionalField.User],
      })
      .subscribe({
        next: (page: Page<SpaceMember>) => {
          this.advisors = page.items;
          this.advisorCursor = page.nextCursor;
        },
      });
  }

  loadMoreCandidates() {
    if (this.candidatesCursor) {
      this.spaceMemberService
        .listSpaceMembers({
          spaceIdIn: [this.spaceId],
          spaceRole: SpaceRole.Candidate,
          fieldsToInclude: [SpaceMemberListOptionalField.User],
        })
        .subscribe({
          next: (page: Page<SpaceMember>) => {
            this.candidates = [...this.candidates, ...(page.items ?? [])];
            this.candidatesCursor = page.nextCursor;
          },
        });
    }
  }

  loadMoreAdvisors() {
    if (this.advisorCursor) {
      this.spaceMemberService
        .listSpaceMembers({
          spaceIdIn: [this.spaceId],
          spaceRole: SpaceRole.Advisor,
          fieldsToInclude: [SpaceMemberListOptionalField.User],
        })
        .subscribe({
          next: (page: Page<SpaceMember>) => {
            this.advisors = [...this.advisors, ...(page.items ?? [])];
            this.advisorCursor = page.nextCursor;
          },
        });
    }
  }
}
