import { TestBed } from '@angular/core/testing';

import { ResourceCommentService } from './resource-comment.service';

describe('ResourceCommentService', () => {
  let service: ResourceCommentService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ResourceCommentService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
