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

import com.epam.digital.data.platform.dso.api.dto.OwnerResponseDto;
import com.epam.digital.data.platform.dso.api.dto.SignDataResponseDto;
import com.epam.digital.data.platform.dso.api.dto.SignInfoRequestDto;
import com.epam.digital.data.platform.dso.api.dto.SignatureInfoResponseDto;
import com.epam.digital.data.platform.dso.api.dto.ValidationResponseDto;
import com.epam.digital.data.platform.dso.api.dto.VerificationRequestDto;
import com.epam.digital.data.platform.dso.api.dto.VerificationResponseDto;
import com.epam.digital.data.platform.dso.api.dto.VerifySubjectRequestDto;
import com.epam.digital.data.platform.dso.api.dto.VerifySubjectResponseDto;
import com.epam.digital.data.platform.dso.client.config.DigitalOpsFeignConfig;
import feign.error.ErrorHandling;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

/**
 * Feign REST client for digital signature service. Processes requests related to user-created
 * digital signatures. Compatible with both old and new API versions.
 */
@FeignClient(name = "digital-signature-client", url = "${digital-signature-service.url}/api/esignature", configuration = DigitalOpsFeignConfig.class)
public interface DigitalSignatureClient {

  /**
   * Verifies signature validity for officer (new signature-aware version).
   *
   * @param xAccessToken optional access token header
   * @param request      request object with signature and data to verify
   * @return verification response
   */
  @ErrorHandling
  @PostMapping("/officer/verify")
  VerificationResponseDto verifyOfficer(
    @RequestHeader(value = "X-Access-Token", required = false) String xAccessToken,
    @RequestBody VerificationRequestDto request);

  /**
   * Returns signature owner info with auth timeout verification.
   *
   * @param request request object with signature and data
   * @return signature owner info
   */
  @ErrorHandling
  @PostMapping("/owner")
  OwnerResponseDto getOwner(@RequestBody VerificationRequestDto request);

  /**
   * Returns signature owner info (infinite timeout).
   *
   * @param request request object with signature and data
   * @return signature owner info
   */
  @ErrorHandling
  @PostMapping("/owner-infinite")
  OwnerResponseDto getOwnerInfinite(@RequestBody VerificationRequestDto request);

  /**
   * Verifies signature validity for citizen (new signature-aware version).
   *
   * @param xAccessToken optional access token header
   * @param request      request object with signature and data to verify
   * @return verification response
   */
  @ErrorHandling
  @PostMapping("/citizen/verify")
  VerifySubjectResponseDto verifyCitizen(
    @RequestHeader(value = "X-Access-Token", required = false) String xAccessToken,
    @RequestBody VerifySubjectRequestDto request);

  /**
   * Validates provided signed data using the passed container type.
   *
   * @param request request object with data that includes a signature in Base64
   * @return validation response
   */
  @ErrorHandling
  @PostMapping("/validate")
  ValidationResponseDto validate(@RequestBody SignInfoRequestDto request,
                                 @RequestHeader(required = false) Map<String, String> headers);

  /**
   * Retrieves signature details from signed data using the passed container type.
   *
   * @param request request object with data that includes a signature in Base64
   * @return signature info response
   */
  @ErrorHandling
  @PostMapping("/info")
  SignatureInfoResponseDto info(@RequestBody SignInfoRequestDto request,
                                @RequestHeader(required = false) Map<String, String> headers);

  /**
   * Retrieves content from signed data using the passed container type.
   *
   * @param request request object with data that includes a signature in Base64
   * @return signature content response
   */
  @ErrorHandling
  @PostMapping("/content")
  SignDataResponseDto content(@RequestBody SignInfoRequestDto request,
                              @RequestHeader(required = false) Map<String, String> headers);
}
