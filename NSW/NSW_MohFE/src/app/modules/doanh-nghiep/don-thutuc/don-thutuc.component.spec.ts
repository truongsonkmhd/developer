import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DonThutucComponent } from './don-thutuc.component';

describe('DonThutucComponent', () => {
  let component: DonThutucComponent;
  let fixture: ComponentFixture<DonThutucComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [DonThutucComponent]
    });
    fixture = TestBed.createComponent(DonThutucComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
