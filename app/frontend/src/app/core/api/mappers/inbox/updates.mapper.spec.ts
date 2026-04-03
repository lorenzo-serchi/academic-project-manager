import { TestBed } from '@angular/core/testing';

import { UpdateMapper } from './update-mapper.service';

describe('UpdateMapper', () => {
  let service: UpdateMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(UpdateMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
