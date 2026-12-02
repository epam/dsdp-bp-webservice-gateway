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

package com.epam.digital.data.platform.bpwebservice.config.properties;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "inbound")
public class InboundIntegrationsBusinessProcessProperties implements BusinessProcessPropertiesFinder {

  private List<BusinessProcessProperties> processDefinitions;

  private Map<String, BusinessProcessProperties> businessProcessPropertiesMap;

  public void setProcessDefinitions(List<BusinessProcessProperties> processDefinitions) {
    this.processDefinitions = processDefinitions == null ? null : new ArrayList<>(processDefinitions);
  }

  @PostConstruct
  public void setUp() {
    if (Objects.nonNull(processDefinitions)) {
      businessProcessPropertiesMap = processDefinitions.stream().collect(
          Collectors.toMap(BusinessProcessProperties::getProcessDefinitionId, Function.identity()));
    } else {
      businessProcessPropertiesMap = Map.of();
    }
  }

  public BusinessProcessProperties findBusinessProcessProperties(String processDefinitionId) {
    return businessProcessPropertiesMap.get(processDefinitionId);
  }

  @Override
  public String toString() {
    return "InboundIntegrationsBusinessProcessProperties{" +
        "businessProcessPropertiesMap=" + businessProcessPropertiesMap +
        '}';
  }
}
