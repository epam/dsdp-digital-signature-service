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

import com.epam.digital.data.platform.dso.spi.api.SignatureFileService;
import com.epam.digital.data.platform.starter.security.PermitAllSecurityAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DigitalSignatureFileController.class)
@Import(PermitAllSecurityAutoConfiguration.class)
@TestPropertySource(properties = "platform.security.enabled=false")
class DigitalSignatureFileControllerTest {

  @Autowired MockMvc mockMvc;
  @MockitoBean SignatureFileService signatureFileService;

  @Test
  void sign_returnsTrueWhenSigned() throws Exception {
    when(signatureFileService.signFile("some/ceph/key", null)).thenReturn(true);

    mockMvc.perform(post("/api/file/sign")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"cephKey\":\"some/ceph/key\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.signed").value(true));
  }

  @Test
  void sign_returnsFalseWhenNotSigned() throws Exception {
    when(signatureFileService.signFile(any(), any())).thenReturn(false);

    mockMvc.perform(post("/api/file/sign")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"cephKey\":\"key\"}"))
        .andExpect(jsonPath("$.signed").value(false));
  }

  @Test
  void sign_missingCephKey_returns400() throws Exception {
    mockMvc.perform(post("/api/file/sign")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void sign_withKeyName_passesKeyNameToService() throws Exception {
    when(signatureFileService.signFile("k", "myKey")).thenReturn(true);

    mockMvc.perform(post("/api/file/sign")
            .param("keyName", "myKey")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"cephKey\":\"k\"}"))
        .andExpect(status().isOk());

    verify(signatureFileService).signFile("k", "myKey");
  }
}
