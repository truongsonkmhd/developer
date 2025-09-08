package vn.gov.moit.util.mail.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RecipientDTO {
    private String email;
    private String type; // "TO", "CC", "BCC"

}
