import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageEvent } from '@angular/material/paginator';
import { ApiService } from 'app/core/api/api.service';
import { StorageModel } from 'app/models/Storage.Model';
import { BehaviorSubject, Observable } from 'rxjs';
@Injectable({
	providedIn: 'root'
})
export class QuanLyKhoLuuTruService {
	storages: BehaviorSubject<StorageModel[]> = new BehaviorSubject<StorageModel[]>([])
	constructor(private _api: ApiService, private _http: HttpClient) { }
	getAll() {

		this._api.getEntity(this._api.getStorage(), (res) => {
			if (res) {
				this.storages.next(res)
			}
		})
	}

	getSumFileSize(): Observable<any> {
		return this._http.get(this._api.getSumFileSize());
	}

	searchStorage(event: PageEvent, searchValue: string) {
		this._api.postEntity(this._api.searchStorages(event, searchValue), null, (res => {
			if (res) {
				this.storages.next(res)
			}
		}))
	}
	uploadFile(fileData, fileName: string) {
		return this._http.post(this._api.upload(fileName), fileData).pipe()
	}
}
