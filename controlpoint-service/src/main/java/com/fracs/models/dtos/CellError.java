package com.fracs.models.dtos;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Setter
public class CellError {
    private int rowIndex;
    private int colIndex;
    private String errorMessage;
}

