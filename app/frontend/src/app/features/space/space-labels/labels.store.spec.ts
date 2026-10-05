import { TestBed } from '@angular/core/testing';

import SpaceLabelsStore from './space-labels-store.service';

describe('LabelsStore', () => {
  let service: SpaceLabelsStore;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SpaceLabelsStore);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
