import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupXuLyVanBanComponent } from './popup-xu-ly-van-ban.component';

describe('PopupXuLyVanBanComponent', () => {
  let component: PopupXuLyVanBanComponent;
  let fixture: ComponentFixture<PopupXuLyVanBanComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupXuLyVanBanComponent]
    });
    fixture = TestBed.createComponent(PopupXuLyVanBanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
