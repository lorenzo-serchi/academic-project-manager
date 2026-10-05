import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpaceSettingsDialogComponent } from './space-settings-dialog.component';

describe('SpaceSettingsDialogComponent', () => {
  let component: SpaceSettingsDialogComponent;
  let fixture: ComponentFixture<SpaceSettingsDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpaceSettingsDialogComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(SpaceSettingsDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
