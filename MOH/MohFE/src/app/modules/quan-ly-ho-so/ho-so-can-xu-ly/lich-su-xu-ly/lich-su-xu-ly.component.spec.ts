import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LichSuXyLyComponent } from './lich-su-xu-ly.component';

describe('LichSuXyLyComponent', () => {
  let component: LichSuXyLyComponent;
  let fixture: ComponentFixture<LichSuXyLyComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [LichSuXyLyComponent]
    });
    fixture = TestBed.createComponent(LichSuXyLyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
