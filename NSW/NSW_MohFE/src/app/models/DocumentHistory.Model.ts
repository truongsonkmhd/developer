export interface DocumentHistoryModel {
    id: string;
    title?: string;
    content?: string;
    reason?: string;
    action?: string;
    isCallNsw?: boolean;
    messageContent?: any;
    processingTime?: string;
    startProcessingTime?: any;
    totalTimeProcess?: any;
    oldData?: any;
    newData?: any;
    processorName?: string;
    processorCode?: any;
    isSuccess?: boolean;
    exceptionMessage?: any;
    exceptionDetail?: any;
    document?: Document;
    processor?: any;
}
