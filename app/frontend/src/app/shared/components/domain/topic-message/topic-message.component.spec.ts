import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TopicMessageComponent } from './topic-message.component';

describe('TopicMessageComponent', () => {
  let component: TopicMessageComponent;
  let fixture: ComponentFixture<TopicMessageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TopicMessageComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(TopicMessageComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
