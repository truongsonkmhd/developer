import { ComponentFixture, TestBed } from '@angular/core/testing';
import { YeuCauKhacPhucComponent } from './yeu-cau-khac-phuc.component';


describe('YeuCauKhacPhucComponent', () => {
  let component: YeuCauKhacPhucComponent;
  let fixture: ComponentFixture<YeuCauKhacPhucComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [YeuCauKhacPhucComponent]
    });
    fixture = TestBed.createComponent(YeuCauKhacPhucComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
