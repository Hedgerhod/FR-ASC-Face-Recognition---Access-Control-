package vn.edu.fpt.model.responses;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.fpt.model.enums.AccessResult;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FaceScanResponse {
    
    private boolean accessGranted;
    private String message;
    private Integer registeredPersonId;
    private String personName;
    private AccessResult accessResult;
    private Long accessLogId;
    
    public static FaceScanResponse granted(Integer registeredPersonId, String personName, Long accessLogId) {
        return new FaceScanResponse(true, "Access granted", registeredPersonId, personName, AccessResult.GRANTED, accessLogId);
    }
    
    public static FaceScanResponse denied(String reason, Long accessLogId) {
        return new FaceScanResponse(false, reason, null, null, AccessResult.DENIED, accessLogId);
    }
    
    public static FaceScanResponse error(String errorMessage) {
        return new FaceScanResponse(false, errorMessage, null, null, AccessResult.ERROR, null);
    }
}
