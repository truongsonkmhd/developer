// bien-lai-dialog.component.ts
import { CommonModule } from '@angular/common';
import { Component, Inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatRadioModule } from '@angular/material/radio';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ShareModule } from 'app/core/share.module';
import { finalize } from 'rxjs/operators';
import writtenNumber from 'written-number';
import { IPaymentReceiptModel } from 'app/models/PaymentReceipt.Model';
import { QuanLyHoSoService } from 'app/modules/quan-ly-ho-so/quan-ly-ho-so.service';

@Component({
    selector: 'app-bien-lai',
    templateUrl: './bien-lai.component.html',
    styleUrls: ['./bien-lai.component.scss'],
    standalone: true,
    imports: [
        CommonModule,
        ShareModule,
        MatCheckboxModule,
        MatTableModule,
        MatPaginatorModule,
        MatRadioModule,
        FormsModule,
        MatCardModule,
        MatProgressSpinnerModule,
    ],
})
export class BienLaiComponent implements OnInit {
    bienLaiData: any = {
        maSo: '',
        kyHieu: '',
        so: '',
        tenLoaiThue: '',
        ngayThang: '',
        tenDonVi: '',
        maSoThue: '',
        diaChi: '',
        soTien: '',
        vietBangChu: '',
        hinhThucThanhToan: '',
        nguoiThuTien: '',
        kyNgay: '',
    };

    isLoading = false;
    errorMessage = '';

    constructor(
        public dialogRef: MatDialogRef<BienLaiComponent>,
        @Inject(MAT_DIALOG_DATA) public data: any,
        private quanLyHoSoService: QuanLyHoSoService // Inject service của bạn
    ) {
        writtenNumber.defaults.lang = 'vi';
    }

    ngOnInit(): void {
        // Chỉ xử lý với nswCode được truyền vào
        if (this.data?.nswCode) {
            this.loadPaymentReceipt(this.data.nswCode);
        } else {
            this.errorMessage = 'Không có mã NSW để tải thông tin biên lai';
        }
    }

    loadPaymentReceipt(nswCode: string): void {
        this.isLoading = true;
        this.errorMessage = '';

        this.quanLyHoSoService
            .getPaymentRecepitByNswCode(nswCode)
            .pipe(
                finalize(() => {
                    this.isLoading = false;
                })
            )
            .subscribe({
                next: (response: any) => {
                    this.mapResponseToBienLaiData(response?.data);
                },
                error: (error) => {
                    console.error('Error loading payment receipt:', error);
                    this.errorMessage =
                        'Không thể tải thông tin biên lai. Vui lòng thử lại.';
                },
            });
    }

    private mapResponseToBienLaiData(response: IPaymentReceiptModel): void {
        this.bienLaiData = {
            maSo: '01BLP0-001',
            kyHieu: 'TP-25E',
            so: response.code || response.id || '',
            tenLoaiThue: `${response.receiptName}: ${response.nswCode || ''}`,
            ngayThang: this.formatDate(
                response.payReceiptDate || response.createdDate
            ),
            tenDonVi: response.companyName || '',
            maSoThue: response.companyCode || '',
            diaChi: response.companyAddress || '',
            soTien: this.formatCurrency(response.amount),
            vietBangChu: this.vietBangChu(response.amount) || '',
            hinhThucThanhToan: 'CK',
            nguoiThuTien: response.moneyCollector || 'PHẠM',
            kyNgay: this.formatDateSimple(
                response.payReceiptDate || response.createdDate
            ),
        };
    }

    private formatDate(date: string | Date): string {
        if (!date) return '';

        const dateObj = typeof date === 'string' ? new Date(date) : date;
        if (isNaN(dateObj.getTime())) return '';

        const day = dateObj.getDate();
        const month = dateObj.getMonth() + 1;
        const year = dateObj.getFullYear();

        return `${day} tháng ${month} năm ${year}`;
    }

    private formatCurrency(amount: number | string): string {
        if (!amount) return '';

        const numAmount =
            typeof amount === 'string' ? parseFloat(amount) : amount;
        if (isNaN(numAmount)) return '';

        return new Intl.NumberFormat('vi-VN').format(numAmount) + ' đồng';
    }

    closeDialog(): void {
        this.dialogRef.close();
    }

    printBienLai(): void {
        window.print();
    }

    private formatDateSimple(date: string | Date): string {
        if (!date) return '';

        const dateObj = typeof date === 'string' ? new Date(date) : date;
        if (isNaN(dateObj.getTime())) return '';

        const day = String(dateObj.getDate()).padStart(2, '0');
        const month = String(dateObj.getMonth() + 1).padStart(2, '0');
        const year = dateObj.getFullYear();

        return `${day}/${month}/${year}`;
    }

    // Method để retry load dữ liệu nếu có lỗi
    retryLoad(): void {
        if (this.data?.nswCode) {
            this.loadPaymentReceipt(this.data.nswCode);
        }
    }

    //thanhqn 28/08/2025
    vietBangChu(amount) {
        if (amount == null) return '';

        let text = writtenNumber(amount, { lang: 'vi' });

        // Viết hoa chữ cái đầu
        text = text.charAt(0).toUpperCase() + text.slice(1);

        // Đổi "ngàn" → "nghìn"
        text = text.replace(/ngàn/g, 'nghìn');

        // Nếu chia hết cho 1000 (hoặc 1) => thêm "đồng chẵn"
        if (amount % 1000 === 0) {
            return text + ' đồng chẵn';
        } else {
            return text + ' đồng';
        }
    }
}
