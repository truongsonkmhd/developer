import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DanhSachHoSoDangThuHoiComponent } from './danh-sach-ho-so-dang-thu-hoi.component';

describe('DanhSachHoSoDangThuHoiComponent', () => {
  let component: DanhSachHoSoDangThuHoiComponent;
  let fixture: ComponentFixture<DanhSachHoSoDangThuHoiComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [DanhSachHoSoDangThuHoiComponent]
    });
    fixture = TestBed.createComponent(DanhSachHoSoDangThuHoiComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
