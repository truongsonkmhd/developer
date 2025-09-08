export interface IUserBytModel {
  username?: string;

  // thông tin tài khoản
  loaidoituong?: number;
  ten?: string;
  loaihinh?: number;
  ten_quocte?: string;
  quyetdinhthanhlap?: string;
  ngaysinh?: string;
  quoctich?: string;
  gioitinh?: number;
  madinhdanh?: string;
  loai?: number;
  ngaycap?: string;
  noicap?: string;
  email?: string;
  dienthoai?: string;
  fax?: string;

  // địa chỉ
  tinh_ma?: string;
  tinh_ten?: string;
  huyen_ma?: string;
  huyen_ten?: string;
  xa_ma?: string;
  xa_ten?: string;

  // người đại diện
  ndd_ten?: string;
  ndd_chucdanh?: string;
  ndd_madinhdanh?: string;
  ndd_ngaycap?: string;
  ndd_noicap?: string;
  ndd_dienthoai?: string;
}
