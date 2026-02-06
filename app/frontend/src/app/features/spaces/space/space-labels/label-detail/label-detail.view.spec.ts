/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LabelDetailView } from './label-detail.view';

describe('LabelDetailView', () => {
  let component: LabelDetailView;
  let fixture: ComponentFixture<LabelDetailView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LabelDetailView],
    }).compileComponents();

    fixture = TestBed.createComponent(LabelDetailView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
