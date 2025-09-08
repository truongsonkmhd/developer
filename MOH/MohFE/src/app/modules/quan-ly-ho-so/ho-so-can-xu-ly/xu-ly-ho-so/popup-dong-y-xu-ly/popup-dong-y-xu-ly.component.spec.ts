import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupDongYXuLyComponent } from './popup-dong-y-xu-ly.component';

describe('PopupDongYXuLyComponent', () => {
  let component: PopupDongYXuLyComponent;
  let fixture: ComponentFixture<PopupDongYXuLyComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupDongYXuLyComponent]
    });
    fixture = TestBed.createComponent(PopupDongYXuLyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
