import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupCapGiayPhepBytComponent } from './popup-cap-giay-phep.byt.component';

describe('PopupCapGiayPhepBytComponent', () => {
  let component: PopupCapGiayPhepBytComponent;
  let fixture: ComponentFixture<PopupCapGiayPhepBytComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupCapGiayPhepBytComponent]
    });
    fixture = TestBed.createComponent(PopupCapGiayPhepBytComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
