import { ComponentFixture, TestBed } from '@angular/core/testing';

import { XuLyHoSoDangDieuChinhComponent } from './xu-ly-ho-so-dang-dieu-chinh.component';

describe('XuLyHoSoDangDieuChinhComponent', () => {
  let component: XuLyHoSoDangDieuChinhComponent;
  let fixture: ComponentFixture<XuLyHoSoDangDieuChinhComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [XuLyHoSoDangDieuChinhComponent]
    });
    fixture = TestBed.createComponent(XuLyHoSoDangDieuChinhComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
