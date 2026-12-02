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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.mockito.Mockito.mock;

import com.epam.digital.data.platform.dso.api.dto.OwnerResponseDto;
import com.epam.digital.data.platform.dso.api.dto.VerificationResponseDto;
import com.epam.digital.data.platform.dso.exception.RestExceptionHandler;
import com.epam.digital.data.platform.dso.spi.api.ResponseMapperService;
import com.epam.digital.data.platform.dso.spi.api.SignatureContainerService;
import com.epam.digital.data.platform.dso.spi.api.SignatureOwnerService;
import com.epam.digital.data.platform.dso.spi.api.UserSignatureValidation;
import com.epam.digital.data.platform.dso.spi.api.exception.SignatureException;
import com.epam.digital.data.platform.dso.spi.api.model.ValidationResult;
import com.epam.digital.data.platform.dso.spi.api.model.ValidationByContainerResult;
import com.epam.digital.data.platform.starter.security.PermitAllSecurityAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DigitalSignatureController.class)
@Import({PermitAllSecurityAutoConfiguration.class, RestExceptionHandler.class})
@TestPropertySource(properties = "platform.security.enabled=false")
class DigitalSignatureControllerTest {

  private static final String BASE_URL = "/api/esignature";
  private static final String VALID_JWT =
      "eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyIn0.sig";

  @Autowired MockMvc mockMvc;
  @MockitoBean ResponseMapperService responseMapperService;
  @MockitoBean UserSignatureValidation userSignatureValidation;
  @MockitoBean SignatureOwnerService signatureOwnerService;
  @MockitoBean SignatureContainerService signatureContainerService;

  @Test
  void verifyOfficer_validRequest_returns200() throws Exception {
    when(userSignatureValidation.verifyOfficer(any(), any(), any()))
        .thenReturn(new ValidationResult(true));
    when(responseMapperService.toVerificationResponseDto(any()))
        .thenReturn(new VerificationResponseDto(true, null));

    mockMvc.perform(post(BASE_URL + "/officer/verify")
            .header("X-Access-Token", VALID_JWT)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.valid").value(true));
  }

  @Test
  void verifyOfficer_emptyBody_returns400() throws Exception {
    mockMvc.perform(post(BASE_URL + "/officer/verify")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void verifyOfficer_invalidJwtHeader_returns400() throws Exception {
    mockMvc.perform(post(BASE_URL + "/officer/verify")
            .header("X-Access-Token", "not-a-jwt!!!")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void getOwner_validRequest_returns200() throws Exception {
    when(signatureOwnerService.getOwner(any(), any()))
        .thenReturn(mock(OwnerResponseDto.class));

    mockMvc.perform(post(BASE_URL + "/owner")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\"}"))
        .andExpect(status().isOk());
  }

  @Test
  void getOwner_emptyBody_returns400() throws Exception {
    mockMvc.perform(post(BASE_URL + "/owner")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void getOwnerInfinite_validRequest_returns200() throws Exception {
    when(signatureOwnerService.getOwnerInfinite(any(), any()))
        .thenReturn(mock(OwnerResponseDto.class));

    mockMvc.perform(post(BASE_URL + "/owner-infinite")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\"}"))
        .andExpect(status().isOk());
  }

  @Test
  void getOwnerInfinite_signatureException_returns422() throws Exception {
    when(signatureOwnerService.getOwnerInfinite(any(), any()))
        .thenThrow(new SignatureException(() -> "ERROR_EXPIRED", "expired"));

    mockMvc.perform(post(BASE_URL + "/owner-infinite")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\"}"))
        .andExpect(status().isUnprocessableEntity());
  }

  @Test
  void verifyCitizen_validRequest_returns200() throws Exception {
    when(userSignatureValidation.verifyCitizen(any(), any(), any(), any()))
        .thenReturn(new ValidationResult(true));
    when(responseMapperService.toVerifySubjectResponseDto(any())).thenReturn(null);

    mockMvc.perform(post(BASE_URL + "/citizen/verify")
            .header("X-Access-Token", VALID_JWT)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"signature\":\"s\",\"allowedSubjects\":[]}"))
        .andExpect(status().isOk());
  }

  @Test
  void validate_validRequest_returns200() throws Exception {
    when(signatureContainerService.validate(any(), any()))
        .thenReturn(mock(ValidationByContainerResult.class));
    when(responseMapperService.toValidationResponseDto(any())).thenReturn(null);

    mockMvc.perform(post(BASE_URL + "/validate")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"container\":\"ASIC\"}"))
        .andExpect(status().isOk());
  }

  @Test
  void validate_emptyBody_returns400() throws Exception {
    mockMvc.perform(post(BASE_URL + "/validate")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void info_validRequest_returns200() throws Exception {
    when(signatureContainerService.getSignDetails(any(), any())).thenReturn(null);

    mockMvc.perform(post(BASE_URL + "/info")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"container\":\"ASIC\"}"))
        .andExpect(status().isOk());
  }

  @Test
  void content_validRequest_returns200() throws Exception {
    when(signatureContainerService.getSignContent(any(), any())).thenReturn(null);

    mockMvc.perform(post(BASE_URL + "/content")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"data\":\"d\",\"container\":\"ASIC\"}"))
        .andExpect(status().isOk());
  }
}
