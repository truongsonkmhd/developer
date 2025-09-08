import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UploadThanhToanComponent } from './upload-thanh-toan.component';

describe('UploadThanhToanComponent', () => {
  let component: UploadThanhToanComponent;
  let fixture: ComponentFixture<UploadThanhToanComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [UploadThanhToanComponent]
    });
    fixture = TestBed.createComponent(UploadThanhToanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
