import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeamCreationDialogComponent } from './team-creation-dialog.component';

describe('TeamCreationDialogComponent', () => {
  let component: TeamCreationDialogComponent;
  let fixture: ComponentFixture<TeamCreationDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeamCreationDialogComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(TeamCreationDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
