/*
 * Copyright 2023 EPAM Systems.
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.bpwebservice.exception.KeycloakAuthException;
import com.epam.digital.data.platform.integration.idm.exception.KeycloakException;
import com.epam.digital.data.platform.integration.idm.service.IdmService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class AccessTokenProviderTest {

  @Mock
  private IdmService idmService;

  @InjectMocks
  private AccessTokenProvider accessTokenProvider;

  @Test
  public void shouldGetTokenSuccess() {
    var expectedAccessToken = "test_access_token";
    when(idmService.getClientAccessToken()).thenReturn(expectedAccessToken);

    var actualAccessToken = accessTokenProvider.getToken();

    assertEquals(expectedAccessToken, actualAccessToken);
  }

  @Test
  public void shouldGetKeycloakAuthException() {
    var errorMsg = "Couldn't find user";
    when(idmService.getClientAccessToken()).thenThrow(new KeycloakException(errorMsg));

    var exception = assertThrows(KeycloakAuthException.class, () -> accessTokenProvider.getToken());

    assertEquals(errorMsg, exception.getCause().getMessage());
  }
}
