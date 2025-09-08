import { ComponentFixture, TestBed } from '@angular/core/testing';

import { XuLyHoSoComponent } from './xu-ly-ho-so.component';

describe('XuLyHoSoComponent', () => {
  let component: XuLyHoSoComponent;
  let fixture: ComponentFixture<XuLyHoSoComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [XuLyHoSoComponent]
    });
    fixture = TestBed.createComponent(XuLyHoSoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
