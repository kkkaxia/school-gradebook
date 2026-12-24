package pl.kzinchuk.edziennik.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClassRequest(
        @NotBlank(message = "Podaj nazwę klasy") @Size(max = 20) String name,
        Long supervisorId) {
}
