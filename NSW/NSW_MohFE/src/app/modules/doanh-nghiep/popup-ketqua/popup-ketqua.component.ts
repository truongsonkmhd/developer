import {
    ChangeDetectionStrategy,
    Component,
    Inject,
    type OnInit,
} from '@angular/core';
import { KetQuaComponent } from '../ket-qua/ket-qua.component';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { TranslocoModule } from '@ngneat/transloco';
import { PipeModule } from 'app/core/pipe/pipe.module';

@Component({
    selector: 'app-popup-ketqua',
    standalone: true,
    imports: [KetQuaComponent, MatIconModule, TranslocoModule, PipeModule],
    templateUrl: './popup-ketqua.component.html',
    styleUrls: ['./popup-ketqua.component.scss'],
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopupKetquaComponent implements OnInit {
    documentId: string = '';
    constructor(
        private dialogRef: MatDialogRef<PopupKetquaComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any
    ) {
        this.documentId = this.data.documentId;
    }
    ngOnInit(): void {}
    closeDialog(result = false) {
        this.dialogRef.close();
    }
}
