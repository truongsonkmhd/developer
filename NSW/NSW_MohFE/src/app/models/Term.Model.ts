import { IUserModel } from './User.Model';

export class TermModel {
    id?: string;
    content?: string;
    description?: string;
    isApplyInNSW?: boolean;
    syncNSWUserName?: string;
    syncNSWTime?: string;
    syncNSWScheduleTime?: string;
    createdDate?: string;
    createdName?: string;
    modifiedDate?: string;
    modifiedName?: string;
    isDeleted?: boolean;
    deletedDate?: string;
    deletedName?: string;
    isActivated?: boolean;
    created?: IUserModel;
    modified?: IUserModel;
    deleted?: IUserModel;
    syncNSWUser?: IUserModel;
}
