import { CommonModule, DatePipe } from '@angular/common';
import { Component, Inject, ViewChild } from '@angular/core';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatMenuModule } from '@angular/material/menu';
import { MatPaginator, MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatTabsModule } from '@angular/material/tabs';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterModule } from '@angular/router';
import { BaseComponent } from 'app/core/base/Base.component';
import { ShareModule } from 'app/core/share.module';
import { IDocumentModel, IInvoice } from 'app/models/Document.Model';
import { takeUntil } from 'rxjs';
import { DoanhNghiepService } from '../doanh-nghiep.service';

@Component({
  selector: 'app-xu-ly-thu-tuc',
  templateUrl: './xu-ly-thu-tuc.component.html',
  styleUrls: ['./xu-ly-thu-tuc.component.scss'],
  standalone: true,
  imports: [
    CommonModule,
    ShareModule,
    RouterModule,
    MatTableModule,
    MatPaginatorModule,
    MatSelectModule,
    MatTooltipModule,
    MatDatepickerModule,
    MatMenuModule,
    MatNativeDateModule,
    MatTabsModule,
  ],
  providers: [DatePipe],
})
export class XuLyThuTucComponent extends BaseComponent {
  @ViewChild(MatPaginator) paginator!: MatPaginator;

  fileName: string | null = null;
  fileNameUploaded: string | null = null;
  fileSize: number | null = null;
  selectedImage: string | null = null;
  selectedImageBase64: string | null = null;
  paymentImageBase64: string | null = null;
  uploadedImage: string | null = null;
  isDataLoaded = false;
  displayedColumns: string[] = ['ten', 'ngayCap'];
  displayedPaymentHistoryColumns: string[] = ['tenAnh', 'ngayThanhToan', 'thongBao'];
  licenseDataSource = new MatTableDataSource<any>([]);

  document: IDocumentModel;
  invoice: IInvoice;
  paymentHistory: IInvoice[];

  bankName: string = '';
  bankAccountName: string = '';
  bankAccountNumber: string = '';

  lengthGiayPhep: number = 0;
  pageIndexGiayPhep: number = 0;
  lengthPaymentHistory: number = 0;
  pageIndexPaymentHistory: number = 0;

  constructor(
    private dialogRef: MatDialogRef<XuLyThuTucComponent>,
    @Inject(MAT_DIALOG_DATA) public data: any,
    private _doanhNghiepService: DoanhNghiepService,
  ) {
    super();
    this.document = this.data;
    this.previewThanhToan();
    this.getPaymentHistory(this.pageIndexPaymentHistory, 10, null);
    this.licenseDataSource = new MatTableDataSource([
      { ten: 'Giấy chứng nhận VSATTP', ngayCap: new Date(2023, 2, 10) },
      { ten: 'Giấy phép kinh doanh thực phẩm', ngayCap: new Date(2021, 5, 1) }
    ]);
  }

  ngOnInit(): void {
  }

  previewThanhToan() {
    console.log('document',this.document)
    if (this.document) {
      this._doanhNghiepService.previewThanhToan(this.document.id)
        .pipe(
          takeUntil(this._unsubscribeAll)
        )
        .subscribe(invoice => {
          console.log('payment-info:', invoice)
          this.invoice = invoice.data;

          this.bankName = invoice.data.bankName;
          this.bankAccountName = invoice.data.bankAccountName;
          this.bankAccountNumber = invoice.data.bankAccountNumber;

          if (invoice.data.fileBase64Content) {
            this.paymentImageBase64 = invoice.data.fileBase64Content;
            const mimeType = this.detectMimeType(this.paymentImageBase64)
            this.uploadedImage = mimeType ? `data:${mimeType};base64,${this.paymentImageBase64}` : '';
          }
          this.fileNameUploaded = invoice.data.fileName
          this.isDataLoaded = true;
          this.changeDetectorRef.detectChanges();
        })
    }
  }

  onPageChangeGiayPhep(event: PageEvent) { }

  onPageChangePaymentHistory(event: PageEvent) {
    const page = event.pageIndex;
    const size = event.pageSize;
    this.getPaymentHistory(page, size, null);
  }

  getPaymentHistory(page: number, size: number, sort: string[] | null) {
    if (this.document) {
      this._doanhNghiepService.getPaymentHistory(this.document.id, { page, size, sort })
        .pipe(takeUntil(this._unsubscribeAll))
        .subscribe(response => {
          this.paymentHistory = response.data.content;
          this.lengthPaymentHistory = response.data.totalElements;
        })
    }
  }

  hasUploadedFile(): boolean {
    return !!this.paymentImageBase64;
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      const file = input.files[0];
      this.fileName = file?.name || '';
      this.fileSize = file?.size || null;
      const reader = new FileReader();
      reader.onload = () => {
        const result = reader.result as string;
        this.selectedImage = result;
        this.selectedImageBase64 = result.split(',')[1];
        this.changeDetectorRef.markForCheck();
      };
      reader.readAsDataURL(file);
    }
  }

  detectMimeType(base64: string): string | null {
    const byteString = atob(base64);
    const bytes = new Uint8Array([...byteString].map(c => c.charCodeAt(0)));

    if (bytes[0] === 0x89 && bytes[1] === 0x50 && bytes[2] === 0x4E && bytes[3] === 0x47) {
      return 'image/png';
    }
    if (bytes[0] === 0xFF && bytes[1] === 0xD8 && bytes[2] === 0xFF) {
      return 'image/jpeg';
    }
    if (bytes[0] === 0x47 && bytes[1] === 0x49 && bytes[2] === 0x46) {
      return 'image/gif';
    }
    if (bytes[0] === 0x52 && bytes[1] === 0x49 && bytes[2] === 0x46 && bytes[3] === 0x46) {
      return 'image/webp'; // cần check thêm 8 bytes sau nữa nếu cần chính xác hơn
    }
    return null;
  }

  submitThanhToan() {
    this.invoice = {
      ...this.invoice,
      fileBase64Content: this.selectedImageBase64,
      fileName: this.fileName
    };
    this._doanhNghiepService.thanhToan(this.invoice, this.document.id)
      .pipe(
        takeUntil(this._unsubscribeAll),
        this._toast.observe({
          loading: 'Đang gửi...',
          success: 'Gửi minh chứng thanh toán thành công',
          error: (error) => {
            const detail = error?.error?.detail;
            return detail || 'Gửi minh chứng thanh toán thất bại!';
          }
        })
      )
      .subscribe(() => {
        
      });
  }

  closePopup() {
    this.dialogRef.close();
  }

  ngAfterViewInit() {
    this.licenseDataSource.paginator = this.paginator;
  }
}
