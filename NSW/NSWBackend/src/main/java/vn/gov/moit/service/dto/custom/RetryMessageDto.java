package vn.gov.moit.service.dto.custom;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RetryMessageDto {

    private Object payload;
    private int attempt;
}
