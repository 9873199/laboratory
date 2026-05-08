package com.laboratory.dto;

import lombok.Data;

@Data
public class CreateDeviceRequest {
    private Long labId;
    private String name;
    private String model;
    private Integer totalQuantity;
    private Boolean requiresApproval;
    private String description;
    private String status;
}
