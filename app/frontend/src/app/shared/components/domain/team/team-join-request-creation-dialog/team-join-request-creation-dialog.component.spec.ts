import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeamJoinRequestCreationDialogComponent } from './team-join-request-creation-dialog.component';

describe('TeamJoinRequestCreationDialogComponent', () => {
  let component: TeamJoinRequestCreationDialogComponent;
  let fixture: ComponentFixture<TeamJoinRequestCreationDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeamJoinRequestCreationDialogComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(TeamJoinRequestCreationDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
