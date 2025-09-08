import { IUserModel } from './User.Model';

export class IUserGroupModel {
    id?: string;
    code?: string;
    name?: string;
    users?: IUserModel[];
    isDeleted?: boolean;
}
