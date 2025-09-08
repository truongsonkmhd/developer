import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DanhSachHoSoGuiDeXuatComponent } from './danh-sach-ho-so-gui-de-xuat.component';

describe('DanhSachHoSoGuiDeXuatComponent', () => {
  let component: DanhSachHoSoGuiDeXuatComponent;
  let fixture: ComponentFixture<DanhSachHoSoGuiDeXuatComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [DanhSachHoSoGuiDeXuatComponent]
    });
    fixture = TestBed.createComponent(DanhSachHoSoGuiDeXuatComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
