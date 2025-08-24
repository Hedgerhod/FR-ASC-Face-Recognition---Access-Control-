package vn.edu.fpt.model.dtos;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.fpt.model.enums.AccessDirection;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccessLogDTO {
    
    private Integer id;
    private Integer registeredPersonId;
    private String personName;
    private Integer controlPointId;
    private String controlPointName;
    private Instant accessTime;
    private String accessResult;
    private Instant createdAt;
    private Instant updatedAt;
    private AccessDirection accessDirection;
}
