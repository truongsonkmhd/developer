import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DetailNhomNguoiDungComponent } from './detail-nhom-nguoi-dung.component';

describe('DetailNhomNguoiDungComponent', () => {
  let component: DetailNhomNguoiDungComponent;
  let fixture: ComponentFixture<DetailNhomNguoiDungComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [DetailNhomNguoiDungComponent]
    });
    fixture = TestBed.createComponent(DetailNhomNguoiDungComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
