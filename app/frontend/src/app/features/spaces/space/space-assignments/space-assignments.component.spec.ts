import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceAssignmentsComponent } from './space-assignments.component';

describe('SpaceAssignmentsComponent', () => {
  let component: SpaceAssignmentsComponent;
  let fixture: ComponentFixture<SpaceAssignmentsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceAssignmentsComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceAssignmentsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
