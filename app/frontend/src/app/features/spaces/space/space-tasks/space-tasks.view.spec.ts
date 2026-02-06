/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceTasksView } from './space-tasks.view';

describe('SpaceTasksPage', () => {
  let component: SpaceTasksView;
  let fixture: ComponentFixture<SpaceTasksView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceTasksView],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceTasksView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
