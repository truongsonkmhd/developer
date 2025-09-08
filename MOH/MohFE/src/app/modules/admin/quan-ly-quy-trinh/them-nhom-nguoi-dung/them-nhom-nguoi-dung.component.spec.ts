import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ThemNhomNguoiDungComponent } from './them-nhom-nguoi-dung.component';

describe('ThemNhomNguoiDungComponent', () => {
  let component: ThemNhomNguoiDungComponent;
  let fixture: ComponentFixture<ThemNhomNguoiDungComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ThemNhomNguoiDungComponent]
    });
    fixture = TestBed.createComponent(ThemNhomNguoiDungComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
