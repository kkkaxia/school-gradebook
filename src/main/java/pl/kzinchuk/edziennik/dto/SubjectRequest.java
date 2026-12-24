package pl.kzinchuk.edziennik.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubjectRequest(@NotBlank(message = "Podaj nazwę przedmiotu") @Size(max = 100) String name) {
}
