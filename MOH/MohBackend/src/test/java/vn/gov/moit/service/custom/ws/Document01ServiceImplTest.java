package vn.gov.moit.service.custom.ws;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentAttachment;
import vn.gov.moit.domain.NswStatus;
import vn.gov.moit.domain.documentDetail.Document01;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.NswStatusRepository;
import vn.gov.moit.repository.documentDetail.Document01Repository;
import vn.gov.moit.service.custom.ws.impl.Document01ServiceImpl;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.custom.ws.*;
import vn.gov.moit.service.mapper.DocumentAttachmentMapper;
import vn.gov.moit.util.FieldMappingUtil;
import vn.gov.moit.util.MappingDetail;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.wildfly.common.Assert.assertNotNull;

@ExtendWith(MockitoExtension.class)
@RunWith(SpringRunner.class)
@SpringBootTest
public class Document01ServiceImplTest {

    @Autowired
    private Document01ServiceImpl document01Service;

    @Autowired
    private DocumentRepository documentRepository;
    @Autowired private Document01Repository document01Repository;

    @Autowired
    private FieldMappingUtil fieldMappingUtil;
    @Autowired private NswStatusRepository nswStatusRepository;
    @Autowired private DocumentAttachmentMapper documentAttachmentMapper;

    // Add other required mocks or dependencies if used in wsInitDocument()

    @Test
    void testWsSendDocument01_validInput_shouldReturnResponseDto() {
        // Prepare mock RequestDto
        String nswCode = "NSW123";
        HSMoi01Dto hsMoi01Dto = new HSMoi01Dto(
            "123456789",               // ma_so_thue
            "Test Co",                 // ten_dn
            "123 Street",              // dia_chi
            "0123456789",              // dien_thoai_dn
            "123456789",               // fax_dn (can be null if not provided)
            "test@example.com",        // email_dn
            "01",                      // ma_tinh_thanhpho
            "Hanoi",                   // tinh_thanhpho
            "01",                      // ma_phuong_xa (can be null if not provided)
            "Phuong Xa",               // phuong_xa (can be null if not provided)
            "GCN001",                  // so_gcncs_attp
            Instant.now(),             // ngay_cap
            "BYT",                     // noi_cap
            "Product",                 // ten_san_pham
            "Sugar, Salt",             // thanh_phan
            null,               // chi_tieu_chat_luong
            "12 months",               // thoi_gian_su_dung
            "Box",                     // quy_cach_dong_goi
            "Factory Address",         // ten_dia_chi_co_so_sx
            "Standard ABC",            // quy_chuan_ky_thuat (can be null if not provided)
            "Decree XYZ",              // thong_tu_bo_nganh (can be null if not provided)
            "Standard DEF",            // quy_chuan_ky_thuat_dp (can be null if not provided)
            "ISO 9001",                // tieu_chuan_quoc_gia (can be null if not provided)
            "ISO 14001",               // tieu_chuan_quoc_te (can be null if not provided)
            "Production Standard",     // tieu_chuan_san_xuat (can be null if not provided)
            List.of(new TepTinDto("mau", "SGVsbG8sIHdvcmxkIQ==", "file.pdf", "file", "link", UUID.randomUUID())),  // ds_teptin
            List.of(new MauNhanSPDto("Product A", "SGVsbG8sIHdvcmxkIQ==", "link")),  // ds_nhan_sp (replace MauNhanSPDto constructor as needed)
            "Mr. Sign",                // ten_nguoi_ky
            "Director",                // chuc_danh
            "Hanoi",                   // dia_diem_ky
            Instant.now(),              // ngay_ky,
            "Anh Dương",
            "ĐẠI TƯỚNG",
            "AVC",
            "A",
            "a"
        );



        ContentDto contentDto = new ContentDto();
        contentDto.setHoso(hsMoi01Dto);

        RequestDto requestDto = new RequestDto(
            new PayloadDto(
                new EnvelopeDto(
                    new HeaderDto(
                        new ReferenceDto("ref", UUID.randomUUID()),
                        new FromDto("test", "test", "VN", "BYT", "BYT"),
                        new ToDto("test", "123456789", "VN", "NSW", "DN"),
                        new SubjectDto("1.001422", "10", "01", nswCode, "2025", nswCode, Instant.now())
                    ),
                    new BodyDto(contentDto, null),
                    null
                )
            )
        );

        Document mockDocument = new Document();
        mockDocument.setNswCode(nswCode);
        Document01 mockDoc01 = new Document01();
        mockDoc01.setDocument(mockDocument);
//
//        when(documentRepository.findByNswCode(nswCode)).thenReturn(Optional.empty());
//        when(documentRepository.save(any())).thenReturn(mockDocument);
//        when(document01Repository.save(any())).thenReturn(mockDoc01);
//        when(nswStatusRepository.findByCode("WAIT_FOR_APPROVE")).thenReturn(Optional.of(new NswStatus()));
//        when(documentAttachmentMapper.toEntity((DocumentAttachmentDTO) any())).thenReturn(new DocumentAttachment());

        ResponseDto responseDto = document01Service.wsSendDocument01(hsMoi01Dto, requestDto);

        assertNotNull(responseDto);
        assertNotNull(responseDto.getResponsePayload().getEnvelope().getBody().getContent().getThongbao());
    }

    @Test
    void testWsSendDocument01_shouldThrowSystemError() {
        String nswCode = "ERROR123";
        HSMoi01Dto hsMoi01Dto = new HSMoi01Dto();

        RequestDto requestDto = new RequestDto(
            new PayloadDto(
                new EnvelopeDto(
                    new HeaderDto(null, null, null,
                        new SubjectDto("10", "10", "01", nswCode, "2025", nswCode, Instant.now())),
                    new BodyDto(new ContentDto(), null),
                    null
                )
            )
        );

//        when(documentRepository.findByNswCode(nswCode)).thenThrow(new RuntimeException("Some internal error"));

        RuntimeException thrown = assertThrows(RuntimeException.class, () ->
            document01Service.wsSendDocument01(hsMoi01Dto, requestDto)
        );

        assertEquals("System error", thrown.getMessage());
    }
}

