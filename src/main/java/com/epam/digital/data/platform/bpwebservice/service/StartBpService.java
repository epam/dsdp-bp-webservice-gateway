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

import com.epam.digital.data.platform.bpms.api.dto.ProcessInstanceWithVariablesDto;
import com.epam.digital.data.platform.bpms.api.dto.StartProcessInstanceDto;
import com.epam.digital.data.platform.bpms.api.dto.VariableValueDto;
import com.epam.digital.data.platform.bpms.client.ProcessDefinitionRestClient;
import com.epam.digital.data.platform.bpwebservice.config.properties.BusinessProcessProperties;
import com.epam.digital.data.platform.bpwebservice.config.properties.BusinessProcessPropertiesFinder;
import com.epam.digital.data.platform.bpwebservice.dto.BusinessProcessStartDataRequest;
import com.epam.digital.data.platform.bpwebservice.dto.BusinessProcessStartResponse;
import com.epam.digital.data.platform.bpwebservice.exception.BpmsConnectionException;
import com.epam.digital.data.platform.bpwebservice.exception.MissedRequiredBusinessProcessInputParameterException;
import com.epam.digital.data.platform.bpwebservice.exception.NoSuchBusinessProcessDefinedException;
import com.epam.digital.data.platform.bpwebservice.exception.StorageConnectionException;
import com.epam.digital.data.platform.bpwebservice.util.TokenProvider;
import com.epam.digital.data.platform.dataaccessor.sysvar.StartFormCephKeyVariable;
import com.epam.digital.data.platform.model.ApplicationStepInfo.Form;
import com.epam.digital.data.platform.model.ApplicationStepInfo.Status;
import com.epam.digital.data.platform.model.ApplicationStepInfo.StepType;
import com.epam.digital.data.platform.model.ApplicationStepInfo;
import com.epam.digital.data.platform.starter.errorhandling.exception.SystemException;
import com.epam.digital.data.platform.starter.errorhandling.exception.ValidationException;
import com.epam.digital.data.platform.storage.context.service.ApplicationContextService;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class StartBpService implements StartBpPort {

  private final BusinessProcessPropertiesFinder businessProcessProperties;
  private final DigitalSignatureService digitalSignatureService;
  private final ApplicationContextService applicationContextService;
  private final TokenProvider accessTokenProvider;
  private final ProcessDefinitionRestClient processDefinitionRestClient;

  @Override
  public BusinessProcessStartResponse startBp(BusinessProcessStartDataRequest startBpDto) {
    var bpDefinitionKey = startBpDto.getBusinessProcessDefinitionKey();
    log.info("Executing process {}", bpDefinitionKey);

    var bpProperties = getBusinessProcessProperties(bpDefinitionKey);
    var bpInputParameters = getBusinessProcessInputParameters(startBpDto, bpProperties);
    var signature = bpProperties.isRequiresSignature() ?
        getInputParamsDigitalSignature(bpInputParameters) : null;
    var storageKey = putInputParamsToStorage(bpDefinitionKey, bpInputParameters, signature);
    var processInstance = startProcessInstance(bpDefinitionKey, storageKey);
    var bpOutputParameters = getBusinessProcessOutputParameters(bpProperties, processInstance);

    var startBpResponse = new BusinessProcessStartResponse();
    startBpResponse.setResultVariables(bpOutputParameters);
    log.info("Process {} finished", bpDefinitionKey);
    return startBpResponse;
  }

  private BusinessProcessProperties getBusinessProcessProperties(String bpDefinitionKey) {
    log.debug("Trying to find business process {} in allowed inbound process_definitions - {}",
        bpDefinitionKey, businessProcessProperties);
    var bpProperties = businessProcessProperties.findBusinessProcessProperties(bpDefinitionKey);

    if (Objects.isNull(bpProperties)) {
      var message = String.format(
          "No such business process %s is defined in allowed inbound process definitions",
          bpDefinitionKey);
      log.info(message);
      throw new NoSuchBusinessProcessDefinedException(message);
    }
    return bpProperties;
  }

  private Map<String, Object> getBusinessProcessInputParameters(
      BusinessProcessStartDataRequest startBpDto, BusinessProcessProperties bpProperties) {
    var bpDefinitionKey = startBpDto.getBusinessProcessDefinitionKey();
    log.debug("Getting business process {} input parameters", bpDefinitionKey);
    if (Objects.isNull(bpProperties.getStartVars())) {
      return Collections.emptyMap();
    }

    var bpInputParameters = new HashMap<String, Object>();
    var requestStartVars = startBpDto.getStartVariables();

    bpProperties.getStartVars().forEach(startVar -> {
      if (Objects.isNull(requestStartVars) || !requestStartVars.containsKey(startVar)) {
        var message = String.format("No such input param %s is defined in request for %s", startVar,
            bpDefinitionKey);
        log.info(message);
        throw new MissedRequiredBusinessProcessInputParameterException(message);
      }
      bpInputParameters.put(startVar, startBpDto.getStartVariables().get(startVar));
    });
    log.debug("Founded params for {} - {}", bpDefinitionKey, bpInputParameters);
    return Collections.unmodifiableMap(bpInputParameters);
  }

  private String getInputParamsDigitalSignature(Map<String, Object> bpInputParameters) {
    log.debug("Signing input params with system signature - {}", bpInputParameters);
    return digitalSignatureService.sign(bpInputParameters);
  }

  private String putInputParamsToStorage(String bpDefinitionKey,
      Map<String, Object> bpInputParameters, String signature) {
    log.debug("Saving input parameters for {} to Storage - {}", bpDefinitionKey, bpInputParameters);
    var uuid = UUID.randomUUID().toString();

    var form = Form.builder()
        .key(bpDefinitionKey)
        .token(accessTokenProvider.getToken())
        .data(new LinkedHashMap<>(bpInputParameters))
        .build();
    var details = signature != null ? Map.<String, Object>of("signature", signature) : null;
    var stepInfo = new ApplicationStepInfo(uuid, StepType.FORM_SUBMISSION, Status.PENDING, form, details);
    try {
      applicationContextService.steps().put(uuid, bpDefinitionKey, stepInfo);
      log.debug("Input parameters for {} saved in Storage", bpDefinitionKey);
      return uuid;
    } catch (Exception e) {
      log.error("Faced storage error", e);
      throw new StorageConnectionException(e);
    }
  }

  private ProcessInstanceWithVariablesDto startProcessInstance(String bpDefinitionKey,
      String startFormKey) {
    log.debug("Starting {} process instance", bpDefinitionKey);
    var startProcessInstanceDto = new StartProcessInstanceDto();
    var variableValueDto = new VariableValueDto();
    variableValueDto.setValue(startFormKey);
    startProcessInstanceDto.setVariables(
        Map.of(StartFormCephKeyVariable.START_FORM_CEPH_KEY_VARIABLE_NAME, variableValueDto));
    startProcessInstanceDto.setWithVariablesInReturn(true);
    try {
      return processDefinitionRestClient
          .startProcessInstanceByKey(bpDefinitionKey, startProcessInstanceDto);
    } catch (ValidationException | SystemException e) {
      log.error("Faced bpms error", e);
      throw new BpmsConnectionException(e);
    }
  }

  private Map<String, Object> getBusinessProcessOutputParameters(
      BusinessProcessProperties bpProperties, ProcessInstanceWithVariablesDto processInstance) {
    var processInstanceVars = processInstance.getVariables();
    if (Objects.isNull(bpProperties.getReturnVars()) || Objects.isNull(processInstanceVars)) {
      return Collections.emptyMap();
    }

    var bpOutputParameters = new HashMap<String, Object>();
    bpProperties.getReturnVars().forEach(returnVar -> {
      var value = processInstanceVars.get(returnVar);
      bpOutputParameters.put(returnVar, Objects.isNull(value) || Objects.isNull(value.getValue())
          ? null : value.getValue().toString());
    });
    return Collections.unmodifiableMap(bpOutputParameters);
  }
}
