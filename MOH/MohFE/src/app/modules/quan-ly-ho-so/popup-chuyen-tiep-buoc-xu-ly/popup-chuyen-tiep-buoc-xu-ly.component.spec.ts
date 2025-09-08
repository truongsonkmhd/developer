import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupChuyenTiepBuocXuLyComponent } from './popup-chuyen-tiep-buoc-xu-ly.component';

describe('PopupChuyenTiepBuocXuLyComponent', () => {
  let component: PopupChuyenTiepBuocXuLyComponent;
  let fixture: ComponentFixture<PopupChuyenTiepBuocXuLyComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupChuyenTiepBuocXuLyComponent]
    });
    fixture = TestBed.createComponent(PopupChuyenTiepBuocXuLyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
