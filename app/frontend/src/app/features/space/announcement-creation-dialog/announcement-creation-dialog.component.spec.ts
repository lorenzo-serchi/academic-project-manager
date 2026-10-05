import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AnnouncementCreationDialogComponent } from './announcement-creation-dialog.component';

describe('AnnouncementCreationDialogComponent', () => {
  let component: AnnouncementCreationDialogComponent;
  let fixture: ComponentFixture<AnnouncementCreationDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AnnouncementCreationDialogComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(AnnouncementCreationDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
