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

import com.epam.digital.data.platform.bpwebservice.exception.DsoSignatureException;
import com.epam.digital.data.platform.dso.api.dto.SignRequestDto;
import com.epam.digital.data.platform.dso.client.DigitalSealClient;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class DsoDigitalSignatureService implements DigitalSignatureService {

  private final DigitalSealClient digitalSealClient;
  private final JsonMapper objectMapper;

  public DsoDigitalSignatureService(DigitalSealClient digitalSealClient, JsonMapper objectMapper) {
    this.digitalSealClient = digitalSealClient;
    this.objectMapper = objectMapper.rebuild().build();
  }

  @Override
  public String sign(Map<String, Object> bpInputParameters) {
    log.debug("Signing input params via digital-signature-service - {}", bpInputParameters);
    try {
      var data = objectMapper.writeValueAsString(bpInputParameters);
      var signRequestDto = SignRequestDto.builder().data(data).build();
      var signResponse = digitalSealClient.sign(null, signRequestDto);
      log.debug("Input params signed. Signature - {}", signResponse.getSignature());
      return signResponse.getSignature();
    } catch (JacksonException e) {
      log.error("JSON serialization error during signing", e);
      throw new DsoSignatureException(e);
    } catch (RuntimeException e) {
      log.error("Error calling digital-signature-service", e);
      throw new DsoSignatureException(e);
    }
  }
}
