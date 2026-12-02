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

package com.epam.digital.data.platform.bpwebservice.config.properties;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class InboundIntegrationsBusinessProcessPropertiesTest {

  @Test
  void setUp_withProcessDefinitions_buildsMap() {
    var props = new InboundIntegrationsBusinessProcessProperties();
    var bp = new BusinessProcessProperties();
    bp.setProcessDefinitionId("my-bp");
    props.setProcessDefinitions(List.of(bp));

    props.setUp();

    assertThat(props.findBusinessProcessProperties("my-bp")).isSameAs(bp);
  }

  @Test
  void setUp_withNullProcessDefinitions_returnsEmptyMap() {
    var props = new InboundIntegrationsBusinessProcessProperties();
    props.setProcessDefinitions(null);

    props.setUp();

    assertThat(props.findBusinessProcessProperties("any")).isNull();
  }

  @Test
  void findBusinessProcessProperties_unknownKey_returnsNull() {
    var props = new InboundIntegrationsBusinessProcessProperties();
    props.setProcessDefinitions(List.of());
    props.setUp();

    assertThat(props.findBusinessProcessProperties("nonexistent")).isNull();
  }

  @Test
  void toString_containsMapContent() {
    var props = new InboundIntegrationsBusinessProcessProperties();
    props.setProcessDefinitions(List.of());
    props.setUp();

    assertThat(props.toString()).contains("InboundIntegrationsBusinessProcessProperties");
  }
}
