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

package com.epam.digital.data.platform.dso.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.epam.digital.data.platform.dso.api.dto.SignResponseDto;
import com.epam.digital.data.platform.dso.api.dto.VerificationResponseDto;
import com.epam.digital.data.platform.dso.spi.api.ResponseMapperService;
import com.epam.digital.data.platform.dso.spi.api.SignatureSealService;
import com.epam.digital.data.platform.dso.spi.api.model.ValidationResult;
import com.epam.digital.data.platform.starter.security.PermitAllSecurityAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DigitalSealController.class)
@Import(PermitAllSecurityAutoConfiguration.class)
@TestPropertySource(properties = "platform.security.enabled=false")
class DigitalSealControllerTest {

  private static final String BASE_URL = "/api/eseal";

  @Autowired MockMvc mockMvc;
  @MockitoBean SignatureSealService signatureSealService;
  @MockitoBean ResponseMapperService responseMapperService;

  @Test
  void sign_withData_returns200() throws Exception {
    when(signatureSealService.sign("data", null))
        .thenReturn(SignResponseDto.builder().signature("sig").build());

    mockMvc.perform(post(BASE_URL + "/sign")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"data\"}"))
        .andExpect(status().isOk());

    verify(signatureSealService).sign("data", null);
  }

  @Test
  void sign_emptyBody_returns400() throws Exception {
    mockMvc.perform(post(BASE_URL + "/sign")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void verify_validRequest_returns200() throws Exception {
    when(signatureSealService.verifySeal(any(), any())).thenReturn(new ValidationResult(true));
    when(responseMapperService.toVerificationResponseDto(any()))
        .thenReturn(new VerificationResponseDto(true, null));

    mockMvc.perform(post(BASE_URL + "/verify")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.valid").value(true));
  }

  @Test
  void verify_emptyBody_returns400() throws Exception {
    mockMvc.perform(post(BASE_URL + "/verify")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void verify_invalidJwtHeader_returns400() throws Exception {
    mockMvc.perform(post(BASE_URL + "/verify")
            .header("X-Access-Token", "not-a-jwt!!!")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\"}"))
        .andExpect(status().isBadRequest());
  }
}
