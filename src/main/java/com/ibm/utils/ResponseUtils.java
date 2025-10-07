package com.ibm.utils;

import com.ibm.domain.person.model.response.ResponseApiDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class ResponseUtils {

    public ResponseEntity formatOKResponse(Object responseObject, HttpStatus httpStatus) {
        return new ResponseEntity(responseApiDTO(responseObject), httpStatus);
    }

    private ResponseApiDTO<Object> responseApiDTO(Object responseObject) {
        return new ResponseApiDTO<>(responseObject, null);
    }

}
