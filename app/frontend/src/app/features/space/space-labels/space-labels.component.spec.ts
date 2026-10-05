/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceLabelsComponent } from './space-labels.component';

describe('SpaceLabelsComponent', () => {
  let component: SpaceLabelsComponent;
  let fixture: ComponentFixture<SpaceLabelsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceLabelsComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceLabelsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
