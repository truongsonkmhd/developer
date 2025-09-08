import { IUserModel } from "./User.Model";

export interface ISignatureInfo {
    id?: string;                 // UUID trong Java -> string trong TS
    name?: string | null;
    code?: string | null;
    imageWidth?: number | null;  // Float -> number
    imageHeight?: number | null;
    imageSignBase64?: string | null;
    idInFileServer?: string | null;
    fileName?: string | null;
    extension?: string | null;
    stt?: number | null;
    user?: IUserModel | null;
}