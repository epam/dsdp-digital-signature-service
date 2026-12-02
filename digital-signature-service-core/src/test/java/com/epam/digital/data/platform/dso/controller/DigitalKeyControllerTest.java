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

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.epam.digital.data.platform.dso.spi.api.KeyService;
import com.epam.digital.data.platform.dso.spi.api.model.CertificateResponse;
import com.epam.digital.data.platform.starter.security.PermitAllSecurityAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DigitalKeyController.class)
@Import(PermitAllSecurityAutoConfiguration.class)
@TestPropertySource(properties = "platform.security.enabled=false")
class DigitalKeyControllerTest {

  @Autowired MockMvc mockMvc;
  @MockitoBean KeyService keyService;

  @Test
  void certificate_noKeyName_returns200() throws Exception {
    when(keyService.certificate(null)).thenReturn(new CertificateResponse("cert-value"));

    mockMvc.perform(get("/api/key/certificate"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.certificate").value("cert-value"));
  }

  @Test
  void certificate_withKeyName_callsServiceWithKeyName() throws Exception {
    when(keyService.certificate("myKey")).thenReturn(new CertificateResponse("cert2"));

    mockMvc.perform(get("/api/key/certificate").param("keyName", "myKey"))
        .andExpect(status().isOk());

    verify(keyService).certificate("myKey");
  }

  @Test
  void decryptUserInfo_returns200() throws Exception {
    when(keyService.decryptUserInfo("enc", null)).thenReturn(null);

    mockMvc.perform(post("/api/key/decrypt")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"encryptedUserInfo\":\"enc\"}"))
        .andExpect(status().isOk());

    verify(keyService).decryptUserInfo("enc", null);
  }
}
