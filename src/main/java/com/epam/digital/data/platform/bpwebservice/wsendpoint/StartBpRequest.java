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
import lombok.Data;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(namespace = Constants.NAMESPACE, name = "startBpRequest")
public class StartBpRequest {

  public static final String START_BP_REQUEST_NAME = "startBpRequest";

  @XmlElement(required = true)
  private String businessProcessDefinitionKey;

  @XmlElement
  private Map<String, String> startVariables = new HashMap<>();

  public Map<String, String> getStartVariables() {
    return startVariables == null ? null : Collections.unmodifiableMap(startVariables);
  }

  public void setStartVariables(Map<String, String> startVariables) {
    this.startVariables = startVariables == null ? null : new HashMap<>(startVariables);
  }
}
