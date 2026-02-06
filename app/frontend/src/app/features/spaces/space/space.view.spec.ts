/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceView } from './space.view';

describe('SpaceHomeComponent', () => {
  let component: SpaceView;
  let fixture: ComponentFixture<SpaceView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceView],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
