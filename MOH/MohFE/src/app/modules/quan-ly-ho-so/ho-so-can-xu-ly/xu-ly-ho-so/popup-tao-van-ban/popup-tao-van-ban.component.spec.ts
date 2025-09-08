import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupTaoVanBanComponent } from './popup-tao-van-ban.component';

describe('PopupTaoVanBanComponent', () => {
  let component: PopupTaoVanBanComponent;
  let fixture: ComponentFixture<PopupTaoVanBanComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupTaoVanBanComponent]
    });
    fixture = TestBed.createComponent(PopupTaoVanBanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
