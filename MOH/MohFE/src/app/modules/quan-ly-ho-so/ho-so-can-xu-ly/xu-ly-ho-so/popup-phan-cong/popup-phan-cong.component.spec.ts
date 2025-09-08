import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupPhanCongComponent } from './popup-phan-cong.component';

describe('PopupPhanCongComponent', () => {
  let component: PopupPhanCongComponent;
  let fixture: ComponentFixture<PopupPhanCongComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupPhanCongComponent]
    });
    fixture = TestBed.createComponent(PopupPhanCongComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
