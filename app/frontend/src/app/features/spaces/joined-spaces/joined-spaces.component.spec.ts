/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { JoinedSpacesComponent } from './joined-spaces.component';

describe('JoinedSpacesComponent', () => {
  let component: JoinedSpacesComponent;
  let fixture: ComponentFixture<JoinedSpacesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [JoinedSpacesComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(JoinedSpacesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
