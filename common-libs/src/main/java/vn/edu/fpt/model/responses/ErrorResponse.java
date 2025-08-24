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
@JsonTypeName("error")
public class ErrorResponse extends BaseResponse {
    private String description;

    public ErrorResponse(int statusCode, Date timestamp, String message, String description) {
        super(statusCode, timestamp, message, false);
        this.description = description;
    }

    public ErrorResponse(int statusCode, String message, String description) {
        this(statusCode, new Date(), message, description);
    }

    // Setter for Jackson deserialization
    public void setDescription(String description) {
        this.description = description;
    }
}
