/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceFaqsView } from './space-faqs.view';

describe('SpaceFaqsComponent', () => {
  let component: SpaceFaqsView;
  let fixture: ComponentFixture<SpaceFaqsView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceFaqsView],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceFaqsView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
