import { ComponentFixture, TestBed } from '@angular/core/testing';

import { XuLyThuTucComponent } from './xu-ly-thu-tuc.component';

describe('XuLyThuTucComponent', () => {
  let component: XuLyThuTucComponent;
  let fixture: ComponentFixture<XuLyThuTucComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [XuLyThuTucComponent]
    });
    fixture = TestBed.createComponent(XuLyThuTucComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
