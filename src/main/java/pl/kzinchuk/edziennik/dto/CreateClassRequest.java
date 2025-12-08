package pl.kzinchuk.edziennik.dto;

import lombok.Data;

@Data
public class CreateClassRequest {
    private String name;
    private Long supervisorId;
}