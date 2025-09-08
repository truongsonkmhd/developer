package vn.gov.moit.service.custom;

import org.springframework.data.domain.Pageable;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.service.dto.custom.request.dashboard.DashBoardRequestDto;
import vn.gov.moit.service.dto.custom.request.search.DocumentSearchDto;
import vn.gov.moit.service.dto.custom.request.ws.ResponseSupplementDto;
import vn.gov.moit.service.dto.custom.response.DocumentCustomResponseDTO;
import vn.gov.moit.service.dto.custom.response.PermissionEditRetrieveLicenseDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.dashboard.DashBoardResponseDto;
import vn.gov.moit.util.ws.common.sendMessage.MoitSendRequestDto;
import vn.gov.moit.util.ws.common.sendMessage.MoitSendResponseDto;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

public interface IDocumentCustomService {
    IResponseMessage searchListDocumentNeedToProcess(DocumentSearchDto documentSearchDto, Pageable pageable, String ...explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllListDocumentNeedToProcess(DocumentSearchDto documentSearchDto, Pageable pageable, String ...explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchListDocumentCanBeLicensing(DocumentSearchDto documentSearchDto, Pageable pageable);
    IResponseMessage searchAllListDocumentCanBeLicensing(DocumentSearchDto documentSearchDto, Pageable pageable);
    IResponseMessage searchListDocumentNeedToProcessRetrieveLicense(DocumentSearchDto documentSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllListDocumentNeedToProcessRetrieveLicense(DocumentSearchDto documentSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    IResponseMessage searchListDocumentNeedToProcessEditLicense(DocumentSearchDto documentSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllListDocumentNeedToProcessEditLicense(DocumentSearchDto documentSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllListDocumentNeedToAction(ProcessActionDocEnum action, DocumentSearchDto documentSearchDto, LoaiQuyTrinhEnum loaiQuyTrinhEnum, Pageable pageable);
    IResponseMessage searchListDocument(DocumentSearchDto documentSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllListDocument(DocumentSearchDto documentSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    IResponseMessage searchListDocumentCanBeRetrieveLicense(DocumentSearchDto documentSearchDto, Pageable pageable);
    IResponseMessage searchAllListDocumentCanBeRetrieveLicense(DocumentSearchDto documentSearchDto, Pageable pageable);
    IResponseMessage searchListDocumentCanBeEditLicense(DocumentSearchDto documentSearchDto, Pageable pageable);
    IResponseMessage searchAllListDocumentCanBeEditLicense(DocumentSearchDto documentSearchDto, Pageable pageable);
    IResponseMessage searchListDocumentLicensed(DocumentSearchDto documentSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllListDocumentLicensed(DocumentSearchDto documentSearchDto, Pageable pageable) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllListDocumentLicensedAllUser(DocumentSearchDto documentSearchDto, Pageable pageable, Integer isExportedLicenseToPdfStr) throws ExecutionException, InterruptedException;
    IResponseMessage searchListAllDocumentLicensedAllUser(DocumentSearchDto documentSearchDto, Integer isExportedLicenseToPdfStr) throws ExecutionException, InterruptedException;
    IResponseMessage searchListDocumentSentRequestDocumentLicense(DocumentSearchDto documentSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllListDocumentSentRequestDocumentLicense(DocumentSearchDto documentSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchListDocumentProcessed(DocumentSearchDto documentSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllListDocumentProcessed(DocumentSearchDto documentSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage checkRecallDocOrGiveBackByDocument(UUID documentId);
    IResponseMessage hasGiveBackRequestByDocuments(Pageable pageable, List<UUID> documentIds, String... explainFields) throws ExecutionException, InterruptedException;

    PermissionEditRetrieveLicenseDto getPermissionEditRetrieveLicenseByDocument(UUID documentId);
    Map<UUID, PermissionEditRetrieveLicenseDto> getPermissionEditRetrieveLicenseByDocuments(List<UUID> documentIds);
    IResponseMessage searchDocumentCanExecuteAction(ProcessActionDocEnum action, LoaiQuyTrinhEnum loaiQuyTrinh, DocumentSearchDto documentSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllDocumentCanExecuteAction(ProcessActionDocEnum action, LoaiQuyTrinhEnum loaiQuyTrinh, DocumentSearchDto documentSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllListDocumentCanExecuteAction(ProcessActionDocEnum action, LoaiQuyTrinhEnum loaiQuyTrinh, DocumentSearchDto documentSearchDto, String... explainFields) throws ExecutionException, InterruptedException;

    // share data \\

        // danh sách hồ sơ đã cấp phép và có thể chia sẻ dữ liệu \\
    IResponseMessage searchDocumentLicensedShareData(DocumentSearchDto documentSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;
    IResponseMessage searchAllDocumentLicensedShareData(DocumentSearchDto documentSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException;

    // DashBoard \\
    DashBoardResponseDto countDocumentNeedToProcess(DashBoardRequestDto dashBoardRequestDto);
    DashBoardResponseDto countDocumentLicensed(DashBoardRequestDto dashBoardRequestDto);
    DashBoardResponseDto countDocumentNeedToProcessEditLicense(DashBoardRequestDto dashBoardRequestDto);
    DashBoardResponseDto countDocumentNeedToProcessRetrieveLicense(DashBoardRequestDto dashBoardRequestDto);
    DashBoardResponseDto countDocumentFollowing(DashBoardRequestDto dashBoardRequestDto);
    DashBoardResponseDto countDocument(DashBoardRequestDto dashBoardRequestDto);

    // full data (lấy thông tin hồ sơ kèm các thông bên trong như tiêền chất, ...) \\
    DocumentCustomResponseDTO getFullDataById(UUID documentId);
    List<DocumentCustomResponseDTO> getFullDataByIds(Set<UUID> documentIds);

    // lấy số công văn tiền xuất khẩu gửi C04(BCA)
    String getDispatchNumberByDocument(UUID documentId);
    Map<UUID, String> getDispatchNumberByDocuments(Set<UUID> documentIds);

    ResponseSupplementDto supplementReq(MoitSendRequestDto moitSendRequestDto);

    MoitSendResponseDto acceptSupplementReq(MoitSendRequestDto moitSendRequestDto);

}
