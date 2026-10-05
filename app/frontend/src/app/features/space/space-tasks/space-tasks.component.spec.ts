/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceTasksComponent } from './space-tasks.component';

describe('SpaceTasksComponent', () => {
  let component: SpaceTasksComponent;
  let fixture: ComponentFixture<SpaceTasksComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceTasksComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceTasksComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
