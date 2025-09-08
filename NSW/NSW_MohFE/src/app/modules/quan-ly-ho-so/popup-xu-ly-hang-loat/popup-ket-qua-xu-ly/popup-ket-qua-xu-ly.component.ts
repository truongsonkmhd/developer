import { CommonModule } from '@angular/common';
import {
    ChangeDetectionStrategy,
    Component,
    Inject,
    type OnInit,
} from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatTableModule } from '@angular/material/table';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';

@Component({
    selector: 'app-popup-ket-qua-xu-ly',
    standalone: true,
    imports: [CommonModule, ShareModule, MatTableModule],
    templateUrl: './popup-ket-qua-xu-ly.component.html',
    styleUrls: ['./popup-ket-qua-xu-ly.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopupKetQuaXuLyComponent extends BaseComponent implements OnInit {
    dataSource: any[] = [];
    displayColumn: string[] = ['stt', 'code', 'status'];
    stt: number = 1;
    constructor(
        private dialogRef: MatDialogRef<PopupKetQuaXuLyComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        super();

        this.setResultData();        
    }
    ngOnInit(): void {}
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    setResultData() {
        for (const key of Object.keys(this.data)) {
            let _obj = {
                stt: this.stt,
                code: key,
                status: this.data[key],
            };
            this.dataSource.push(_obj);
            this.stt++;
        }
        this.changeDetectorRef.markForCheck();
    }
    closePopup(result: boolean = false) {
        this.dialogRef.close(result);
    }
}
