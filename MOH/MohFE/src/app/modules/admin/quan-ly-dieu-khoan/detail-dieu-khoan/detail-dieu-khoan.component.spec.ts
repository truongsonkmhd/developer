import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DetailDieuKhoanComponent } from './detail-dieu-khoan.component';

describe('DetailDieuKhoanComponent', () => {
  let component: DetailDieuKhoanComponent;
  let fixture: ComponentFixture<DetailDieuKhoanComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [DetailDieuKhoanComponent]
    });
    fixture = TestBed.createComponent(DetailDieuKhoanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
