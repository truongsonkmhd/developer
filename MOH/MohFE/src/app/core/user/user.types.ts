export interface User {
    id: string;
    name: string;
    email: string;
    avatar?: string;
    status?: string;
    isSupperUser?: boolean;
    maSV?: string;
    role?: string;
    roles?: string[];
}
