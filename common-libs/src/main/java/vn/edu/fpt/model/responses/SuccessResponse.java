package vn.edu.fpt.model.responses;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonTypeName;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonTypeName("success")
public class SuccessResponse extends BaseResponse {
    private Object data;

    public SuccessResponse(int statusCode, String message, Object data) {
        super(statusCode, new Date(), message, true);
        this.data = data;
    }

    public SuccessResponse(int statusCode, String message) {
        this(statusCode, message, null);
    }

    public Object getData() {
        return data;
    }
}
