package vn.gov.moit.service.dto.custom.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import java.io.Serializable;
import java.time.Instant;
import java.util.*;
import lombok.*;
import vn.gov.moit.domain.StepStatus;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.service.dto.StepInProcessDTO;
import vn.gov.moit.service.dto.StepStatusDTO;
import vn.gov.moit.service.dto.UserGroupDTO;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateUpdateProcessDto implements Serializable {

    private UUID id;

    private String name;

    private String code;

    private LoaiQuyTrinhEnum loaiQuyTrinh;

    private Instant createdDate;

    private String createdName;

    private Instant modifiedDate;

    private String modifiedName;

    private Boolean isDeleted = false;

    private Instant deletedDate;

    private String deletedName;

    private Boolean isActivated = true;

    private StepStatusDTO initStepStatus;

    private StepStatusDTO initNSWWithDrawStatus;

    private StepStatusDTO approveNSWWithDrawStatus;

    private StepStatusDTO initNSWEditStatus;

    private StepStatusDTO approveNSWEditStatus;

    private StepStatusDTO recievePaidInfoNswStatus;

    private List<StepInProcessDTO> stepInProcesses = new ArrayList<>();

    private Set<UserGroupDTO> userGroupList = new HashSet<>();
}
