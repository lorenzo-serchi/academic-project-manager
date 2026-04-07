import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AssignmentTopicsComponent } from './assignment-topics.component';

describe('AssignmentTopicsComponent', () => {
  let component: AssignmentTopicsComponent;
  let fixture: ComponentFixture<AssignmentTopicsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AssignmentTopicsComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(AssignmentTopicsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
