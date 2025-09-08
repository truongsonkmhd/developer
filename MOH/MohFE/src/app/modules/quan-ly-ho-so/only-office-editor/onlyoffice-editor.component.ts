import { Component, Inject, Input, OnDestroy, OnInit } from '@angular/core';
import { OnlyofficeEditorService } from './onlyoffice-editor.service';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { ShareModule } from 'app/core/share.module';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-onlyoffice-editor',
  templateUrl: './onlyoffice-editor.component.html',
  styleUrls: ['./onlyoffice-editor.component.scss'],
  standalone: true,
  imports: [
    CommonModule,
    ShareModule
  ]
})
export class OnlyofficeEditorComponent implements OnInit, OnDestroy {
  fileId: string;
  fileType: string;
  title: string;
  
  private docEditor: any;
  public isLoading = false;
  public errorMessage = '';

  constructor(
    private onlyofficeService: OnlyofficeEditorService,
    private _dialogRef: MatDialogRef<OnlyofficeEditorComponent>,
    @Inject(MAT_DIALOG_DATA) public data: any
  ) {
    this.fileId = data.fileId;
    this.fileType = data.fileType;
    this.title = data.title;
  }

  ngOnInit(): void {
    this.loadDocument();
  }

  loadDocument(): void {
    this.isLoading = true;
    this.errorMessage = '';
    
    this.onlyofficeService.getEditorConfig(this.fileId, this.fileType)
      .subscribe({
        next: (res: any) => {
          if(res.status){
            this.initEditor(res.data);
            this.isLoading = false;
          }else{
            this.errorMessage = 'Không thể tải tài liệu. Vui lòng thử lại.';
            this.isLoading = false;
          }
        },
        error: (error) => {
          this.errorMessage = 'Không thể tải tài liệu. Vui lòng thử lại.';
          this.isLoading = false;
          console.error('Error loading document:', error);
        }
      });
  }

  initEditor(config: any): void {
    try {
      // @ts-ignore - OnlyOffice types không có sẵn
      this.docEditor = new DocsAPI.DocEditor('onlyoffice-editor', {
        ...config,
        documentType: 'word',
        editorConfig: {
          ...config.editorConfig,
          user: {
            id: 'current-user-id',
            name: 'Current User'
          }
        },
        events: {
          'onAppReady': () => {
            console.log('OnlyOffice Editor is ready');
          },
          'onDocumentStateChange': (event: any) => {
            console.log('Document state changed:', event);
          },
          'onError': (event: any) => {
            console.error('OnlyOffice Editor error:', event);
            this.errorMessage = 'Lỗi trong quá trình chỉnh sửa tài liệu.';
          }
        }
      });

    } catch (error) {
      console.error('Error initializing OnlyOffice Editor:', error);
      this.errorMessage = 'Không thể khởi tạo OnlyOffice Editor.';
    }
  }

  ngOnDestroy(): void {
    if (this.docEditor) {
      try {
        this.docEditor.destroyEditor();
      } catch (error) {
        console.error('Error destroying editor:', error);
      }
    }
  }

  closePopup(): void {
    this._dialogRef.close();
  }
}