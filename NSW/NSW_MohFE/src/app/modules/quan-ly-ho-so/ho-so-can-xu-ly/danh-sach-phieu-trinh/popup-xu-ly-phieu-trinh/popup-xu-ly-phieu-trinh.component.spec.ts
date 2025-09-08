import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupXuLyPhieuTrinhComponent } from './popup-xu-ly-phieu-trinh.component';

describe('PopupXuLyPhieuTrinhComponent', () => {
  let component: PopupXuLyPhieuTrinhComponent;
  let fixture: ComponentFixture<PopupXuLyPhieuTrinhComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupXuLyPhieuTrinhComponent]
    });
    fixture = TestBed.createComponent(PopupXuLyPhieuTrinhComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
