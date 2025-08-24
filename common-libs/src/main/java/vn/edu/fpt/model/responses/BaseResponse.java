package vn.edu.fpt.model.responses;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = SuccessResponse.class, name = "success"),
        @JsonSubTypes.Type(value = ErrorResponse.class, name = "error")
})
public abstract class BaseResponse {
    private int statusCode;
    private Date timestamp;
    private String message;
    private boolean success;
}
