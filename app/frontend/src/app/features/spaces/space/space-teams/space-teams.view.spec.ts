/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceTeamsView } from './space-teams.view';

describe('SpaceTeamsPage', () => {
  let component: SpaceTeamsView;
  let fixture: ComponentFixture<SpaceTeamsView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceTeamsView],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceTeamsView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
