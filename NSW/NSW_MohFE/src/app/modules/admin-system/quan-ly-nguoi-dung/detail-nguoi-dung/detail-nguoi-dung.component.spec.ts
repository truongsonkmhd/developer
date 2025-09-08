import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DetailNguoiDungComponent } from './detail-nguoi-dung.component';

describe('DetailNguoiDungComponent', () => {
  let component: DetailNguoiDungComponent;
  let fixture: ComponentFixture<DetailNguoiDungComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [DetailNguoiDungComponent]
    });
    fixture = TestBed.createComponent(DetailNguoiDungComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
