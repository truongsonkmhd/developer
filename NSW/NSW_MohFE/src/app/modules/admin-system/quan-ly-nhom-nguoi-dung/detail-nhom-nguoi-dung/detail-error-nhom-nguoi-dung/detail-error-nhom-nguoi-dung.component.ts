import { CommonModule } from '@angular/common';
import { Component, Inject, OnInit } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { BaseComponent } from 'app/core/base/Base.component';

@Component({
  selector: 'vex-user-create-update',
  templateUrl: './detail-error-nhom-nguoi-dung.component.html',
  styleUrls: ['./detail-error-nhom-nguoi-dung.component.scss'],
  standalone: true,
  imports: [CommonModule, MatIconModule],
})
export class DetailErrorNhomNguoiDungComponent extends BaseComponent implements OnInit {
  data: any;
  tableData: any[] = [];

  constructor(
    @Inject(MAT_DIALOG_DATA) public getData: any,
    private _dialogRef: MatDialogRef<DetailErrorNhomNguoiDungComponent>
  ) {
    super();
    this.data = getData.data;
  }

  ngOnInit(): void {
    this.prepareTableData();
  }

  private prepareTableData(): void {
    this.tableData = [];
    if (Array.isArray(this.data.defaultUserNames)) {
      for (const userName of this.data.defaultUserNames) {
        const userDetails = this.data.defaultUserDetails[userName] || [];
        for (const detail of userDetails) {
          this.tableData.push({
            userName: userName,
            processName: detail.processDTO ? detail.processDTO.name : '',
            stepName: detail.stepInProcessDTO ? detail.stepInProcessDTO.name : ''
          });
        }
      }
    } else {
      console.error('defaultUserNames không phải là mảng hoặc không tồn tại.');
    }
  }

  closeDialog(): void {
    this._dialogRef.close(true);
  }  
}