import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DetailChucDanhComponent } from './detail-chuc-danh.component';

describe('DetailChucDanhComponent', () => {
  let component: DetailChucDanhComponent;
  let fixture: ComponentFixture<DetailChucDanhComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [DetailChucDanhComponent]
    });
    fixture = TestBed.createComponent(DetailChucDanhComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
