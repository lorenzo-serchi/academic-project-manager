/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject } from '@angular/core';
import { ResolveFn } from '@angular/router';
import { SpacesService } from '../../../core/services/spaces/spaces.service';
import { Page } from '../../../shared/model/page';
import { SpaceSummary } from '../../../shared/model/space/space-summary';

export const joinedSpacesResolver: ResolveFn<Page<SpaceSummary>> = () => {
  const spacesService = inject(SpacesService);
  return spacesService.listSpaces({ member: true });
};
