import { TestBed } from '@angular/core/testing';

import { LabelsNavigatorService } from './labels-navigator.service';

describe('LabelsNavigatorService', () => {
  let service: LabelsNavigatorService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(LabelsNavigatorService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
