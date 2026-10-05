import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LoggedOutBannerComponent } from './logged-out-banner.component';

describe('LoggedOutBannerComponent', () => {
  let component: LoggedOutBannerComponent;
  let fixture: ComponentFixture<LoggedOutBannerComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoggedOutBannerComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(LoggedOutBannerComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
