import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupTaoThanhToanComponent } from './popup-tao-thanh-toan.component';

describe('PopupTaoThanhToanComponent', () => {
  let component: PopupTaoThanhToanComponent;
  let fixture: ComponentFixture<PopupTaoThanhToanComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupTaoThanhToanComponent]
    });
    fixture = TestBed.createComponent(PopupTaoThanhToanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
