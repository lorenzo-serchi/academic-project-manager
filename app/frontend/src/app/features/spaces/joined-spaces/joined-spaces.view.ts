/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Card } from 'primeng/card';
import { Component, inject, input, OnInit, signal } from '@angular/core';
import { Button, ButtonDirective } from 'primeng/button';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { RolesService } from '../../../core/services/roles/roles.service';
import { SpacesService } from '../../../core/services/spaces/spaces.service';
import { Page } from '../../../shared/model/page';
import { Space } from '../../../shared/model/space/space';

@Component({
  selector: 'app-joined-spaces',
  imports: [Card, Button, ButtonDirective, RouterLink],
  templateUrl: './joined-spaces.view.html',
  styleUrl: './joined-spaces.view.css',
})
export class JoinedSpacesView implements OnInit {
  spacesInitialPage = input.required<Page<Space>>();
  joinedSpaces = signal<Space[]>([]);
  rolesService = inject(RolesService);
  private spacesCursor: string | undefined;
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly spacesService = inject(SpacesService);

  ngOnInit() {
    this.joinedSpaces.set(this.spacesInitialPage().data);
    this.spacesCursor = this.spacesInitialPage().nextCursor;
  }

  viewSpace(space: Space) {
    this.router.navigate(['spaces', space.id]);
  }

  createSpace() {
    //TODO
    console.log('navigating to create spaces');
  }
}
