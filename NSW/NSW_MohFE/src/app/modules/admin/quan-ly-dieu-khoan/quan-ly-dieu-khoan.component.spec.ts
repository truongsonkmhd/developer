import { ComponentFixture, TestBed } from '@angular/core/testing';

import { QuanLyDieuKhoanComponent } from './quan-ly-dieu-khoan.component';

describe('QuanLyDieuKhoanComponent', () => {
  let component: QuanLyDieuKhoanComponent;
  let fixture: ComponentFixture<QuanLyDieuKhoanComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [QuanLyDieuKhoanComponent]
    });
    fixture = TestBed.createComponent(QuanLyDieuKhoanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
