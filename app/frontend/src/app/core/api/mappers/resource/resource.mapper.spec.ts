import { TestBed } from '@angular/core/testing';

import { ResourceMapper } from './resource.mapper';

describe('ResourceMapper', () => {
  let service: ResourceMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ResourceMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
