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

package com.epam.digital.data.platform.bpwebservice.wsendpoint;

import com.epam.digital.data.platform.bpwebservice.dto.BusinessProcessStartDataRequest;
import com.epam.digital.data.platform.bpwebservice.dto.BusinessProcessStartResponse;
import com.epam.digital.data.platform.bpwebservice.service.StartBpService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StartBpEndpointTest {

  @Mock
  private StartBpService startBpService;

  private StartBpEndpoint endpoint;

  @BeforeEach
  void setUp() {
    endpoint = new StartBpEndpoint(new ObjectFactory(), startBpService);
  }

  @Test
  void returnsResultVariablesOnSuccess() {
    var serviceResp = new BusinessProcessStartResponse();
    serviceResp.setResultVariables(Map.of("status", "started", "id", "42"));
    when(startBpService.startBp(org.mockito.ArgumentMatchers.any())).thenReturn(serviceResp);

    var request = new StartBpRequest();
    request.setBusinessProcessDefinitionKey("my-process");
    request.setStartVariables(Map.of("applicantId", "123"));

    var result = endpoint.startBp(request);

    assertThat(result.getValue().getResultVariables())
        .containsEntry("status", "started")
        .containsEntry("id", "42");
  }

  @Test
  void forwardsDefinitionKeyToService() {
    var serviceResp = new BusinessProcessStartResponse();
    serviceResp.setResultVariables(Map.of());
    when(startBpService.startBp(org.mockito.ArgumentMatchers.any())).thenReturn(serviceResp);

    var request = new StartBpRequest();
    request.setBusinessProcessDefinitionKey("loan-application");

    endpoint.startBp(request);

    var captor = ArgumentCaptor.forClass(BusinessProcessStartDataRequest.class);
    verify(startBpService).startBp(captor.capture());
    assertThat(captor.getValue().getBusinessProcessDefinitionKey()).isEqualTo("loan-application");
  }

  @Test
  void forwardsStartVariablesToService() {
    var serviceResp = new BusinessProcessStartResponse();
    serviceResp.setResultVariables(Map.of());
    when(startBpService.startBp(org.mockito.ArgumentMatchers.any())).thenReturn(serviceResp);

    var request = new StartBpRequest();
    request.setBusinessProcessDefinitionKey("any-bp");
    request.setStartVariables(Map.of("key1", "val1", "key2", "val2"));

    endpoint.startBp(request);

    var captor = ArgumentCaptor.forClass(BusinessProcessStartDataRequest.class);
    verify(startBpService).startBp(captor.capture());
    assertThat(captor.getValue().getStartVariables())
        .containsEntry("key1", "val1")
        .containsEntry("key2", "val2");
  }

  @Test
  void handlesEmptyStartVariables() {
    var serviceResp = new BusinessProcessStartResponse();
    serviceResp.setResultVariables(Map.of());
    when(startBpService.startBp(org.mockito.ArgumentMatchers.any())).thenReturn(serviceResp);

    var request = new StartBpRequest();
    request.setBusinessProcessDefinitionKey("simple-bp");

    var result = endpoint.startBp(request);

    assertThat(result.getValue().getResultVariables()).isEmpty();
  }

  @Test
  void returnsJaxbElementWithCorrectLocalName() {
    var serviceResp = new BusinessProcessStartResponse();
    serviceResp.setResultVariables(Map.of());
    when(startBpService.startBp(org.mockito.ArgumentMatchers.any())).thenReturn(serviceResp);

    var request = new StartBpRequest();
    request.setBusinessProcessDefinitionKey("any-bp");

    var result = endpoint.startBp(request);

    assertThat(result.getName().getLocalPart()).isEqualTo(StartBpResponse.START_BP_RESPONSE_NAME);
  }

  @Test
  void objectFactoryCreatesStartBpRequestElement() {
    var factory = new ObjectFactory();
    var req = new StartBpRequest();
    req.setBusinessProcessDefinitionKey("my-bp");

    var element = factory.createStartBpRequest(req);

    assertThat(element.getName().getLocalPart()).isEqualTo(StartBpRequest.START_BP_REQUEST_NAME);
    assertThat(element.getValue()).isSameAs(req);
  }
}
