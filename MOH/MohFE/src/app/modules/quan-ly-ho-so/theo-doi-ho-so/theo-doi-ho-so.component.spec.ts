import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TheoDoiHoSoComponent } from './theo-doi-ho-so.component';

describe('TheoDoiHoSoComponent', () => {
  let component: TheoDoiHoSoComponent;
  let fixture: ComponentFixture<TheoDoiHoSoComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [TheoDoiHoSoComponent]
    });
    fixture = TestBed.createComponent(TheoDoiHoSoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
