import { TestBed } from '@angular/core/testing';

import { RequestStatusMapper } from './request-status.mapper';

describe('RequestStatusMapper', () => {
  let service: RequestStatusMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(RequestStatusMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
