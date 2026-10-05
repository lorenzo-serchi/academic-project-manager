import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ResourceCommentComponent } from './resource-comment.component';

describe('ResourceCommentComponent', () => {
  let component: ResourceCommentComponent;
  let fixture: ComponentFixture<ResourceCommentComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ResourceCommentComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(ResourceCommentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
