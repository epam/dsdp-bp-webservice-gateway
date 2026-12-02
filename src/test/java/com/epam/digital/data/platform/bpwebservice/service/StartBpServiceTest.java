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

package com.epam.digital.data.platform.bpwebservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import com.epam.digital.data.platform.bpms.api.dto.ProcessInstanceWithVariablesDto;
import com.epam.digital.data.platform.bpms.api.dto.VariableValueDto;
import com.epam.digital.data.platform.bpms.client.ProcessDefinitionRestClient;
import com.epam.digital.data.platform.bpwebservice.config.properties.BusinessProcessProperties;
import com.epam.digital.data.platform.bpwebservice.config.properties.InboundIntegrationsBusinessProcessProperties;
import com.epam.digital.data.platform.bpwebservice.dto.BusinessProcessStartDataRequest;
import com.epam.digital.data.platform.bpwebservice.exception.BpmsConnectionException;
import com.epam.digital.data.platform.bpwebservice.exception.DsoSignatureException;
import com.epam.digital.data.platform.bpwebservice.exception.MissedRequiredBusinessProcessInputParameterException;
import com.epam.digital.data.platform.bpwebservice.exception.NoSuchBusinessProcessDefinedException;
import com.epam.digital.data.platform.bpwebservice.exception.StorageConnectionException;
import com.epam.digital.data.platform.bpwebservice.util.AccessTokenProvider;
import com.epam.digital.data.platform.starter.errorhandling.dto.SystemErrorDto;
import com.epam.digital.data.platform.starter.errorhandling.exception.SystemException;

import com.epam.digital.data.platform.storage.context.service.ApplicationContextService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class StartBpServiceTest {

  @Mock
  private InboundIntegrationsBusinessProcessProperties businessProcessProperties;
  @Mock
  private DigitalSignatureService digitalSignatureService;
  @Mock
  private ApplicationContextService applicationContextService;
  @Mock
  private ApplicationContextService.Service stepsService;
  @Mock
  private AccessTokenProvider accessTokenProvider;
  @Mock
  private ProcessDefinitionRestClient processDefinitionRestClient;

  @InjectMocks
  private StartBpService startBpService;

  @Test
  public void shouldSuccessfullyStartBp() {
    var processDefinitionId = "test-bp";
    var statusKey = "status";
    var statusValue = "Finished";
    var signature = "signature";
    var token = "token";
    var startBpDto = BusinessProcessStartDataRequest.builder()
        .businessProcessDefinitionKey(processDefinitionId)
        .build();
    var bpProperties = new BusinessProcessProperties();
    bpProperties.setReturnVars(List.of(statusKey));
    bpProperties.setProcessDefinitionId(processDefinitionId);
    bpProperties.setRequiresSignature(true);
    var variableValue = new VariableValueDto();
    variableValue.setValue(statusValue);
    var statusVar = Map.of(statusKey, variableValue);
    var startProcessInstance = new ProcessInstanceWithVariablesDto();
    startProcessInstance.setVariables(statusVar);

    when(businessProcessProperties.findBusinessProcessProperties(processDefinitionId))
        .thenReturn(bpProperties);
    when(accessTokenProvider.getToken()).thenReturn(token);
    when(digitalSignatureService.sign(any())).thenReturn(signature);
    when(applicationContextService.steps()).thenReturn(stepsService);
    when(processDefinitionRestClient.startProcessInstanceByKey(eq(processDefinitionId), any()))
        .thenReturn(startProcessInstance);

    var startBpResponse = startBpService.startBp(startBpDto);

    assertNotNull(startBpResponse);
    assertEquals(statusValue, startBpResponse.getResultVariables().get(statusKey));
  }

  @Test
  public void shouldThrowNoSuchBusinessProcessDefinedException() {
    var processDefinitionId = "test-bp";
    var startBpDto = BusinessProcessStartDataRequest.builder()
        .businessProcessDefinitionKey(processDefinitionId)
        .build();
    when(businessProcessProperties.findBusinessProcessProperties(processDefinitionId))
        .thenReturn(null);

    var error = assertThrows(NoSuchBusinessProcessDefinedException.class,
        () -> startBpService.startBp(startBpDto));

    assertEquals(
        String.format("No such business process %s is defined in allowed inbound process definitions",
            processDefinitionId), error.getMessage());
  }

  @Test
  public void shouldThrowMissedRequiredBusinessProcessInputParameterException() {
    var processDefinitionId = "test-bp";
    var startVarKey = "start-key";
    var statusKey = "status";
    var startVariables = Map.of(startVarKey, new Object());
    var startBpDto = BusinessProcessStartDataRequest.builder()
        .businessProcessDefinitionKey(processDefinitionId)
        .startVariables(startVariables)
        .build();
    var bpProperties = new BusinessProcessProperties();
    bpProperties.setStartVars(List.of(statusKey));
    bpProperties.setProcessDefinitionId(processDefinitionId);

    when(businessProcessProperties.findBusinessProcessProperties(processDefinitionId))
        .thenReturn(bpProperties);

    var error = assertThrows(MissedRequiredBusinessProcessInputParameterException.class,
        () -> startBpService.startBp(startBpDto));

    assertEquals(
        String.format("No such input param %s is defined in request for %s", statusKey,
            processDefinitionId), error.getMessage());
  }

  @Test
  public void shouldThrowDsoSignatureException() {
    var processDefinitionId = "test-bp";
    var startVarKey = "start-key";
    var startVariables = Map.of(startVarKey, new Object());
    var startBpDto = BusinessProcessStartDataRequest.builder()
        .businessProcessDefinitionKey(processDefinitionId)
        .startVariables(startVariables)
        .build();
    var bpProperties = new BusinessProcessProperties();
    bpProperties.setStartVars(List.of(startVarKey));
    bpProperties.setProcessDefinitionId(processDefinitionId);
    bpProperties.setRequiresSignature(true);

    when(businessProcessProperties.findBusinessProcessProperties(processDefinitionId))
        .thenReturn(bpProperties);
    when(digitalSignatureService.sign(any()))
        .thenThrow(new DsoSignatureException(new RuntimeException("DSO error")));

    assertThrows(DsoSignatureException.class, () -> startBpService.startBp(startBpDto));
  }

  @Test
  public void shouldThrowStorageConnectionException() {
    var processDefinitionId = "test-bp";
    var statusKey = "status";
    var signature = "signature";
    var token = "token";
    var startBpDto = BusinessProcessStartDataRequest.builder()
        .businessProcessDefinitionKey(processDefinitionId)
        .build();
    var bpProperties = new BusinessProcessProperties();
    bpProperties.setReturnVars(List.of(statusKey));
    bpProperties.setProcessDefinitionId(processDefinitionId);
    bpProperties.setRequiresSignature(true);

    when(businessProcessProperties.findBusinessProcessProperties(processDefinitionId))
        .thenReturn(bpProperties);
    when(accessTokenProvider.getToken()).thenReturn(token);
    when(digitalSignatureService.sign(any())).thenReturn(signature);
    when(applicationContextService.steps()).thenReturn(stepsService);
    doThrow(new RuntimeException("Storage connection error")).when(stepsService).put(any(), any(), any());

    assertThrows(StorageConnectionException.class, () -> startBpService.startBp(startBpDto));
  }

  @Test
  public void shouldThrowBpmsConnectionException() {
    var processDefinitionId = "test-bp";
    var statusKey = "status";
    var signature = "signature";
    var startBpDto = BusinessProcessStartDataRequest.builder()
        .businessProcessDefinitionKey(processDefinitionId)
        .build();
    var bpProperties = new BusinessProcessProperties();
    bpProperties.setReturnVars(List.of(statusKey));
    bpProperties.setProcessDefinitionId(processDefinitionId);
    bpProperties.setRequiresSignature(true);
    var errorDto = SystemErrorDto.builder()
        .message("Internal error")
        .build();

    when(businessProcessProperties.findBusinessProcessProperties(processDefinitionId))
        .thenReturn(bpProperties);
    when(digitalSignatureService.sign(any())).thenReturn(signature);
    when(applicationContextService.steps()).thenReturn(stepsService);
    when(processDefinitionRestClient.startProcessInstanceByKey(eq(processDefinitionId), any()))
        .thenThrow(new SystemException(errorDto));

    assertThrows(BpmsConnectionException.class, () -> startBpService.startBp(startBpDto));
  }
}
