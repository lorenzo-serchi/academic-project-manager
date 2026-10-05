/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TestBed } from '@angular/core/testing';
import { ResolveFn } from '@angular/router';

import { spaceMembersResolver } from './space-members.resolver';
import { SpaceMemberSummary } from '../../../../shared/dto/space-member/space-member-summary';

describe('spaceMembersResolver', () => {
  const executeResolver: ResolveFn<SpaceMemberSummary[]> = (...resolverParameters) =>
    TestBed.runInInjectionContext(() => spaceMembersResolver(...resolverParameters));

  beforeEach(() => {
    TestBed.configureTestingModule({});
  });

  it('should be created', () => {
    expect(executeResolver).toBeTruthy();
  });
});
