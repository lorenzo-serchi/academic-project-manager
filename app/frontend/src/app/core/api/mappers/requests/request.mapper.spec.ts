import { TestBed } from '@angular/core/testing';

import { RequestMapper } from './request.mapper';

describe('RequestMapper', () => {
  let service: RequestMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(RequestMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
