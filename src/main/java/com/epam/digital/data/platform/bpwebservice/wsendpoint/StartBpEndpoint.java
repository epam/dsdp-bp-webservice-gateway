/*
 * Copyright 2024 EPAM Systems.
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

import com.epam.digital.data.platform.bpwebservice.constant.Constants;
import com.epam.digital.data.platform.bpwebservice.dto.BusinessProcessStartDataRequest;
import com.epam.digital.data.platform.bpwebservice.service.StartBpPort;
import jakarta.xml.bind.JAXBElement;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
@RequiredArgsConstructor
public class StartBpEndpoint {

  private final ObjectFactory objectFactory;
  private final StartBpPort startBpService;

  @PayloadRoot(namespace = Constants.NAMESPACE, localPart = StartBpRequest.START_BP_REQUEST_NAME)
  @ResponsePayload
  public JAXBElement<StartBpResponse> startBp(@RequestPayload StartBpRequest request) {
    var dto = BusinessProcessStartDataRequest.builder()
        .businessProcessDefinitionKey(request.getBusinessProcessDefinitionKey())
        .startVariables(Collections.unmodifiableMap(request.getStartVariables()))
        .build();
    var result = startBpService.startBp(dto);
    var response = new StartBpResponse();
    response.setResultVariables(result.getResultVariables());
    return objectFactory.createStartBpResponse(response);
  }
}
