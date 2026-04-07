import { TestBed } from '@angular/core/testing';

import { PrimeNgResourceIconMapper } from './prime-ng-resource-icon-mapper.service';

describe('PrimeNgResourceIconMapper', () => {
  let service: PrimeNgResourceIconMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PrimeNgResourceIconMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
