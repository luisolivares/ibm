package com.ibm.domain.person.service;

import com.ibm.domain.person.model.entity.Persona;
import com.ibm.domain.person.model.enumerated.TipoDocumento;
import com.ibm.domain.person.model.request.PersonaRequest;

import java.util.List;

public interface PersonService {

    List<Persona> listadoPorPaginacion(Integer pageNo, Integer pageSize);

    Persona crear(PersonaRequest request);

    Persona modificar(PersonaRequest request, TipoDocumento tipoDocumento, String documento);

    Persona buscarPorTipoYNumeroDocumento(TipoDocumento tipoDocumento, String documento);

    void eliminar(TipoDocumento tipoDocumento, String documento);

}
