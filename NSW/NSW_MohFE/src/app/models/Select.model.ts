import { FormControl } from "@angular/forms";

export interface SelectDataState {
    allList: any[];        // Chứa toàn bộ dữ liệu lấy từ API
    filteredList: any[];   // Dữ liệu đã lọc theo search
    searchTerm: FormControl;    // Từ khóa tìm kiếm
    loading: boolean;      // Đang load dữ liệu
}
