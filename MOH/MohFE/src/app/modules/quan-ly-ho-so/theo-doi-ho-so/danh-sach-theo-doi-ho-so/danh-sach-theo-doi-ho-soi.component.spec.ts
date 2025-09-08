import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DanhSachTheoDoiHoSoComponent } from './danh-sach-theo-doi-ho-so.component';

describe('DanhSachTheoDoiHoSoComponent', () => {
  let component: DanhSachTheoDoiHoSoComponent;
  let fixture: ComponentFixture<DanhSachTheoDoiHoSoComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [DanhSachTheoDoiHoSoComponent]
    });
    fixture = TestBed.createComponent(DanhSachTheoDoiHoSoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
