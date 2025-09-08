import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopuTuChoiThanhToanComponent } from './popup-tu-choi-thanh-toan.component';

describe('PopuTuChoiThanhToanComponent', () => {
  let component: PopuTuChoiThanhToanComponent;
  let fixture: ComponentFixture<PopuTuChoiThanhToanComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopuTuChoiThanhToanComponent]
    });
    fixture = TestBed.createComponent(PopuTuChoiThanhToanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
