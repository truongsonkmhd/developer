import { IDocumentModel } from './Document.Model';

export interface IAttachmentModel {
    id?: string;
    fileName?: string;
    extension?: string;
    stt?: number;
    fileBase64Content?: any;
    idInFileServer?: string;
    link?: string;
    docAttachmentTypeName?: string;
    docAttachmentTypeCode?: string;
    document?: IDocumentModel;
    docAttachmentType?: any;
}
