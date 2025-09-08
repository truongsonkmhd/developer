import { IDocumentModel } from "./Document.Model";
import { IUserModel } from "./User.Model";

export interface IPhieuTrinhModel {
    id?: string;
    reason?: string;
    sendDate?: string;
    senderName?: string;
    senderCode?: string;
    processDate?: string;
    processerName?: string;
    processerCode?: string;
    originalFileName?: string;
    extension?: string;
    idInFileServer?: string;
    link?: string;
    status?: string;
    document?: IDocumentModel;
    sender: IUserModel;
    processer: IUserModel;
}