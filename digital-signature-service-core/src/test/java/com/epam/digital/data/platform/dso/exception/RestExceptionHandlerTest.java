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

package com.epam.digital.data.platform.dso.exception;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.epam.digital.data.platform.dso.controller.DigitalSealController;
import com.epam.digital.data.platform.dso.spi.api.ResponseMapperService;
import com.epam.digital.data.platform.dso.spi.api.SignatureSealService;
import com.epam.digital.data.platform.dso.spi.api.exception.SignatureException;
import com.epam.digital.data.platform.dso.spi.api.exception.SignatureOwnerException;
import com.epam.digital.data.platform.starter.security.PermitAllSecurityAutoConfiguration;
import jakarta.validation.ConstraintViolationException;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DigitalSealController.class)
@Import({PermitAllSecurityAutoConfiguration.class, RestExceptionHandler.class})
@TestPropertySource(properties = "platform.security.enabled=false")
class RestExceptionHandlerTest {

  @Autowired MockMvc mockMvc;
  @MockitoBean SignatureSealService signatureSealService;
  @MockitoBean ResponseMapperService responseMapperService;

  @Test
  void invalidJwtHeader_returns400() throws Exception {
    mockMvc.perform(post("/api/eseal/verify")
            .header("X-Access-Token", "not-a-jwt!!!")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void signatureOwnerException_returns422() throws Exception {
    var inner = new SignatureException(() -> "ERROR_SIGNATURE_EXPIRED", "expired");
    when(signatureSealService.verifySeal(any(), any()))
        .thenThrow(new SignatureOwnerException(inner));

    mockMvc.perform(post("/api/eseal/verify")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\"}"))
        .andExpect(status().isUnprocessableEntity())
        .andExpect(jsonPath("$.messageKey").value("ERROR_SIGNATURE_EXPIRED"));
  }

  @Test
  void illegalArgumentException_returns400() throws Exception {
    when(signatureSealService.verifySeal(any(), any()))
        .thenThrow(new IllegalArgumentException("bad input"));

    mockMvc.perform(post("/api/eseal/verify")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void constraintViolationException_returns400() throws Exception {
    when(signatureSealService.verifySeal(any(), any()))
        .thenThrow(new ConstraintViolationException("constraint violated", Set.of()));

    mockMvc.perform(post("/api/eseal/verify")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\"}"))
        .andExpect(status().isBadRequest());
  }
}
