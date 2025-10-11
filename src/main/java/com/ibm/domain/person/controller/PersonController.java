package com.ibm.domain.person.controller;

import com.ibm.domain.person.model.entity.Persona;
import com.ibm.domain.person.model.enumerated.TipoDocumento;
import com.ibm.domain.person.model.request.PersonaRequest;
import com.ibm.domain.person.model.response.ResponseApiDTO;
import com.ibm.domain.person.service.PersonService;
import com.ibm.utils.ResponseUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/personas")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Tag(name = "Personas", description = "Endpoints para gestión de personas: CRUD completo")
public class PersonController {

    private final PersonService personaService;

    private final ResponseUtils responseUtils;

    @Operation(
            summary = "Listar todas las personas con paginación",
            description = "Retorna un listado de personas paginado",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Listado de personas exitoso",
                            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ResponseApiDTO.class))
                    ),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Persona>> listAllPaginate(
            @RequestParam(required = true, name = "pageNo", defaultValue = "0") @Min(0) int pageNo,
            @RequestParam(required = true, name = "pageSize", defaultValue = "10") @Min(1) @Max(100) int pageSize
    ) {
        return responseUtils.formatOKResponse(personaService.listadoPorPaginacion(pageNo, pageSize), HttpStatus.OK);
    }

    @Operation(
            summary = "Crear una nueva persona",
            description = "Crea una nueva persona en la base de datos",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Persona creada exitosamente",
                            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ResponseApiDTO.class))
                    ),
                    @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @PostMapping(value = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Persona> create(
            @Parameter(description = "Objeto persona a crear", required = true) @Valid @RequestBody PersonaRequest persona
    ) {
        return responseUtils.formatOKResponse(personaService.crear(persona), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Actualizar persona existente",
            description = "Actualiza los datos de una persona según tipoDocumento y documento",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Persona actualizada exitosamente",
                            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ResponseApiDTO.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Persona no encontrada", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @PutMapping(value = "/{tipoDocumento}/{documento}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Persona> update(
            @Parameter(description = "Objeto persona con los nuevos datos", required = true) @Valid @RequestBody PersonaRequest request,
            @Parameter(description = "Tipo de documento de la persona", required = true) @PathVariable("tipoDocumento") TipoDocumento tipoDocumento,
            @Parameter(description = "Número de documento de la persona", required = true) @PathVariable("documento") String documento
    ) {
        return responseUtils.formatOKResponse(personaService.modificar(request, tipoDocumento, documento), HttpStatus.OK);
    }

    @Operation(
            summary = "Eliminar persona",
            description = "Elimina una persona de la base de datos según tipoDocumento y documento",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Persona eliminada correctamente", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Persona no encontrada", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @DeleteMapping(value = "/{tipoDocumento}/{documento}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Object> delete(
            @Parameter(description = "Tipo de documento de la persona", required = true) @PathVariable("tipoDocumento") TipoDocumento tipoDocumento,
            @Parameter(description = "Número de documento de la persona", required = true) @PathVariable("documento") String documento
    ) {
        personaService.eliminar(tipoDocumento, documento);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}