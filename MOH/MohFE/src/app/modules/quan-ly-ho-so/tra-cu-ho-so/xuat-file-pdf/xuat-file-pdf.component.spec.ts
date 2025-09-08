import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupXuatFilePDFComponent } from './xuat-file-pdf.component';

describe('PopupXuatFilePDFComponent', () => {
  let component: PopupXuatFilePDFComponent;
  let fixture: ComponentFixture<PopupXuatFilePDFComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [PopupXuatFilePDFComponent]
    });
    fixture = TestBed.createComponent(PopupXuatFilePDFComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
