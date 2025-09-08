import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ViewChuKySoComponent } from './view-chu-ky-so.component';

describe('ViewChuKySoComponent', () => {
  let component: ViewChuKySoComponent;
  let fixture: ComponentFixture<ViewChuKySoComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [ViewChuKySoComponent]
    });
    fixture = TestBed.createComponent(ViewChuKySoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
