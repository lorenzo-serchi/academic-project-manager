/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceTeamsComponent } from './space-teams.component';

describe('SpaceTeamsComponent', () => {
  let component: SpaceTeamsComponent;
  let fixture: ComponentFixture<SpaceTeamsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceTeamsComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceTeamsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
