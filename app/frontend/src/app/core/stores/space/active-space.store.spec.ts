import { TestBed } from '@angular/core/testing';

import { ActiveSpaceStore } from './active-space.store';

describe('ActiveSpaceStore', () => {
  let service: ActiveSpaceStore;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ActiveSpaceStore);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
