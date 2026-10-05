import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LabelTreeComponent } from './label-tree.component';

describe('LabelTreeComponent', () => {
  let component: LabelTreeComponent;
  let fixture: ComponentFixture<LabelTreeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LabelTreeComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(LabelTreeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
