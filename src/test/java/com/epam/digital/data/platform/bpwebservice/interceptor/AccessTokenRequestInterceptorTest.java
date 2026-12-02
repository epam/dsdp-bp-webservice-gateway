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

package com.epam.digital.data.platform.bpwebservice.interceptor;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.bpwebservice.util.AccessTokenProvider;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class AccessTokenRequestInterceptorTest {

  @Mock
  private AccessTokenProvider accessTokenProvider;

  @InjectMocks
  private AccessTokenRequestInterceptor interceptor;

  @BeforeEach
  void clearContext() {
    SecurityContextHolder.clearContext();
  }

  @AfterEach
  void resetContext() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void apply_withNullAuthentication_usesTokenProvider() {
    when(accessTokenProvider.getToken()).thenReturn("provider-token");
    var template = new RequestTemplate();

    interceptor.apply(template);

    verify(accessTokenProvider).getToken();
    assertHeader(template, "provider-token");
  }

  @Test
  void apply_withAuthentication_usesCredentials() {
    var auth = new UsernamePasswordAuthenticationToken("user", "bearer-token");
    SecurityContextHolder.getContext().setAuthentication(auth);
    var template = new RequestTemplate();

    interceptor.apply(template);

    assertHeader(template, "bearer-token");
  }

  private void assertHeader(RequestTemplate template, String expectedToken) {
    var values = template.headers().get("X-Access-Token");
    org.assertj.core.api.Assertions.assertThat(values).containsExactly(expectedToken);
  }
}
