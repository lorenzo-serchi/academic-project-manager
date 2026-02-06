/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LayoutView } from './layout.view';

describe('LayoutComponent', () => {
  let component: LayoutView;
  let fixture: ComponentFixture<LayoutView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LayoutView],
    }).compileComponents();

    fixture = TestBed.createComponent(LayoutView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
