import { IDocumentModel } from "./Document.Model";
import { IUserModel } from "./User.Model";

export interface IVanBanTaiLieuModel {
    stt: number,
    id?: string;
    name?: string;
    code?: string;
    htmlContent?: string;
    value?: string;
    fileBase64Content?: string;
    idInFileServer?: string;
    link?: string;
    isMainSupportDoc?: boolean;
    reasonEdit?: string;
    createdDate?: string;
    createdName?: string;
    modifiedName?: string;
    modifiedDate?: string;
    document?: IDocumentModel;
    created: IUserModel;
    modified: IUserModel;
}