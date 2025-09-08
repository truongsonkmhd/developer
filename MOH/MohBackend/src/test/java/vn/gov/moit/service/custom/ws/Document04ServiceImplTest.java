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
import vn.gov.moit.domain.documentDetail.Document04;
import vn.gov.moit.repository.DocumentRepository;
import vn.gov.moit.repository.NswStatusRepository;
import vn.gov.moit.repository.documentDetail.Document04Repository;
import vn.gov.moit.service.custom.ws.impl.Document04ServiceImpl;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.custom.ws.*;
import vn.gov.moit.service.mapper.DocumentAttachmentMapper;
import vn.gov.moit.util.FieldMappingUtil;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(SpringRunner.class)
@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class Document04ServiceImplTest {

    @Autowired
    private Document04ServiceImpl document04Service;

    @Autowired
    private DocumentRepository documentRepository;
    @Autowired private Document04Repository document04Repository;
    @Autowired private FieldMappingUtil fieldMappingUtil;
    @Autowired private NswStatusRepository nswStatusRepository;
    @Autowired private DocumentAttachmentMapper documentAttachmentMapper;

    // Add other required mocks or dependencies if used in wsInitDocument()

//    @Test
//    void testWsSendDocument04_validInput_shouldReturnResponseDto() {
//        // Prepare mock RequestDto
//        String nswCode = "NSW124";
//        HSMoi04Dto hsMoi04Dto = new HSMoi04Dto(
//            "123456789", "Test Co", "123 Street", "0123456789", null, "test@example.com",
//            "01", "Hanoi", null, null, "Factory Address",
//            List.of(new TepTinDto("mau", "pdf", "SGVsbG8sIHdvcmxkIQ==", "file.pdf", "link")),
//            "Mr. Sign", "Director", "Hanoi", Instant.now(), "A", "B", "C", "D"
//        );
//
//        ContentDto contentDto = new ContentDto();
//        contentDto.setHoso(hsMoi04Dto);
//
//        RequestDto requestDto = new RequestDto(
//            new PayloadDto(
//                new EnvelopeDto(
//                    new HeaderDto(
//                        new ReferenceDto("ref", UUID.randomUUID()),
//                        new FromDto("test", "test", "VN", "BYT", "BYT"),
//                        new ToDto("test", "123456789", "VN", "NSW", "DN"),
//                        new SubjectDto("1.008435", "10", "01", nswCode, "2025", nswCode, Instant.now())
//                    ),
//                    new BodyDto(contentDto, null),
//                    null
//                )
//            )
//        );
//
//        Document mockDocument = new Document();
//        mockDocument.setNswCode(nswCode);
//        Document04 mockDoc04 = new Document04();
//        mockDoc04.setDocument(mockDocument);
//
////        when(documentRepository.findByNswCode(nswCode)).thenReturn(Optional.empty());
////        when(documentRepository.save(any())).thenReturn(mockDocument);
////        when(document04Repository.save(any())).thenReturn(mockDoc04);
////        when(nswStatusRepository.findByCode("WAIT_FOR_APPROVE")).thenReturn(Optional.of(new NswStatus()));
////        when(documentAttachmentMapper.toEntity((DocumentAttachmentDTO) any())).thenReturn(new DocumentAttachment());
//
//        ResponseDto responseDto = document04Service.wsSendDocument04(hsMoi04Dto, requestDto);
//
//        assertNotNull(responseDto);
//        assertNotNull(responseDto.getResponsePayload().getEnvelope().getBody().getContent().getThongbao());
//    }

    @Test
    void testWsSendDocument04_shouldThrowSystemError() {
        String nswCode = "ERROR123";
        HSMoi04Dto hsMoi04Dto = new HSMoi04Dto();

        RequestDto requestDto = new RequestDto(
            new PayloadDto(
                new EnvelopeDto(
                    new HeaderDto(
                        new ReferenceDto("ref", UUID.randomUUID()),
                        new FromDto("test", "test", "VN", "BYT", "BYT"),
                        new ToDto("test", "123456789", "VN", "NSW", "DN"),
                        new SubjectDto("10", "10", "01", nswCode, "2025", nswCode, Instant.now())
                    ),
                    new BodyDto(new ContentDto(), null),
                    null
                )
            )
        );

//        when(documentRepository.findByNswCode(nswCode)).thenThrow(new RuntimeException("Some internal error"));

        RuntimeException thrown = assertThrows(RuntimeException.class, () ->
            document04Service.wsSendDocument04(hsMoi04Dto, requestDto)
        );

        assertEquals("System error", thrown.getMessage());
    }
}

