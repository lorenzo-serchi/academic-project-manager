/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceHomeView } from './space-home.view';

describe('SpaceHomeView', () => {
  let component: SpaceHomeView;
  let fixture: ComponentFixture<SpaceHomeView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceHomeView],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceHomeView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
