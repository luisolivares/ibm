package com.ibm.domain.person.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ibm.domain.person.model.enumerated.Sexo;
import com.ibm.domain.person.model.enumerated.TipoDocumento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Objeto de solicitud que representa los datos personales de una persona.")
public class PersonaRequest implements Serializable {

    @Schema(
            description = "Nombres de la persona.",
            example = "Juan Carlos",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "El campo nombres es obligatorio")
    @NotNull(message = "El campo nombres es obligatorio")
    private String nombres;

    @Schema(
            description = "Apellidos de la persona.",
            example = "Pérez Gómez",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "El campo apellidos es obligatorio")
    @NotNull(message = "El campo apellidos es obligatorio")
    private String apellidos;

    @Schema(
            description = "Edad de la persona.",
            example = "35",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "El campo edad es obligatorio")
    private int edad;

    @Schema(
            description = "Sexo de la persona (por ejemplo, MASCULINO o FEMENINO).",
            example = "MASCULINO",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "El campo sexo es obligatorio")
    @JsonProperty(value = "sexo")
    @Enumerated(EnumType.STRING)
    private Sexo sexo;

    @Schema(
            description = "Tipo de documento de identidad (por ejemplo, CEDULA, PASAPORTE).",
            example = "CEDULA",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "El campo tipo de documento es obligatorio")
    @JsonProperty(value = "tipoDocumento")
    @Enumerated(EnumType.STRING)
    private TipoDocumento tipoDocumento;

    @Schema(
            description = "Número de documento de la persona.",
            example = "12345678",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "El campo documento es obligatorio")
    @NotNull(message = "El campo documento es obligatorio")
    private String documento;

}