import { TestBed } from '@angular/core/testing';

import { InboxMapper } from './inbox.mapper';

describe('InboxMapper', () => {
  let service: InboxMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(InboxMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
