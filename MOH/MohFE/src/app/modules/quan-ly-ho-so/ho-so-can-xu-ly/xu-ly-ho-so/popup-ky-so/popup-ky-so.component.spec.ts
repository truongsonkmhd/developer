import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupKySoComponent } from './popup-ky-so.component';

describe('PopupKySoComponent', () => {
  let component: PopupKySoComponent;
  let fixture: ComponentFixture<PopupKySoComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupKySoComponent]
    });
    fixture = TestBed.createComponent(PopupKySoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
