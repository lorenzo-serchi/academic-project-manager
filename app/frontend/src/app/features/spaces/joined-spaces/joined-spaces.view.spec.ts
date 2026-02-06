/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { JoinedSpacesView } from './joined-spaces.view';

describe('JoinedSpacesView', () => {
  let component: JoinedSpacesView;
  let fixture: ComponentFixture<JoinedSpacesView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [JoinedSpacesView],
    }).compileComponents();

    fixture = TestBed.createComponent(JoinedSpacesView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
