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

import com.epam.digital.data.platform.dso.spi.api.KeyService;
import com.epam.digital.data.platform.dso.spi.api.exception.SignatureException;
import com.epam.digital.data.platform.dso.spi.api.model.CertificateResponse;
import com.epam.digital.data.platform.dso.spi.api.model.DecryptUserInfoRequest;
import com.epam.digital.data.platform.dso.spi.api.model.UserInfoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/key")
@RequiredArgsConstructor
public class DigitalKeyController {

  private final KeyService keyService;

  @GetMapping("/certificate")
  public CertificateResponse certificate(@RequestParam(required = false) String keyName)
      throws SignatureException {
    return keyService.certificate(keyName);
  }

  @PostMapping("/decrypt")
  public UserInfoResponse decryptUserInfo(
      @RequestParam(required = false) String keyName,
      @RequestBody DecryptUserInfoRequest request) throws SignatureException {
    return keyService.decryptUserInfo(request.getEncryptedUserInfo(), keyName);
  }
}
