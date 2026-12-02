/*
 * Copyright 2021 EPAM Systems.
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

package com.epam.digital.data.platform.bpwebservice.exception.handler;

import com.epam.digital.data.platform.bpwebservice.exception.BpmsConnectionException;
import com.epam.digital.data.platform.bpwebservice.exception.DsoSignatureException;
import com.epam.digital.data.platform.bpwebservice.exception.KeycloakAuthException;
import com.epam.digital.data.platform.bpwebservice.exception.MissedRequiredBusinessProcessInputParameterException;
import com.epam.digital.data.platform.bpwebservice.exception.NoSuchBusinessProcessDefinedException;
import com.epam.digital.data.platform.bpwebservice.exception.StorageConnectionException;
import com.epam.digital.data.platform.starter.errorhandling.BaseRestExceptionHandler;
import com.epam.digital.data.platform.starter.errorhandling.dto.SystemErrorDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@RequiredArgsConstructor
@ControllerAdvice
public class RestExceptionHandler {

  @ExceptionHandler(NoSuchBusinessProcessDefinedException.class)
  public ResponseEntity<SystemErrorDto> handleException(NoSuchBusinessProcessDefinedException ex) {
    return mapToResponseEntity(ex.getMessage(), ex.getMessage(), HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(MissedRequiredBusinessProcessInputParameterException.class)
  public ResponseEntity<SystemErrorDto> handleException(
      MissedRequiredBusinessProcessInputParameterException ex) {
    return mapToResponseEntity(ex.getMessage(), ex.getMessage(), HttpStatus.UNPROCESSABLE_CONTENT);
  }

  @ExceptionHandler(DsoSignatureException.class)
  public ResponseEntity<SystemErrorDto> handleException(DsoSignatureException ex) {
    var cause = ex.getCause();
    return mapToResponseEntity(cause.getMessage(), cause.getMessage(),
        HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @ExceptionHandler(KeycloakAuthException.class)
  public ResponseEntity<SystemErrorDto> handleException(KeycloakAuthException ex) {
    return mapToResponseEntity(ex.getCause().getMessage(), ex.getCause().getMessage(),
        HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @ExceptionHandler(StorageConnectionException.class)
  public ResponseEntity<SystemErrorDto> handleException(StorageConnectionException ex) {
    return mapToResponseEntity(ex.getCause().getMessage(), ex.getCause().getMessage(),
        HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @ExceptionHandler(BpmsConnectionException.class)
  public ResponseEntity<SystemErrorDto> handleException(BpmsConnectionException ex) {
    return mapToResponseEntity(ex.getCause().getMessage(), ex.getCause().getMessage(),
        HttpStatus.INTERNAL_SERVER_ERROR);
  }

  private ResponseEntity<SystemErrorDto> mapToResponseEntity(String message,
      String messageKey, HttpStatus status) {
    var systemErrorDto = SystemErrorDto.builder()
        .traceId(MDC.get(BaseRestExceptionHandler.TRACE_ID_KEY))
        .message(message)
        .code(String.valueOf(status.value()))
        .messageKey(messageKey)
        .build();
    return new ResponseEntity<>(systemErrorDto, status);
  }
}
