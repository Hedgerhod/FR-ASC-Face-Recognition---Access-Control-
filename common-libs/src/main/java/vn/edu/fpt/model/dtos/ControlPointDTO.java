package vn.edu.fpt.model.dtos;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ControlPointDTO {
    private Long id;
    private String name;
    private String location;
    private String description;
    private Integer customerPackageID;
} 