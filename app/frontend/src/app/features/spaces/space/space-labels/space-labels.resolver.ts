/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ResolveFn } from '@angular/router';
import { inject } from '@angular/core';
import { LabelsService } from '../../../../core/services/labels/labels.service';
import { map } from 'rxjs';
import { LabelSummary } from '../../../../shared/model/label/label-summary';
import { LabelField } from '../../../../shared/model/label/label-field';

export const spaceLabelsResolver: ResolveFn<LabelSummary[]> = route => {
  const labelsService = inject(LabelsService);
  const spaceId = route.parent?.paramMap.get('id');
  if (!spaceId) throw new Error('Missing route param: id');
  return labelsService
    .listLabels({
      space_id: spaceId,
      limit: LabelsService.maxLabelsInSpace,
      has_parent: false,
      include: [LabelField.ChildrenLabels],
    })
    .pipe(map(labelsPage => labelsPage.data ?? []));
};
