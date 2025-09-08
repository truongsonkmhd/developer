import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupChiaSeHoSoComponent } from './popup-chia-se-ho-so.component';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule } from '@angular/material/dialog';

describe('PopupChiaSeHoSoComponent', () => {
  let component: PopupChiaSeHoSoComponent;
  let fixture: ComponentFixture<PopupChiaSeHoSoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        PopupChiaSeHoSoComponent,
        MatDialogModule,
        MatButtonModule,
      ],
      providers: [
        { provide: MatDialogRef, useValue: {} },
        { provide: MAT_DIALOG_DATA, useValue: {} }
      ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PopupChiaSeHoSoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
