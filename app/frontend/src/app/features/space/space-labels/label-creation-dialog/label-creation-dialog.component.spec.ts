import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LabelCreationDialogComponent } from './label-creation-dialog.component';

describe('LabelCreationDialogComponent', () => {
  let component: LabelCreationDialogComponent;
  let fixture: ComponentFixture<LabelCreationDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LabelCreationDialogComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(LabelCreationDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
