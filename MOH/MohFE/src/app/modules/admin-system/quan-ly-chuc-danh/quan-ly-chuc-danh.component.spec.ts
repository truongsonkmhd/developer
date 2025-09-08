import { ComponentFixture, TestBed } from '@angular/core/testing';

import { QuanLyChucDanhComponent } from './quan-ly-chuc-danh.component';

describe('QuanLyChucDanhComponent', () => {
  let component: QuanLyChucDanhComponent;
  let fixture: ComponentFixture<QuanLyChucDanhComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [QuanLyChucDanhComponent]
    });
    fixture = TestBed.createComponent(QuanLyChucDanhComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
