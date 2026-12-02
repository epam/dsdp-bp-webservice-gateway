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
import com.epam.digital.data.platform.bpwebservice.service.StartBpPort;
import com.epam.digital.data.platform.starter.errorhandling.dto.SystemErrorDto;
import com.epam.digital.data.platform.starter.security.annotation.PreAuthorizeAnySystemRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@PreAuthorizeAnySystemRole
@Tag(description = "Business process web service gateway Rest API", name = "bp-webservice-gateway-api")
public class StartBpController {

  private final StartBpPort service;

  @PostMapping("/start-bp")
  @Operation(
      summary = "Start process instance",
      description = """
          ### Endpoint purpose:
           This endpoint allows you to start a business process instance based on the provided \
          _businessProcessDefinitionKey_ in request body.
          ### Business process start validation:
           This endpoint requires valid _businessProcessDefinitionKey_ and _startVariables_. \
          If no business process definition found or required parameters are missing, \
          then _422_ response code returned.""",
      parameters = @Parameter(
          in = ParameterIn.HEADER,
          name = "X-Access-Token",
          description = "Token used for endpoint security",
          required = true,
          schema = @Schema(type = "string")
      ),
      requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = BusinessProcessStartDataRequest.class),
              examples = {
                  @ExampleObject(value = """
                      {
                        "businessProcessDefinitionKey": "my-business-process",
                        "startVariables": {
                          "variable1": "value1",
                          "variable2": "value2",
                          "variable3": null
                        }
                      }""")
              }
          )
      ),
      responses = {
          @ApiResponse(
              description = "Returns result variable of business process",
              responseCode = "200",
              content = @Content(
                  mediaType = MediaType.APPLICATION_JSON_VALUE,
                  schema = @Schema(implementation = BusinessProcessStartResponse.class),
                  examples = {
                      @ExampleObject(value = """
                          {
                            "resultVariables": {
                              "return_var_1": "return_value_1",
                              "return_var_2": null
                            }
                          }""")
                  })),
          @ApiResponse(
              description =
                  "Business process definition not found in allowed inbound process definitions",
              responseCode = "404",
              content = @Content(
                  mediaType = MediaType.APPLICATION_JSON_VALUE,
                  schema = @Schema(implementation = SystemErrorDto.class))),
          @ApiResponse(
              description =
                  "Business process definition cannot be started or missing required start "
                      + "variable for the business process",
              responseCode = "422",
              content = @Content(
                  mediaType = MediaType.APPLICATION_JSON_VALUE,
                  schema = @Schema(implementation = SystemErrorDto.class))),
          @ApiResponse(
              description = "Internal server error",
              responseCode = "500",
              content = @Content(
                  mediaType = MediaType.APPLICATION_JSON_VALUE,
                  schema = @Schema(implementation = SystemErrorDto.class)))
      })
  public BusinessProcessStartResponse startBp(
      @RequestBody BusinessProcessStartDataRequest startBpRestRequest) {
    return service.startBp(startBpRestRequest);
  }

  @PostMapping("/start-bp/{key}")
  @Operation(
      summary = "Start process instance by key",
      description = """
          ### Endpoint purpose:
           This endpoint allows you to start a business process instance by process definition key.
          ### Business process start validation:
           This endpoint requires valid process definition key and _startVariables_. \
          If no business process definition found or required parameters are missing, \
          then _422_ response code returned.""",
      parameters = {
          @Parameter(
              in = ParameterIn.HEADER,
              name = "X-Access-Token",
              description = "Token used for endpoint security",
              required = true,
              schema = @Schema(type = "string")
          ),
          @Parameter(
              in = ParameterIn.PATH,
              name = "key",
              description = "Process definition key",
              schema = @Schema(type = "string")
          )
      },
      requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = BusinessProcessStartVariableRequest.class),
              examples = {
                  @ExampleObject(value = """
                      {
                        "startVariables": {
                          "variable1": "value1",
                          "variable2": "value2",
                          "variable3": null
                        }
                      }""")
              }
          )
      ),
      responses = {
          @ApiResponse(
              description = "Returns result variable of business process",
              responseCode = "200",
              content = @Content(
                  mediaType = MediaType.APPLICATION_JSON_VALUE,
                  schema = @Schema(implementation = BusinessProcessStartResponse.class),
                  examples = {
                      @ExampleObject(value = """
                          {
                            "resultVariables": {
                              "return_var_1": "return_value_1",
                              "return_var_2": null
                            }
                          }""")
                  })),
          @ApiResponse(
              description =
                  "Business process definition not found in allowed inbound process definitions",
              responseCode = "404",
              content = @Content(
                  mediaType = MediaType.APPLICATION_JSON_VALUE,
                  schema = @Schema(implementation = SystemErrorDto.class))),
          @ApiResponse(
              description =
                  "Business process definition cannot be started or missing required start "
                      + "variable for the business process",
              responseCode = "422",
              content = @Content(
                  mediaType = MediaType.APPLICATION_JSON_VALUE,
                  schema = @Schema(implementation = SystemErrorDto.class))),
          @ApiResponse(
              description = "Internal server error",
              responseCode = "500",
              content = @Content(
                  mediaType = MediaType.APPLICATION_JSON_VALUE,
                  schema = @Schema(implementation = SystemErrorDto.class)))
      })
  public BusinessProcessStartResponse startBpByDefinitionKey(
      @PathVariable("key") String processDefinitionKey,
      @RequestBody BusinessProcessStartVariableRequest startBpRestRequest) {
    var request = BusinessProcessStartDataRequest.builder()
        .businessProcessDefinitionKey(processDefinitionKey)
        .startVariables(startBpRestRequest.getStartVariables())
        .build();
    return service.startBp(request);
  }
}
