/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.digital.data.platform.dso.exception;

import com.epam.digital.data.platform.dso.api.dto.ErrorDto;
import com.epam.digital.data.platform.dso.spi.api.exception.SignatureOwnerException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorDto> constraintViolationException(ConstraintViolationException ex) {
    ErrorDto error = ErrorDto.builder()
        .code(String.valueOf(HttpStatus.BAD_REQUEST.value()))
        .message(ex.getMessage())
        .build();
    log.warn("Constraint violation", ex);
    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorDto> requestValidationException(IllegalArgumentException ex) {
    ErrorDto error = ErrorDto.builder().message(ex.getMessage()).build();
    log.error("Illegal arguments", ex);
    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(SignatureOwnerException.class)
  public ResponseEntity<ErrorDto> signatureOwnerException(SignatureOwnerException ex) {
    ErrorDto errorDto = ErrorDto.builder()
        .code(ex.getSignatureException().getErrorCode().getName())
        .message(ex.getMessage())
        .messageKey(ex.getSignatureException().getErrorCode().getName())
        .build();
    log.warn("Signature owner is not valid", ex);
    return new ResponseEntity<>(errorDto, HttpStatus.UNPROCESSABLE_CONTENT);
  }
}
