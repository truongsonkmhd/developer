import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DanhSachHoSoDuocChiaSeComponent } from './danh-sach-ho-so-duoc-chia-se.component';

describe('DanhSachTheoDoiHoSoComponent', () => {
  let component: DanhSachHoSoDuocChiaSeComponent;
  let fixture: ComponentFixture<DanhSachHoSoDuocChiaSeComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [DanhSachHoSoDuocChiaSeComponent]
    });
    fixture = TestBed.createComponent(DanhSachHoSoDuocChiaSeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
