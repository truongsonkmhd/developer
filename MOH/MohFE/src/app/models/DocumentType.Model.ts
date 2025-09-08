import { IProcessesModel } from './Processes.Model';

export interface IDocumentTypeModel {
    id?: string;
    name?: string;
    code?: string;
    processName?: string;
    processCode?: string;
    createdDate?: any;
    createdName?: any;
    modifiedDate?: any;
    modifiedName?: any;
    isDeleted?: any;
    deletedDate?: any;
    deletedName?: any;
    isActivated?: boolean;
    created?: any;
    documentProcessingTime?: string;
    modified?: any;
    deleted?: any;
    process?: IProcessesModel;
    retrieveLicenseProcess?: IProcessesModel;
    editLicenseProcess?: IProcessesModel;
    bankInfo?: IBankInfo
}

export interface IBankInfo {
    amountRePayables?: IAmountRePayables,
    bankAccountName?: string,
    bankAccountNumber?: string,
    bankName?: string,
    currencyCode?: string,
    currencyName?: string,
    fileBase64Content?: string,
    fileName?: string,
    idInFileServer?: string,
    paymentCode?: string,
    paymentName?: string,
}

interface IAmountRePayables {
    stt: number,
    name: string;
    code: string;
    amount: string;
    description?: string
    currencyName: string;
    currencyCode: string;
}


