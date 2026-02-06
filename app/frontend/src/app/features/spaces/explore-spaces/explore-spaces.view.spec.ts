/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ExploreSpacesView } from './explore-spaces.view';

describe('ExploreSpacesComponent', () => {
  let component: ExploreSpacesView;
  let fixture: ComponentFixture<ExploreSpacesView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ExploreSpacesView],
    }).compileComponents();

    fixture = TestBed.createComponent(ExploreSpacesView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
