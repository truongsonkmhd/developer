import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TempCongVanBcaComponent } from './temp-cong-van-bca.component';

describe('TempCongVanBcaComponent', () => {
  let component: TempCongVanBcaComponent;
  let fixture: ComponentFixture<TempCongVanBcaComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [TempCongVanBcaComponent]
    });
    fixture = TestBed.createComponent(TempCongVanBcaComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
