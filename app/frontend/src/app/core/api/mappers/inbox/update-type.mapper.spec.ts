import { TestBed } from '@angular/core/testing';

import { UpdateTypeMapper } from './update-type.mapper';

describe('UpdateTypeMapper', () => {
  let service: UpdateTypeMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(UpdateTypeMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
