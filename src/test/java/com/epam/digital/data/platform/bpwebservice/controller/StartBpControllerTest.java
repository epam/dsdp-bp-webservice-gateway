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

package com.epam.digital.data.platform.bpwebservice.controller;

import com.epam.digital.data.platform.bpwebservice.dto.BusinessProcessStartDataRequest;
import com.epam.digital.data.platform.bpwebservice.dto.BusinessProcessStartResponse;
import com.epam.digital.data.platform.bpwebservice.dto.BusinessProcessStartVariableRequest;
import com.epam.digital.data.platform.bpwebservice.service.StartBpService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class StartBpControllerTest {

  @Captor
  private ArgumentCaptor<BusinessProcessStartDataRequest> captor;

  @Mock
  private StartBpService startBpService;

  @InjectMocks
  private StartBpController startBpController;

  @Test
  public void shouldSuccessfullyStartBp() {
    var processDefinitionId = "test-bp";
    var startBpDto = BusinessProcessStartDataRequest.builder()
        .businessProcessDefinitionKey(processDefinitionId)
        .build();
    var expectedBpStartResponse = new BusinessProcessStartResponse();

    when(startBpService.startBp(startBpDto)).thenReturn(expectedBpStartResponse);

    var bpStartResponse = startBpController.startBp(startBpDto);

    assertNotNull(bpStartResponse);
    assertEquals(expectedBpStartResponse, bpStartResponse);
  }

  @Test
  public void shouldSuccessfullyStartBpByDefinitionKey() {
    var processDefinitionId = "test-bp";
    var statusKey = "status";
    var statusValue = "Finished";
    var statusVar = new HashMap<String, Object>();
    statusVar.put(statusKey, statusValue);
    var startVariableRequest = new BusinessProcessStartVariableRequest();
    startVariableRequest.setStartVariables(statusVar);
    var expectedBpStartResponse = new BusinessProcessStartResponse();

    when(startBpService.startBp(any(BusinessProcessStartDataRequest.class))).thenReturn(
        expectedBpStartResponse);

    var bpStartResponse = startBpController.startBpByDefinitionKey(processDefinitionId,
        startVariableRequest);

    assertNotNull(bpStartResponse);
    assertEquals(expectedBpStartResponse, bpStartResponse);
    verify(startBpService).startBp(captor.capture());
    var startDataRequest = captor.getValue();
    assertEquals(statusVar, startDataRequest.getStartVariables());
    assertEquals(processDefinitionId, startDataRequest.getBusinessProcessDefinitionKey());
  }
}
