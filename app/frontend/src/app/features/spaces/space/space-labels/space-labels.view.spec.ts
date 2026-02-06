/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceLabelsView } from './space-labels.view';

describe('SpaceLabelsComponent', () => {
  let component: SpaceLabelsView;
  let fixture: ComponentFixture<SpaceLabelsView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceLabelsView],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceLabelsView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
