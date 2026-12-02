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

package com.epam.digital.data.platform.bpwebservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.bpwebservice.exception.DsoSignatureException;
import com.epam.digital.data.platform.dso.api.dto.SignRequestDto;
import com.epam.digital.data.platform.dso.api.dto.SignResponseDto;
import com.epam.digital.data.platform.dso.client.DigitalSealClient;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DsoDigitalSignatureServiceTest {

  @Mock
  private DigitalSealClient digitalSealClient;
  @Mock
  private JsonMapper objectMapper;
  @Mock
  private JsonMapper.Builder mapperBuilder;

  private DsoDigitalSignatureService dsoDigitalSignatureService;

  @BeforeEach
  void setUp() {
    doReturn(mapperBuilder).when(objectMapper).rebuild();
    doReturn(objectMapper).when(mapperBuilder).build();
    dsoDigitalSignatureService = new DsoDigitalSignatureService(digitalSealClient, objectMapper);
  }

  @Test
  void shouldReturnSignatureOnSuccess() {
    var inputParams = Map.of("key", (Object) "value");
    var expectedSignature = "test-signature";
    var signResponse = SignResponseDto.builder().signature(expectedSignature).build();

    when(objectMapper.writeValueAsString(any())).thenReturn("{\"key\":\"value\"}");
    when(digitalSealClient.sign(any(), any(SignRequestDto.class))).thenReturn(signResponse);

    var result = dsoDigitalSignatureService.sign(inputParams);

    assertEquals(expectedSignature, result);
  }

  @Test
  void shouldThrowDsoSignatureExceptionWhenClientThrows() {
    var inputParams = Map.of("key", (Object) "value");

    when(objectMapper.writeValueAsString(any())).thenReturn("{}");
    when(digitalSealClient.sign(any(), any(SignRequestDto.class))).thenThrow(new RuntimeException("service error"));

    assertThrows(DsoSignatureException.class,
        () -> dsoDigitalSignatureService.sign(inputParams));
  }

  @Test
  void shouldThrowDsoSignatureExceptionWhenJsonProcessingFails() {
    var inputParams = Map.of("key", (Object) "value");

    when(objectMapper.writeValueAsString(any()))
        .thenThrow(new JacksonException("JSON error") {});

    assertThrows(DsoSignatureException.class,
        () -> dsoDigitalSignatureService.sign(inputParams));
  }
}
