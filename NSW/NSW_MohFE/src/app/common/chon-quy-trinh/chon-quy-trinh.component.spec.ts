import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ChonQuyTrinhComponent } from './chon-quy-trinh.component';

describe('ChonQuyTrinhComponent', () => {
  let component: ChonQuyTrinhComponent;
  let fixture: ComponentFixture<ChonQuyTrinhComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ChonQuyTrinhComponent]
    });
    fixture = TestBed.createComponent(ChonQuyTrinhComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
