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
@XmlType(namespace = Constants.NAMESPACE, name = "startBpResponse")
public class StartBpResponse {

  public static final String START_BP_RESPONSE_NAME = "startBpResponse";

  @XmlElement(required = true)
  private Map<String, Object> resultVariables;

  public Map<String, Object> getResultVariables() {
    return resultVariables == null ? null : Collections.unmodifiableMap(resultVariables);
  }

  public void setResultVariables(Map<String, Object> resultVariables) {
    this.resultVariables = resultVariables == null ? null : new HashMap<>(resultVariables);
  }
}
