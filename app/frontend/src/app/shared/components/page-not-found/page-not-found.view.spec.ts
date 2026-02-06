/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PageNotFoundView } from './page-not-found-view.component';

describe('PageNotFoundComponent', () => {
  let component: PageNotFoundView;
  let fixture: ComponentFixture<PageNotFoundView>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PageNotFoundView],
    }).compileComponents();

    fixture = TestBed.createComponent(PageNotFoundView);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
