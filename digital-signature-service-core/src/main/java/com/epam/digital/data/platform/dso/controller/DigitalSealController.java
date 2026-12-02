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

import com.epam.digital.data.platform.dso.api.dto.SignRequestDto;
import com.epam.digital.data.platform.dso.api.dto.SignResponseDto;
import com.epam.digital.data.platform.dso.api.dto.VerificationRequestDto;
import com.epam.digital.data.platform.dso.api.dto.VerificationResponseDto;
import com.epam.digital.data.platform.dso.spi.api.ResponseMapperService;
import com.epam.digital.data.platform.dso.spi.api.SignatureSealService;
import com.epam.digital.data.platform.dso.spi.api.exception.SignatureException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eseal")
@RequiredArgsConstructor
public class DigitalSealController {

  private static final String JWT_FORMAT_REGEX =
      "^[A-Za-z0-9-_=]++\\.[A-Za-z0-9-_=]++\\.?[A-Za-z0-9-_.+/=]*+$";

  private final ResponseMapperService responseMapperService;
  private final SignatureSealService signatureSealService;

  @PostMapping("/sign")
  public SignResponseDto sign(
      @RequestParam(required = false) String keyName,
      @RequestBody @Valid SignRequestDto signRequest) throws SignatureException {
    return signatureSealService.sign(signRequest.getData(), keyName);
  }

  @PostMapping("/verify")
  @ResponseStatus(HttpStatus.OK)
  public VerificationResponseDto verify(
      @RequestHeader(value = "X-Access-Token", required = false)
      @Pattern(regexp = JWT_FORMAT_REGEX) String xAccessToken,
      @RequestBody @Valid VerificationRequestDto verifyRequest) {
    return responseMapperService.toVerificationResponseDto(
        signatureSealService.verifySeal(verifyRequest.getData(), verifyRequest.getSignature()));
  }
}
