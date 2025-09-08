import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, Inject } from '@angular/core';
import {
    MAT_DIALOG_DATA,
    MatDialog,
    MatDialogRef,
} from '@angular/material/dialog';
import { FuseConfirmationService } from '@fuse/services/confirmation';
import { BaseComponent } from 'app/core/base/Base.component';
import { QuanLyHoSoService } from '../quan-ly-ho-so.service';
import { IDocumentModel } from 'app/models/Document.Model';
import { ShareModule } from 'app/core/share.module';
import { PopupNhapLyDoXuLyComponent } from '../ho-so-can-xu-ly/xu-ly-ho-so/popup-nhap-ly-do-xu-ly/popup-nhap-ly-do-xu-ly.component';
import { FormsModule } from '@angular/forms';

@Component({
    selector: 'app-popup-xu-ly-yeu-cau-rut',
    standalone: true,
    imports: [CommonModule, ShareModule, FormsModule],
    templateUrl: './popup-xu-ly-yeu-cau-rut.component.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopupXuLyYeuCauRutComponent extends BaseComponent {
    isLoading: boolean = false;
    requestWithDraw: any | undefined;
    reasonText: string = '';
    constructor(
        private dialogRef: MatDialogRef<PopupXuLyYeuCauRutComponent>,
        private _fuseConfirmService: FuseConfirmationService,
        private _quanLyHoSoService: QuanLyHoSoService,
        private _dialog: MatDialog,
        @Inject(MAT_DIALOG_DATA) public document: IDocumentModel
    ) {
        super();
        this._quanLyHoSoService
            .getInfoRequestWithDrawDocument(this.document.id)
            .subscribe((response) => {
                this.requestWithDraw = response.data;
                this.changeDetectorRef.markForCheck();
            });
    }
    ngOnDestroy(): void {
        super.ngOnDestroy();
    }
    ngOnInit(): void {}
    //ASSIGN_REQUEST_WITHDRAW
    btnXuLy(isAccept = true) {
        if (this.isLoading) return;
        this.isLoading = true;
        // let dialogRef: MatDialogRef<any>;
        let _obj = {
            documentId: this.document.id,
            action: 'ACCEPT_REQUEST_WITHDRAW',
            requestWithDrawDocId: this.requestWithDraw.id,
            reason: this.reasonText,
        };
        if (isAccept) {
            this.isLoading = true;

            this._quanLyHoSoService.processDocument(_obj).subscribe({
                next: (value) => {
                    this.isLoading = false;
                    if (value) {
                        this._toast.success(
                            this._translocoService.translate('success')
                        );
                        this.closePopup(true);
                    }
                },
                error: (error) => {
                    this._toast.error(error.error.detail);
                    this.isLoading = false;
                    this.changeDetectorRef.markForCheck();
                },
            });
        } else {
            _obj.action = 'REFUSE_REQUEST_WITHDRAW';
            this._quanLyHoSoService.processDocument(_obj).subscribe({
                next: (value) => {
                    this.isLoading = false;
                    if (value) {
                        this._toast.success(
                            this._translocoService.translate('success')
                        );
                        this.closePopup(true);
                    }
                },
                error: (error) => {
                    this._toast.error(error.error.detail);
                    this.isLoading = false;
                    this.changeDetectorRef.markForCheck();
                },
            });
            // dialogRef = this._dialog.open(PopupNhapLyDoXuLyComponent, {
            //     width: '40vw',
            //     data: {
            //         title: this._translocoService.translate('xinRutHoSo'),
            //         obj: _obj,
            //     },
            //     disableClose: true,
            // });
            // dialogRef.afterClosed().subscribe({
            //     next: (result) => {
            //         if (result) {
            //             this.closePopup(true);
            //         } else {
            //             this.isLoading = false;
            //             this.changeDetectorRef.markForCheck();
            //         }
            //     },
            //     error: () => {
            //         this.isLoading = false;
            //         this.changeDetectorRef.markForCheck();
            //     },
            // });
        }
    }
    closePopup(result = false) {
        if (this.isLoading) return;
        this.dialogRef.close(result);
    }
}
