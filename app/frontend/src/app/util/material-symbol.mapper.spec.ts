import { TestBed } from '@angular/core/testing';

import { MaterialSymbolMapper } from './material-symbol-mapper.service';

describe('MaterialSymbolMapper', () => {
  let service: MaterialSymbolMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(MaterialSymbolMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
