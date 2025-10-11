package com.ibm;

import com.ibm.domain.person.model.enumerated.Sexo;
import com.ibm.domain.person.model.enumerated.TipoDocumento;
import com.ibm.domain.person.model.request.PersonaRequest;
import com.ibm.utils.Utils;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PersonaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Eliminación de un registro de persona.")
    @Order(4)
    void delete() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/personas/{tipoDocumento}/{documento}", TipoDocumento.CEDULA, "20390708" )
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNoContent());


    }

    @DisplayName("Modificación de un registro de persona.")
    @Order(3)
    @Test
    void update() throws Exception {
        String documento = "20390708";

        PersonaRequest request = PersonaRequest.builder()
                .nombres("Luis Oswaldo")
                .apellidos("Olivares Peña")
                .sexo(Sexo.MASCULINO)
                .tipoDocumento(TipoDocumento.CEDULA)
                .documento("18390608")
                .edad(30)
                .build();

        String json = Utils.objectJson(request);

        mockMvc.perform(put("/api/v1/personas/{tipoDocumento}/{documento}", TipoDocumento.CEDULA, documento)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

	@Test
	@DisplayName("Creación de un registro de persona.")
	@Order(1)
	void create() throws Exception {

        PersonaRequest request = PersonaRequest
                .builder()
                .nombres("Luis Oswaldo")
                .apellidos("Olivares Peña")
                .sexo(Sexo.MASCULINO)
                .tipoDocumento(TipoDocumento.CEDULA)
                .documento("20390708")
                .edad(30)
                .build();

        String json = Utils.objectJson(request);

        mockMvc.perform(post("/api/v1/personas/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content( json ))
                .andExpect(status().isCreated());

	}

    @Test
    @DisplayName("Listado de personas con paginación.")
    @Order(2)
    void lisAll() throws Exception {

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("page", "0");
        params.add("size", "10");

        mockMvc.perform(get("/api/v1/personas").queryParams(params))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

    }

}