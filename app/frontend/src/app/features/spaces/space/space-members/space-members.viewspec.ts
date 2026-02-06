/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import SpaceMembersView from './space-members.view';

describe('SpaceMembersPage', () => {
  let component: SpaceMembersView;
  let fixture: ComponentFixture<SpaceMembersView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceMembersView],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceMembersView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
