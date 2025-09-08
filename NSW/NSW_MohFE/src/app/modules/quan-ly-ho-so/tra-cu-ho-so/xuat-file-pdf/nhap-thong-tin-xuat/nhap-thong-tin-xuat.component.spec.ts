import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupNhapThongTinXuatBCAComponent } from './nhap-thong-tin-xuat.component';

describe('PopupNhapThongTinXuatBCAComponent', () => {
  let component: PopupNhapThongTinXuatBCAComponent;
  let fixture: ComponentFixture<PopupNhapThongTinXuatBCAComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupNhapThongTinXuatBCAComponent]
    });
    fixture = TestBed.createComponent(PopupNhapThongTinXuatBCAComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
