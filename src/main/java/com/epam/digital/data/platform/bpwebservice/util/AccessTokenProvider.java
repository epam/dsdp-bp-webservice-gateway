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

package com.epam.digital.data.platform.bpwebservice.util;

import com.epam.digital.data.platform.bpwebservice.exception.KeycloakAuthException;
import com.epam.digital.data.platform.integration.idm.service.IdmService;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AccessTokenProvider implements TokenProvider {

  private final Supplier<String> clientAccessTokenSupplier;

  public AccessTokenProvider(IdmService idmService) {
    this.clientAccessTokenSupplier = idmService::getClientAccessToken;
  }

  @Override
  public String getToken() {
    try {
      return clientAccessTokenSupplier.get();
    } catch (RuntimeException e) {
      log.error("Faced keycloak error", e);
      throw new KeycloakAuthException(e);
    }
  }
}
