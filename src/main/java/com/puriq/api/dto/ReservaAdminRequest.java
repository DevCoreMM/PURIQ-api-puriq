
package com.puriq.api.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.*;

public record ReservaAdminRequest(

    @NotBlank
    String paquete,

    @NotNull
    @FutureOrPresent
    LocalDate fechaViaje,

    @NotNull
    @Min(1)
    @Max(20)
    Integer adultos,

    @NotNull
    @Min(0)
    @Max(19)
    Integer ninos,

    @NotBlank
    String hotel,

    @NotNull
    Boolean comidas,

    @NotNull
    Integer tourAdicional,

    @NotBlank
    String estado

) {

    public ReservaRequest convertirAReservaRequest() {

        return new ReservaRequest(
            paquete,
            fechaViaje,
            adultos,
            ninos,
            hotel,
            comidas,
            tourAdicional
        );
    }
}
