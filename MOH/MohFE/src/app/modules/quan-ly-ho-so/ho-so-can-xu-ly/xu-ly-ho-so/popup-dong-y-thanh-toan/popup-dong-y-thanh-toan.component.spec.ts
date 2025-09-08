import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupDongYThanhToanComponent } from './popup-dong-y-thanh-toan.component';

describe('PopupDongYThanhToanComponent', () => {
  let component: PopupDongYThanhToanComponent;
  let fixture: ComponentFixture<PopupDongYThanhToanComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupDongYThanhToanComponent]
    });
    fixture = TestBed.createComponent(PopupDongYThanhToanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
