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

import com.epam.digital.data.platform.dso.api.dto.SignFileRequestDto;
import com.epam.digital.data.platform.dso.api.dto.SignFileResponseDto;
import com.epam.digital.data.platform.dso.client.config.DigitalOpsFeignConfig;
import feign.error.ErrorHandling;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign REST client for digital signature file operations. Processes requests for signing
 * files in Ceph or other storage systems.
 */
@FeignClient(name = "digital-signature-file-client", url = "${digital-signature-service.url}/api/file", configuration = DigitalOpsFeignConfig.class)
public interface DigitalSignatureFileClient {

  /**
   * Creates signature for the specified file and replaces the original with signed one.
   *
   * @param keyName         optional key name parameter
   * @param signFileRequest request object with key to Ceph data
   * @return sign response with boolean flag
   */
  @ErrorHandling
  @PostMapping("/sign")
  SignFileResponseDto sign(
    @RequestParam(required = false) String keyName,
    @RequestBody SignFileRequestDto signFileRequest);
}
