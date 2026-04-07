import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AssignmentResourcesComponent } from './assignment-resources.component';

describe('AssignmentResourcesComponent', () => {
  let component: AssignmentResourcesComponent;
  let fixture: ComponentFixture<AssignmentResourcesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AssignmentResourcesComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(AssignmentResourcesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
