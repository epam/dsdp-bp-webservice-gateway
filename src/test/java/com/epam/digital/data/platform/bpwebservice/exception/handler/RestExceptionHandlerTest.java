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

package com.epam.digital.data.platform.bpwebservice.exception.handler;

import static org.assertj.core.api.Assertions.assertThat;

import com.epam.digital.data.platform.bpwebservice.exception.BpmsConnectionException;
import com.epam.digital.data.platform.bpwebservice.exception.DsoSignatureException;
import com.epam.digital.data.platform.bpwebservice.exception.KeycloakAuthException;
import com.epam.digital.data.platform.bpwebservice.exception.MissedRequiredBusinessProcessInputParameterException;
import com.epam.digital.data.platform.bpwebservice.exception.NoSuchBusinessProcessDefinedException;
import com.epam.digital.data.platform.bpwebservice.exception.StorageConnectionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class RestExceptionHandlerTest {

  private RestExceptionHandler handler;

  @BeforeEach
  void setUp() {
    handler = new RestExceptionHandler();
  }

  @Test
  void handleNoSuchBusinessProcess_returns404() {
    var ex = new NoSuchBusinessProcessDefinedException("no such bp");
    var response = handler.handleException(ex);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().getMessage()).isEqualTo("no such bp");
  }

  @Test
  void handleMissedRequiredParam_returns422() {
    var ex = new MissedRequiredBusinessProcessInputParameterException("missing param");
    var response = handler.handleException(ex);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
    assertThat(response.getBody().getMessage()).isEqualTo("missing param");
  }

  @Test
  void handleDsoSignature_returns500() {
    var cause = new RuntimeException("dso error");
    var ex = new DsoSignatureException(cause);
    var response = handler.handleException(ex);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody().getMessage()).isEqualTo("dso error");
  }

  @Test
  void handleKeycloakAuth_returns500() {
    var cause = new RuntimeException("keycloak error");
    var ex = new KeycloakAuthException(cause);
    var response = handler.handleException(ex);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody().getMessage()).isEqualTo("keycloak error");
  }

  @Test
  void handleStorageConnection_returns500() {
    var cause = new RuntimeException("storage error");
    var ex = new StorageConnectionException(cause);
    var response = handler.handleException(ex);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody().getMessage()).isEqualTo("storage error");
  }

  @Test
  void handleBpmsConnection_returns500() {
    var cause = new RuntimeException("bpms error");
    var ex = new BpmsConnectionException(cause);
    var response = handler.handleException(ex);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody().getMessage()).isEqualTo("bpms error");
  }
}
