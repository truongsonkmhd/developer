import { CommonModule } from '@angular/common';
import { Component, Inject } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { finalize, takeUntil } from 'rxjs';
import { ChuKyService } from '../../chu-ky.service';
import { BYTService } from 'app/services/byt.service';
import { DoanhNghiepService } from '../../doanh-nghiep.service';

@Component({
    selector: 'app-cau-hinh-chu-ky',
    templateUrl: './cau-hinh-chu-ky.component.html',
    standalone: true,
    imports: [
        ReactiveFormsModule,
        ShareModule,
        CommonModule,
        MatSnackBarModule,
        MatTooltipModule,
    ],
})
export class CauHinhChuKyComponent extends BaseComponent {
    heightImgMax: number = 170;
    widthImg: number;
    signatureImg: string | null = null;
    signatureImgBase64: string | null = null;
    name = new FormControl('', Validators.required);
    disableButton: boolean = false;
    fileName: string = '';
    signerPosition =  new FormControl('', Validators.required);
    signer = new FormControl('', Validators.required);
    isLoading: boolean = false;
    constructor(
        @Inject(MAT_DIALOG_DATA) public data: any,
        private _chuKyService: ChuKyService,
        private _dialogRef: MatDialogRef<CauHinhChuKyComponent>,
        private bytService: BYTService,
        private _doanhNghiepService: DoanhNghiepService
    ) {
        super();
    }

    ngOnInit(): void {
        if (this.data) {
            this.name.patchValue(this.data.name);
            this.signer.patchValue(this.data.signer);
            this.signerPosition.patchValue(this.data.signerPosition);
            this.fileName = this.data.fileName;
            this.widthImg = this.data.imageWidth;
            this._chuKyService
                .base64FileService(this.data.idInFileServer)
                .subscribe((res) => {
                    this.signatureImgBase64 = res.data;
                    this.signatureImg = `data:image/${this.data.extension};base64,${res.data}`;
                    this.changeDetectorRef.detectChanges();
                });
        }
    }

    closePopup() {
        this._dialogRef.close();
    }

    onFileSelected(event: Event): void {
        const file = (event.target as HTMLInputElement).files?.[0];
        if (!file) {
            return;
        }

        const reader = new FileReader();
        reader.onload = () => {
            const img = new Image();
            img.src = reader.result as string;

            img.onload = () => {
                const aspectRatio = img.width / img.height;

                this.widthImg = this.heightImgMax * aspectRatio;

                const canvas = document.createElement('canvas');
                canvas.width = this.widthImg;
                canvas.height = this.heightImgMax;

                const ctx = canvas.getContext('2d');
                if (ctx) {
                    ctx.drawImage(img, 0, 0, this.widthImg, this.heightImgMax);
                    this.signatureImg = canvas.toDataURL('image/png');
                    this.signatureImgBase64 = canvas
                        .toDataURL('image/png')
                        .split(',')[1];
                    this.fileName =
                        file.name.replace(/\.[^/.]+$/, '') + '.' + 'png';
                    this.changeDetectorRef.detectChanges();
                }
            };
        };
        reader.readAsDataURL(file);
    }

    removeAttachFile() {
        this.signatureImg = null;
        this.fileName = '';
        const fileInput = document.getElementById(
            `fileInput`
        ) as HTMLInputElement;
        fileInput.value = '';
    }

    saveSignature(dto) {
        this.disableButton = true;
        this._chuKyService
            .saveChuKy(dto)
            .pipe(
                takeUntil(this._unsubscribeAll),
                finalize(() => (this.disableButton = false))
            )
            .subscribe((res) => {
                this._toast.success(
                    this._translocoService.translate('success')
                );
                this._dialogRef.close(res);
            });
    }

    updateSignature(dto) {
        this.disableButton = true;
        this._chuKyService
            .updateChuKy(dto)
            .pipe(
                takeUntil(this._unsubscribeAll),
                finalize(() => (this.disableButton = false))
            )
            .subscribe((res) => {
                this._toast.success(
                    this._translocoService.translate('success')
                );
                this._dialogRef.close(res);
            });
    }

    saveOrUpdate() {
        const dto = {
            name: this.name.value,
            signer: this.signer.value,
            signerPosition: this.signerPosition.value,
            fileName: this.fileName,
            imageSignBase64: this.signatureImgBase64,
            imageHeight: this.heightImgMax,
            imageWidth: this.widthImg,
            idInFileServer: this.data?.idInFileServer ?? null,
            id: this.data?.id ?? null,
            stt: this.data?.stt ?? null,
            user: this.data?.user ?? null,
            extension: this.data?.extension ?? null,
        };
        console.log('update or save', dto);
        if (
            this.data &&
            (this.name.dirty || this.signatureImgBase64 !== this.data.base64)
        ) {
            console.log('update');
            this.updateSignature(dto);
        } else {
            console.log('save');
            this.saveSignature(dto);
        }
    }
}
