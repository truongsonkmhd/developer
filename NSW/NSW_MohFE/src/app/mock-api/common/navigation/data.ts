/* eslint-disable */
import { FuseNavigationItem } from '@fuse/components/navigation';
import { RoleUser } from 'app/models/User.Model';

const roles = RoleUser;
export const defaultNavigation: FuseNavigationItem[] = [
    {
        id: 'home',
        title: 'Dashboard',
        type: 'group',
        userRole: [roles.ADMIN_PROCESS, roles.ADMIN_SYSTEM, roles.USER],
        children: [
            {
                id: 'home.dashboard',
                title: 'Home',
                type: 'basic',
                link: '/home',
            },
        ],
    },

    // {
    //     id: 'ho-so',
    //     title: 'Quản lý hồ sơ',
    //     type: 'group',
    //     userRole: [roles.USER],
    //     children: [
    //         {
    //             id: 'ho-so.can-xu-ly',
    //             title: 'Hồ sơ cần xử lý',
    //             type: 'basic',
    //             link: '/ho-so/can-xu-ly',
    //         },
    //         // {
    //         //     id: 'ho-so.can-xu-ly',
    //         //     title: 'Cấp giấy phép hồ sơ',
    //         //     type: 'basic',
    //         //     link: '/ho-so/cap-giay-phep',
    //         // },
    //         // {
    //         //     id: 'ho-so.can-xu-ly',
    //         //     title: 'Điều chỉnh giấy phép hồ sơ',
    //         //     type: 'basic',
    //         //     link: '/ho-so/dieu-chinh-giay-phep',
    //         // },
    //         {
    //             id: 'ho-so.da-cap-giay-phep',
    //             title: 'Hồ sơ đã cấp phép',
    //             type: 'basic',
    //             link: '/ho-so/da-cap-giay-phep',
    //         },
    //         {
    //             id: 'ho-so.dang-thu-hoi',
    //             title: 'Xử lý đề xuất thu hồi kết quả',
    //             type: 'basic',
    //             link: '/ho-so/dang-thu-hoi',
    //         },
    //         {
    //             id: 'ho-so.dang-dieu-chinh',
    //             title: 'Xử lý đề xuất điều chỉnh kết quả',
    //             type: 'basic',
    //             link: '/ho-so/dang-dieu-chinh',
    //         },
    //         {
    //             id: 'ho-so.theo-doi',
    //             title: 'Hồ sơ đang theo dõi',
    //             type: 'basic',
    //             link: '/ho-so/theo-doi',
    //         },
    //         // {
    //         //     id: 'yeu-cau',
    //         //     title: 'Quản lý đề xuất',
    //         //     type: 'basic',
    //         //     link: '/yeu-cau',
    //         //     userRole: [roles.ADMIN_PROCESS],
    //         // },
    //     ],
    // },

    {
        id: 'doanh-nghiep',
        title: 'Doanh nghiệp ',
        type: 'group',
        userRole: [roles.USER],
        children: [
            {
                id: 'doanh-nghiep.thutuc',
                title: 'Danh sách hồ sơ ',
                type: 'basic',
                link: '/doanh-nghiep/danh-sach-thu-tuc',
                // children: [
                //     {
                //         id: 'doanh-nghiep.san-pham-trong-nuoc',
                //         title: 'Công bố sản phẩm ',
                //         type: 'basic',
                //         link: '/doanh-nghiep/san-pham-trong-nuoc',
                //     },
                //     {
                //         id: 'doanh-nghiep.giay-phep-attp',
                //         title: 'Xin cấp giấy phép ATTP ',
                //         type: 'basic',
                //         link: '/doanh-nghiep/giay-phep-attp'
                //     }
                // ]
            },
            {
                id: 'kho-luu-tru',
                title: 'Quản lý kho lưu trữ',
                type: 'basic',
                link: '/kho-luu-tru',
            },
            {
                id: 'thong-tin-doanh-nghiep',
                title: 'Thông tin chữ ký',
                type: 'basic',
                link: '/doanh-nghiep/thong-tin-doanh-nghiep',
            },
        ],
    },
    {
        id: 'tra-cuu',
        title: 'Tra cứu ',
        type: 'group',
        userRole: [roles.USER],
        children: [
            {
                id: 'tra-cuu.ho-so',
                title: 'Tra cứu hồ sơ',
                type: 'basic',
                link: '/ho-so/tra-cuu',
            },
        ],
    },
    {
        id: 'admin_process',
        type: 'group',
        title: 'Quản lý quy trình',
        userRole: [roles.ADMIN_PROCESS],
        children: [
            {
                id: 'trang-thai',
                title: 'Danh sách trạng thái',
                type: 'basic',
                link: '/trang-thai',
            },
            {
                id: 'quy-trinh',
                title: 'Danh sách quy trình',
                type: 'basic',
                link: '/quy-trinh',
            },
            {
                id: 'loai-van-ban',
                title: 'Danh sách loại văn bản',
                type: 'basic',
                link: '/loai-van-ban',
            },
            {
                id: 'dieu-khoan',
                title: 'Quản lý điều khoản',
                type: 'basic',
                link: '/dieu-khoan',
            },
            {
                id: 'tien-chat',
                title: 'Quản lý tiền chất',
                type: 'basic',
                link: '/tien-chat',
            },
        ],
    },
    {
        id: 'admin_system',
        type: 'group',
        title: 'Quản lý hệ thống',
        userRole: [roles.ADMIN_SYSTEM],
        children: [
            {
                id: 'chuc-danh',
                title: 'Quản lý chức danh',
                type: 'basic',
                link: '/chuc-danh',
            },
            {
                id: 'nguoi-dung',
                title: 'Quản lý người dùng',
                type: 'basic',
                link: '/nguoi-dung',
            },
            {
                id: 'nhom-nguoi-dung',
                title: 'Quản lý nhóm người dùng',
                type: 'basic',
                link: '/nhom-nguoi-dung',
            },
        ],
    },
    {
        id: 'chia-se',
        title: 'Chia sẻ hồ sơ ',
        type: 'group',
        userRole: [roles.SHARE_DATA],
        children: [
            {
                id: 'chia-se.ho-so',
                title: 'Chia sẻ hồ sơ',
                type: 'basic',
                link: '/ho-so/chia-se',
            },
        ],
    },
];
export const compactNavigation: FuseNavigationItem[] = [
    {
        id: 'home',
        title: 'Home',
        tooltip: 'Home',
        type: 'aside',
        userRole: [roles.ADMIN_PROCESS, roles.ADMIN_SYSTEM, roles.USER],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },
    {
        id: 'ho-so',
        title: 'Quản lý hồ sơ',
        tooltip: 'Quản lý hồ sơ',
        type: 'aside',
        userRole: [roles.ADMIN_PROCESS],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },

    {
        id: 'admin_process',
        type: 'aside',
        title: 'Quản lý quy trình',
        tooltip: 'Quản lý quy trình',
        userRole: [roles.ADMIN_PROCESS],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },
    {
        id: 'admin_system',
        type: 'aside',
        title: 'Quản lý hệ thống',
        tooltip: 'Quản lý hệ thống',
        userRole: [roles.ADMIN_SYSTEM],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },
];
export const futuristicNavigation: FuseNavigationItem[] = [
    {
        id: 'home',
        title: 'Home',
        tooltip: 'Home',
        type: 'group',
        icon: 'heroicons_outline:home',
        userRole: [roles.ADMIN_PROCESS, roles.ADMIN_SYSTEM, roles.USER],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },
    {
        id: 'ho-so',
        title: 'Quản lý hồ sơ',
        tooltip: 'Quản lý hồ sơ',
        type: 'group',
        icon: 'heroicons_outline:clipboard-document-list',
        userRole: [roles.ADMIN_PROCESS],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },

    {
        id: 'admin_process',
        type: 'group',
        title: 'Quản lý quy trình',
        tooltip: 'Quản lý quy trình',
        icon: 'heroicons_outline:cpu-chip',
        userRole: [roles.ADMIN_PROCESS],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },
    {
        id: 'admin_system',
        type: 'group',
        title: 'Quản lý hệ thống',
        tooltip: 'Quản lý hệ thống',
        icon: 'heroicons_outline:cog-6-tooth',
        userRole: [roles.ADMIN_SYSTEM],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },
];
export const horizontalNavigation: FuseNavigationItem[] = [
    {
        id: 'home',
        title: 'Home',
        tooltip: 'Home',
        type: 'group',
        icon: 'heroicons_outline:home',
        userRole: [roles.ADMIN_PROCESS, roles.ADMIN_SYSTEM, roles.USER],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },
    {
        id: 'ho-so',
        title: 'Quản lý hồ sơ',
        tooltip: 'Quản lý hồ sơ',
        type: 'group',
        icon: 'heroicons_outline:clipboard-document-list',
        userRole: [roles.ADMIN_PROCESS],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },

    {
        id: 'admin_process',
        type: 'group',
        title: 'Quản lý quy trình',
        tooltip: 'Quản lý quy trình',
        icon: 'heroicons_outline:cpu-chip',
        userRole: [roles.ADMIN_PROCESS],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },
    {
        id: 'admin_system',
        type: 'group',
        title: 'Quản lý hệ thống',
        tooltip: 'Quản lý hệ thống',
        icon: 'heroicons_outline:cog-6-tooth',
        userRole: [roles.ADMIN_SYSTEM],
        children: [], // This will be filled from defaultNavigation so we don't have to manage multiple sets of the same navigation
    },
];
