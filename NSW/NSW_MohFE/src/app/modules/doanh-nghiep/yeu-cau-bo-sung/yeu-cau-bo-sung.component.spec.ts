import { ComponentFixture, TestBed } from '@angular/core/testing';

import { YeuCauBoSungComponent } from './yeu-cau-bo-sung.component';

describe('YeuCauBoSungComponent', () => {
  let component: YeuCauBoSungComponent;
  let fixture: ComponentFixture<YeuCauBoSungComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [YeuCauBoSungComponent]
    });
    fixture = TestBed.createComponent(YeuCauBoSungComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
