import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DanhSachHoSoDangDieuChinhComponent } from './danh-sach-ho-so-dang-dieu-chinh.component';

describe('DanhSachHoSoDangDieuChinhComponent', () => {
  let component: DanhSachHoSoDangDieuChinhComponent;
  let fixture: ComponentFixture<DanhSachHoSoDangDieuChinhComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [DanhSachHoSoDangDieuChinhComponent]
    });
    fixture = TestBed.createComponent(DanhSachHoSoDangDieuChinhComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
