package vn.gov.moit.web.rest.custom.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import vn.gov.moit.service.custom.ws.IDocument01ServiceService;
import vn.gov.moit.service.dto.custom.ws.*;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.mock.http.server.reactive.MockServerHttpRequest.post;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(Document01WebServiceController.class)
public class Document01WebServiceControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IDocument01ServiceService document01Service;

    @Test
    void testValidationError_onMissingRequiredField_shouldReturn400() throws Exception {
        HSMoi01Dto dto = new HSMoi01Dto(); // All fields null → validation will fail
        ContentDto contentDto = new ContentDto();
        contentDto.setHoso(dto);

        RequestDto requestDto = new RequestDto(
            new PayloadDto(
                new EnvelopeDto(
                    new HeaderDto(
                        new ReferenceDto("ref", UUID.randomUUID()),
                        new FromDto("test", "test", "VN", "BYT", "BYT"),
                        new ToDto("test", "123456789", "VN", "NSW", "DN"),
                        new SubjectDto("10", "10", "01", "INVALID", "2025", "INVALID", Instant.now())
                    ),
                    new BodyDto(contentDto, null),
                    null
                )
            )
        );

        ObjectMapper mapper = new ObjectMapper();
        mapper.findAndRegisterModules(); // for Instant

        mockMvc.perform(MockMvcRequestBuilders
                .post("/api/document-01/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(requestDto)))
            .andExpect(status().isBadRequest());

    }
}
