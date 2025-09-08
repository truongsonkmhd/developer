import { ComponentFixture, TestBed } from '@angular/core/testing';

import { XuLyHoSoDangThuHoiComponent } from './xu-ly-ho-so-dang-thu-hoi.component';

describe('XuLyHoSoDangThuHoiComponent', () => {
  let component: XuLyHoSoDangThuHoiComponent;
  let fixture: ComponentFixture<XuLyHoSoDangThuHoiComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [XuLyHoSoDangThuHoiComponent]
    });
    fixture = TestBed.createComponent(XuLyHoSoDangThuHoiComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
