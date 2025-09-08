import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HoSoDuocChiaSeComponent } from './ho-so-duoc-chia-se.component';

describe('TheoDoiHoSoComponent', () => {
  let component: HoSoDuocChiaSeComponent;
  let fixture: ComponentFixture<HoSoDuocChiaSeComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [HoSoDuocChiaSeComponent]
    });
    fixture = TestBed.createComponent(HoSoDuocChiaSeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
