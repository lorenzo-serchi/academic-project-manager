/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ForbiddenView } from './forbidden-view.component';

describe('ForbiddenComponent', () => {
  let component: ForbiddenView;
  let fixture: ComponentFixture<ForbiddenView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ForbiddenView],
    }).compileComponents();

    fixture = TestBed.createComponent(ForbiddenView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
