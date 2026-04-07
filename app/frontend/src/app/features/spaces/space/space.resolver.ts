/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ResolveFn } from '@angular/router';
import { inject } from '@angular/core';
import { SpacesService } from '../../../core/services/spaces/spaces.service';
import { Space } from '../../../shared/model/space/space';

export const spaceResolver: ResolveFn<Space> = route => {
  const spacesService = inject(SpacesService);
  // FIXME: find a more robust way to handle 'null'
  const spaceId = route.paramMap.get('id') ?? '';
  return spacesService.getSpace(spaceId);
};
