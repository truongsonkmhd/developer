import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of, tap } from 'rxjs';
import { ApiService } from 'app/core/api/api.service';

@Injectable({
  providedIn: 'root'
})
export class OnlyofficeEditorService {

  constructor(private _httpClient: HttpClient, private _api: ApiService) { }

  /**
   * Lấy cấu hình cho OnlyOffice Editor
   * @param fileId ID của file
   * @param fileType Loại file (docx, doc, pdf, etc.)
   * @returns Observable chứa cấu hình cho editor
   */
  getEditorConfig(fileId: string, fileType: string): Observable<any> {
    let url = this._api.getSupportDocumentEditorConfig(fileId)
    return this._httpClient
      .get(url)
      .pipe(tap((response) => of(response)))
  }

  /**
   * Lưu file sau khi chỉnh sửa
   * @param fileId ID của file
   * @param fileContent Nội dung file
   * @returns Observable chứa kết quả lưu file
   */
  saveFile(fileId: string, fileContent: any): Observable<any> {
    return this._httpClient.post('/api/onlyoffice/save', {
      fileId,
      fileContent
    });
  }

  /**
   * Lấy thông tin file
   * @param fileId ID của file
   * @returns Observable chứa thông tin file
   */
  getFileInfo(fileId: string): Observable<any> {
    return this._httpClient.get(`/api/onlyoffice/file/${fileId}`);
  }

  /**
   * Đóng phiên chỉnh sửa
   * @param fileId ID của file
   * @returns Observable chứa kết quả đóng phiên
   */
  closeEditingSession(fileId: string): Observable<any> {
    return this._httpClient.post('/api/onlyoffice/close', {
      fileId
    });
  }
}