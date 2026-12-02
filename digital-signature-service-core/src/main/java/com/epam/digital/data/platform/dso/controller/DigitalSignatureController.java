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

import com.epam.digital.data.platform.dso.api.dto.OwnerResponseDto;
import com.epam.digital.data.platform.dso.api.dto.SignDataResponseDto;
import com.epam.digital.data.platform.dso.api.dto.SignInfoRequestDto;
import com.epam.digital.data.platform.dso.api.dto.SignatureInfoResponseDto;
import com.epam.digital.data.platform.dso.api.dto.ValidationResponseDto;
import com.epam.digital.data.platform.dso.api.dto.VerificationRequestDto;
import com.epam.digital.data.platform.dso.api.dto.VerificationResponseDto;
import com.epam.digital.data.platform.dso.api.dto.VerifySubjectRequestDto;
import com.epam.digital.data.platform.dso.api.dto.VerifySubjectResponseDto;
import com.epam.digital.data.platform.dso.spi.api.ResponseMapperService;
import com.epam.digital.data.platform.dso.spi.api.SignatureContainerService;
import com.epam.digital.data.platform.dso.spi.api.SignatureOwnerService;
import com.epam.digital.data.platform.dso.spi.api.UserSignatureValidation;
import com.epam.digital.data.platform.dso.spi.api.exception.SignatureException;
import com.epam.digital.data.platform.dso.spi.api.exception.SignatureOwnerException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/esignature")
@RequiredArgsConstructor
public class DigitalSignatureController {

  private static final String JWT_FORMAT_REGEX =
      "^[A-Za-z0-9-_=]++\\.[A-Za-z0-9-_=]++\\.?[A-Za-z0-9-_.+/=]*+$";

  private final ResponseMapperService responseMapperService;
  private final UserSignatureValidation userSignatureValidation;
  private final SignatureOwnerService signatureOwnerService;
  private final SignatureContainerService signatureContainerService;

  @PostMapping("/officer/verify")
  public VerificationResponseDto verifyOfficer(
      @RequestHeader(value = "X-Access-Token", required = false)
      @Pattern(regexp = JWT_FORMAT_REGEX) String xAccessToken,
      @RequestBody @Valid VerificationRequestDto request) {
    return responseMapperService.toVerificationResponseDto(
        userSignatureValidation.verifyOfficer(xAccessToken, request.getData(), request.getSignature()));
  }

  @PostMapping("/owner")
  public OwnerResponseDto getOwner(@RequestBody @Valid VerificationRequestDto request) {
    return signatureOwnerService.getOwner(request.getData(), request.getSignature());
  }

  @PostMapping("/owner-infinite")
  public OwnerResponseDto getOwnerInfinite(@RequestBody @Valid VerificationRequestDto request) {
    OwnerResponseDto owner;
    try {
      owner = signatureOwnerService.getOwnerInfinite(request.getData(), request.getSignature());
    } catch (SignatureException e) {
      throw new SignatureOwnerException(e);
    }
    return owner;
  }

  @PostMapping("/citizen/verify")
  public VerifySubjectResponseDto verifyCitizen(
      @RequestHeader(value = "X-Access-Token", required = false)
      @Pattern(regexp = JWT_FORMAT_REGEX) String xAccessToken,
      @RequestBody @Valid VerifySubjectRequestDto request) {
    return responseMapperService.toVerifySubjectResponseDto(userSignatureValidation
        .verifyCitizen(xAccessToken, request.getData(), request.getSignature(),
            request.getAllowedSubjects()));
  }

  @PostMapping("/validate")
  public ValidationResponseDto validate(@RequestBody @Valid SignInfoRequestDto request) {
    return responseMapperService.toValidationResponseDto(
        signatureContainerService.validate(request.getData(), request.getContainer()));
  }

  @PostMapping("/info")
  public SignatureInfoResponseDto info(@RequestBody @Valid SignInfoRequestDto request) {
    return signatureContainerService.getSignDetails(request.getData(), request.getContainer());
  }

  @PostMapping("/content")
  public SignDataResponseDto content(@RequestBody @Valid SignInfoRequestDto request) {
    return signatureContainerService.getSignContent(request.getData(), request.getContainer());
  }
}
