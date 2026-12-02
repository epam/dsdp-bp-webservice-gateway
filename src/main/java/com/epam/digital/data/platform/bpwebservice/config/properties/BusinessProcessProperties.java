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
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class BusinessProcessProperties {

  private String processDefinitionId;
  private List<String> startVars;
  private List<String> returnVars;
  private boolean requiresSignature;

  public List<String> getStartVars() {
    return startVars == null ? null : Collections.unmodifiableList(startVars);
  }

  public List<String> getReturnVars() {
    return returnVars == null ? null : Collections.unmodifiableList(returnVars);
  }

  public void setStartVars(List<String> startVars) {
    this.startVars = startVars == null ? null : new ArrayList<>(startVars);
  }

  public void setReturnVars(List<String> returnVars) {
    this.returnVars = returnVars == null ? null : new ArrayList<>(returnVars);
  }
}
