/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ProjectView } from './project-view.component';

describe('ProjectComponent', () => {
  let component: ProjectView;
  let fixture: ComponentFixture<ProjectView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProjectView],
    }).compileComponents();

    fixture = TestBed.createComponent(ProjectView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
