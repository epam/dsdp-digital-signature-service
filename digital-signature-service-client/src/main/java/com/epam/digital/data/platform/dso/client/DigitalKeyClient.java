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

package com.epam.digital.data.platform.dso.client;

import com.epam.digital.data.platform.dso.client.config.DigitalOpsFeignConfig;
import com.epam.digital.data.platform.dso.spi.api.model.CertificateResponse;
import com.epam.digital.data.platform.dso.spi.api.model.DecryptUserInfoRequest;
import com.epam.digital.data.platform.dso.spi.api.model.UserInfoResponse;
import feign.error.ErrorHandling;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign REST client for digital key operations. Processes requests related to key management,
 * certificate retrieval, and user information decryption.
 */
@FeignClient(name = "digital-key-client", url = "${digital-signature-service.url}/api/key", configuration = DigitalOpsFeignConfig.class)
public interface DigitalKeyClient {

  /**
   * Retrieves a key certificate by optional key name.
   *
   * @param keyName optional key name parameter
   * @return certificate response
   */
  @ErrorHandling
  @GetMapping("/certificate")
  CertificateResponse certificate(@RequestParam(required = false) String keyName);

  /**
   * Decrypts user information using the specified key.
   *
   * @param keyName optional key name parameter
   * @param request decrypt user info request
   * @return user info response
   */
  @ErrorHandling
  @PostMapping("/decrypt")
  UserInfoResponse decryptUserInfo(
    @RequestParam(required = false) String keyName,
    @RequestBody DecryptUserInfoRequest request);
}
