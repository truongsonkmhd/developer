export interface StorageModel {
	id?: string;
	name?: string;
	code?: string;
	fileName?: string;
	stt?: number;
}

export interface FilesKySo {
	docId: string;
	name: string;
	state: boolean;	// false: chưa lưu, true: đã lưu
	type: string;
	idInFileServer: string;
	base64: string;
	idAttachment: string;
	stt: number;
}