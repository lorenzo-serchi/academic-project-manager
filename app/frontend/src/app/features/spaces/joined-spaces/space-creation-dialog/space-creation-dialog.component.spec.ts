import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceCreationDialogComponent } from './space-creation-dialog.component';

describe('SpaceCreationDialogComponent', () => {
  let component: SpaceCreationDialogComponent;
  let fixture: ComponentFixture<SpaceCreationDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceCreationDialogComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceCreationDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
