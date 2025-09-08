import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ViewThanhToanComponent } from './view-thanh-toan.component';

describe('ViewThanhToanComponent', () => {
  let component: ViewThanhToanComponent;
  let fixture: ComponentFixture<ViewThanhToanComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ViewThanhToanComponent]
    });
    fixture = TestBed.createComponent(ViewThanhToanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
