import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupXacNhanThanhToanComponent } from './popup-xac-nhan-thanh-toan.component';

describe('PopupXacNhanThanhToanComponent', () => {
  let component: PopupXacNhanThanhToanComponent;
  let fixture: ComponentFixture<PopupXacNhanThanhToanComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupXacNhanThanhToanComponent]
    });
    fixture = TestBed.createComponent(PopupXacNhanThanhToanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
