import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupXuLyHangLoatComponent } from './popup-xu-ly-hang-loat.component';

describe('PopupXuLyHangLoatComponent', () => {
  let component: PopupXuLyHangLoatComponent;
  let fixture: ComponentFixture<PopupXuLyHangLoatComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupXuLyHangLoatComponent]
    });
    fixture = TestBed.createComponent(PopupXuLyHangLoatComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
