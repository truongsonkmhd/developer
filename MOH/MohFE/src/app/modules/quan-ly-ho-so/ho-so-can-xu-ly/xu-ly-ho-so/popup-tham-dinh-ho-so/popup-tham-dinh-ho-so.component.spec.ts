import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupThamDinhHoSoComponent } from './popup-tham-dinh-ho-so.component';

describe('PopupThamDinhHoSoComponent', () => {
  let component: PopupThamDinhHoSoComponent;
  let fixture: ComponentFixture<PopupThamDinhHoSoComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupThamDinhHoSoComponent]
    });
    fixture = TestBed.createComponent(PopupThamDinhHoSoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
