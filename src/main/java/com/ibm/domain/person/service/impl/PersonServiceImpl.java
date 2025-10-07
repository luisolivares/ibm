package com.ibm.domain.person.service.impl;

import com.ibm.domain.person.model.entity.Persona;
import com.ibm.domain.person.model.enumerated.TipoDocumento;
import com.ibm.domain.person.model.request.PersonaRequest;
import com.ibm.domain.person.model.response.ResponseApiDTO;
import com.ibm.domain.person.repository.PersonRepository;
import com.ibm.domain.person.service.PersonService;
import com.ibm.utils.ObjectMapperUtils;
import com.ibm.utils.ResponseUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Log4j2
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Service("personServiceImpl")
public class PersonServiceImpl implements PersonService {

    @Qualifier("personRepository")
    private final PersonRepository personRepository;

    private final RedisTemplate<String, String> redisTemplate;

    private String buildCacheKey(TipoDocumento tipoDocumento, String documento) {
        return tipoDocumento + "_" + documento;
    }

    @Cacheable(value = "persona", key = "#tipoDocumento + '_' + #documento")
    @Transactional(readOnly = true)
    public Persona getPersona(TipoDocumento tipoDocumento, String documento) {
        return personRepository.findByDocumento(tipoDocumento, documento)
                .orElse(null);
    }

    /**
     * Lista cacheada para evitar repetir consultas pesadas.
     */
    @Cacheable(value = "personasList", key = "#pageNo + '_' + #pageSize")
    @Transactional(readOnly = true)
    @Override
    public List<Persona> listadoPorPaginacion(Integer pageNo, Integer pageSize) {
        log.info("Listando personas desde BD...");
        Pageable paging = PageRequest.of(pageNo, pageSize, Sort.by("documento"));
        Page<Persona> page = personRepository.findAll(paging);
        return page.getContent();
        //return new ResponseApiDTO<>(page.getContent(), null);
    }

    @Transactional
    @Override
    public Persona crear(PersonaRequest request) {

        String key = buildCacheKey(request.getTipoDocumento(), request.getDocumento());

        // Evitamos duplicados concurrentes con Redis
        Boolean success = redisTemplate.opsForValue().setIfAbsent(key, "LOCK", Duration.ofSeconds(30));
        if (Boolean.FALSE.equals(success)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    String.format("Ya existe una persona con documento %s %s",
                            request.getTipoDocumento(), request.getDocumento()));
        }

        try {
            if (personRepository.findByDocumento(request.getTipoDocumento(), request.getDocumento()).isPresent()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        String.format("Ya existe una persona con documento %s %s",
                                request.getTipoDocumento(), request.getDocumento()));
            }

            Persona persona = ObjectMapperUtils.map(request, Persona.class);
            Persona saved = personRepository.save(persona);

            // Actualizamos la cache individual y limpia lista
            redisTemplate.opsForValue().set(key, "EXISTS", Duration.ofHours(1));
            redisTemplate.delete("personasList");

            //return new ResponseApiDTO<>(saved, null);
            return saved;
        } finally {
            // 🔓 Liberar lock temporal
            redisTemplate.delete(key);
        }


    }

    /**
     *  Actualiza el caché cuando se modifica una persona existente.
     */
    @CachePut(value = "persona", key = "#tipoDocumento + '_' + #documento")
    @Transactional
    @Override
    public Persona modificar(PersonaRequest request, TipoDocumento tipoDocumento, String documento) {

        Persona persona = personRepository.findByDocumento(tipoDocumento, documento)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Persona no encontrada para modificar"));

        persona = ObjectMapperUtils.map(request, Persona.class);

        Persona updated = personRepository.saveAndFlush(persona);

        // Limpia lista cacheada porque cambió una persona
        redisTemplate.delete("personasList");

        return updated;
        //return new ResponseApiDTO<>(updated, null);

    }

    /**
     * Usa cache dedicado si aplica.
     */
    @Cacheable(value = "findByDocumento", key = "#tipoDocumento + '_' + #documento")
    @Transactional(readOnly = true)
    @Override
    public Persona buscarPorTipoYNumeroDocumento(TipoDocumento tipoDocumento, String documento) {
        Persona persona = personRepository.findByDocumento(tipoDocumento, documento)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Persona no encontrada"));
        //return new ResponseApiDTO<>(persona, null);
        return persona;
    }

    /**
     * Elimina la persona del caché al borrar el registro.
     * También limpia el listado para evitar datos inconsistentes.
     */
    @Caching(evict = {
            @CacheEvict(value = "persona", key = "#tipoDocumento + '_' + #documento"),  // ✅ especifica el cache
            @CacheEvict(value = "personasList", allEntries = true)                      // ✅ limpia la lista cacheada
    })
    @Transactional
    @Override
    public void eliminar(TipoDocumento tipoDocumento, String documento) {
        Optional<Persona> persona = personRepository.findByDocumento(tipoDocumento, documento);
        if (persona.isPresent()) {
            personRepository.deleteByDocumento(tipoDocumento, documento);
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Error al modificar la persona cuyo documento es " + documento);
        }
    }

}