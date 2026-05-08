package com.laboratory.dto;

import lombok.Data;

@Data
public class CreateLabRequest {
    private Long campusId;
    private String name;
    private String location;
    private String description;
}
