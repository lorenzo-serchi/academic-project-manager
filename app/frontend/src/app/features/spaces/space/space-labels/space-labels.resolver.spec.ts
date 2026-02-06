/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';
import { ResolveFn } from '@angular/router';

import { spaceLabelsResolver } from './space-labels.resolver';
import { LabelSummary } from '../../../../shared/dto/label/label-summary';

describe('spaceLabelsResolver', () => {
  const executeResolver: ResolveFn<LabelSummary[]> = (...resolverParameters) =>
    TestBed.runInInjectionContext(() => spaceLabelsResolver(...resolverParameters));

  beforeEach(() => {
    TestBed.configureTestingModule({});
  });

  it('should be created', () => {
    expect(executeResolver).toBeTruthy();
  });
});
