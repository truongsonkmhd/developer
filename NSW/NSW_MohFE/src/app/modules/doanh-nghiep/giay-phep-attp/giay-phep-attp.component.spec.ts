import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GiayPhepAttpComponent } from './giay-phep-attp.component';

describe('GiayPhepAttpComponent', () => {
  let component: GiayPhepAttpComponent;
  let fixture: ComponentFixture<GiayPhepAttpComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [GiayPhepAttpComponent]
    });
    fixture = TestBed.createComponent(GiayPhepAttpComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
