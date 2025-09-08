import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ViewLichSuHoSoComponent } from './view-lich-su-ho-so.component';

describe('ViewLichSuHoSoComponent', () => {
  let component: ViewLichSuHoSoComponent;
  let fixture: ComponentFixture<ViewLichSuHoSoComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ViewLichSuHoSoComponent]
    });
    fixture = TestBed.createComponent(ViewLichSuHoSoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
