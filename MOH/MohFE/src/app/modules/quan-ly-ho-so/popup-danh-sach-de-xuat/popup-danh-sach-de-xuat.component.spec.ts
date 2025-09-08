import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupDanhSachDeXuatComponent } from './popup-danh-sach-de-xuat.component';

describe('PopupDanhSachDeXuatComponent', () => {
  let component: PopupDanhSachDeXuatComponent;
  let fixture: ComponentFixture<PopupDanhSachDeXuatComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupDanhSachDeXuatComponent]
    });
    fixture = TestBed.createComponent(PopupDanhSachDeXuatComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
