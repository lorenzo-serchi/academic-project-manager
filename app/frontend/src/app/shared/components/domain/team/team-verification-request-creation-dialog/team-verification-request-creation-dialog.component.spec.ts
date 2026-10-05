import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeamVerificationRequestCreationDialogComponent } from './team-verification-request-creation-dialog.component';

describe('TeamVerificationRequestCreationDialogComponent', () => {
  let component: TeamVerificationRequestCreationDialogComponent;
  let fixture: ComponentFixture<TeamVerificationRequestCreationDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeamVerificationRequestCreationDialogComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(TeamVerificationRequestCreationDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
