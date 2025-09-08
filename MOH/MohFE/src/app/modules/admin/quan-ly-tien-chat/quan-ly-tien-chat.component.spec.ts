import { ComponentFixture, TestBed } from '@angular/core/testing';

import { QuanLyTienChatComponent } from './quan-ly-tien-chat.component';

describe('QuanLyTienChatComponent', () => {
  let component: QuanLyTienChatComponent;
  let fixture: ComponentFixture<QuanLyTienChatComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [QuanLyTienChatComponent]
    });
    fixture = TestBed.createComponent(QuanLyTienChatComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
