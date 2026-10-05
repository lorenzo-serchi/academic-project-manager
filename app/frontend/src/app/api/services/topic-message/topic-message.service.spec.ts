import { TestBed } from '@angular/core/testing';

import { TopicMessageService } from './topic-message.service';

describe('TopicMessageService', () => {
  let service: TopicMessageService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TopicMessageService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
