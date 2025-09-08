package vn.gov.moit.service.custom.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentHistory;
import vn.gov.moit.domain.Invoice;
import vn.gov.moit.domain.PaymentInfor;
import vn.gov.moit.p07.Nsw07BackendService;
import vn.gov.moit.repository.DocumentHistoryRepository;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.InvoiceRepository;
import vn.gov.moit.repository.StatusRepository;
import vn.gov.moit.repository.documentDetail.PaymentInforRepository;
import vn.gov.moit.security.SecurityUtils;
import vn.gov.moit.service.custom.IDocumentInvoiceService;
import vn.gov.moit.service.custom.ws.constant.ServiceMessageConstant;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.InvoiceDto;
import vn.gov.moit.service.dto.custom.PaymentInforDto;
import vn.gov.moit.service.dto.custom.response.file.FileCustomDto;
import vn.gov.moit.service.dto.custom.ws.ResponseDto;
import vn.gov.moit.service.mapper.InvoiceMapper;
import vn.gov.moit.service.mapper.custom.PaymentInforMapper;
import vn.gov.moit.util.fileServer.FileServerUtil;
import vn.gov.moit.util.fileServer.dto.FileDataDTO;
import vn.gov.moit.util.fileServer.dto.FileDataResponse;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class DocumentInvoiceServiceImpl implements IDocumentInvoiceService {
    private final PaymentInforRepository paymentInforRepository;
    private final PaymentInforMapper paymentInforMapper;
    @Value("${file-server-util.call-api.base-url}")
    private String BASE_URL_FILE_SERVICE;

    private final FileServerUtil fileServerUtil;
    private final DocumentRepository documentRepository;
    private final InvoiceMapper invoiceMapper;
    private final InvoiceRepository invoiceRepository;
    private final Nsw07BackendService nsw07BackendService;
    private final StatusRepository statusRepository;
    private final DocumentHistoryRepository documentHistoryRepository;

    @Override
    @Transactional
    public boolean thanhToan(InvoiceDto invoiceDto, UUID documentId) {
        try {
            Document thuTuc = documentRepository.findById(documentId).orElseThrow(EntityNotFoundException::new);
            PaymentInfor paymentInfor = paymentInforRepository.findByDocument_Id(documentId).orElseThrow(() -> new EntityNotFoundException("Bạn chưa được phép thanh toán"));
            String nswCode = thuTuc.getNswCode();
            Invoice invoice = invoiceMapper.toEntity(invoiceDto);
            FileDataDTO fileDataDTO = FileDataDTO.builder()
                .base64Data(invoiceDto.getFileBase64Content())
                .nswCode(thuTuc.getNswCode())
                .fileName(invoiceDto.getFileName())
                .build();
            //upload minh chứng thanh toán
            FileDataResponse fileDataResponse = fileServerUtil.uploadFile(fileDataDTO);

            invoice.setLink(BASE_URL_FILE_SERVICE + "/files/get?id=" + fileDataResponse.getId());
            invoice.setIdInFileServer(fileDataResponse.getId());
            invoice.setPaymentInfor(paymentInfor);
            invoice.setFileName(invoiceDto.getFileName());
//            invoice.setPaymentDate(Instant.now());
//            invoice.setHandler(username);
            invoice = invoiceRepository.save(invoice);
            InvoiceDto sendPaymentConfirm = this.invoiceMapper.toDto(invoice);
            sendPaymentConfirm.setFileBase64Content(invoiceDto.getFileBase64Content());

            ResponseDto paymentResponse = this.nsw07BackendService.payment(nswCode, sendPaymentConfirm);
            boolean paymentStatus = ServiceMessageConstant.MsgFunction.FUNCTION_05.equals(paymentResponse.getResponsePayload().getEnvelope().getHeader().getSubject().getFunction());

            if (paymentStatus) {
                thuTuc.setStatus(statusRepository.findByCode("WAIT_FOR_PAYMENT_APPROVAL").orElseThrow(() -> new EntityNotFoundException("Không tìm thấy trạng thái")));
            }

            documentRepository.save(thuTuc);

            DocumentHistory documentHistory = new DocumentHistory();
            documentHistory.setDocument(thuTuc);
            documentHistory.setAction(ProcessActionDocEnum.WAIT_FOR_APPROVE.name());
            documentHistory.setTitle("Doanh nghiệp thanh toán");
            documentHistory.setContent("Doanh nghiệp thanh toán");
            documentHistory.setReason("");
            documentHistory.setIsCallNsw(false);
            documentHistory.setIsSuccess(true);
            documentHistory.setProcessingTime(Instant.now());
            documentHistory.setProcessorName(ServiceMessageConstant.NSW_NAME);
            documentHistoryRepository.save(documentHistory);

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentInforDto paymentInfo(UUID documentId) {
        PaymentInfor paymentInfor = paymentInforRepository.findByDocument_Id(documentId).orElse(null);
        if (paymentInfor != null) {
            PaymentInforDto paymentInforDto = paymentInforMapper.toDto(paymentInfor);
            if (paymentInfor.getIdInFileServer() != null) {
                String base64Image = fileServerUtil.base64File(paymentInfor.getIdInFileServer());
                paymentInforDto.setFileBase64Content(base64Image);
            }
            return paymentInforDto;
        }
        return new PaymentInforDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InvoiceDto> getLichSuThanhToan(UUID documentId, Pageable pageable) {
        log.debug("Lich su thanh toan by documentId: {}, Pageable: {}", documentId, pageable);
        Document document = this.documentRepository.findById(documentId).orElseThrow();
        Page<Invoice> page = this.invoiceRepository.findByPaymentInfor_Document(document, pageable);
        List<InvoiceDto> list = page.getContent().stream().map(invoiceMapper::toDto).toList();
        return new PageImpl<>(list, page.getPageable(), page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentAttachmentDTO previewImgInvoice(UUID id) {
        Invoice invoice = invoiceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        try {
            String base64File = getBase64File(invoice.getIdInFileServer());
            DocumentAttachmentDTO result = new DocumentAttachmentDTO();
            result.setFileBase64Content(base64File);
            result.setFileName(invoice.getFileName());
            return result;
        } catch (Exception e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public FileCustomDto downloadImgInvoice(UUID id) {
        Invoice invoice = invoiceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
        ByteArrayResource byteArrayResource = getByteArray(invoice.getIdInFileServer());
        return FileCustomDto.builder()
            .fileName(invoice.getFileName())
            .bytes(byteArrayResource.getByteArray())
            .build();
    }

    private String getBase64File(UUID idFileServer) {
        return fileServerUtil.base64File(idFileServer);
    }

    private ByteArrayResource getByteArray(UUID idFileServer) {
        return fileServerUtil.ByteArrayResourceById(idFileServer);
    }
}
