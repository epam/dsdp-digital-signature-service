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

package com.epam.digital.data.platform.dso.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.epam.digital.data.platform.dso.api.dto.SignFormat;
import com.epam.digital.data.platform.dso.spi.api.model.ValidationByContainerResult;
import com.epam.digital.data.platform.dso.spi.api.model.ValidationResult;
import org.junit.jupiter.api.Test;

class ResponseMapperServiceTest {

  private final ResponseMapperServiceImpl service = new ResponseMapperServiceImpl();

  @Test
  void toVerificationResponseDto_valid() {
    var response = service.toVerificationResponseDto(new ValidationResult(true));
    assertTrue(response.isValid());
    assertNull(response.getError());
  }

  @Test
  void toVerificationResponseDto_invalid_setsErrorCode() {
    var result = new ValidationResult(() -> "ERROR_SIGNATURE_EXPIRED", "expired");
    var response = service.toVerificationResponseDto(result);
    assertFalse(response.isValid());
    assertEquals("ERROR_SIGNATURE_EXPIRED", response.getError().getMessageKey());
  }

  @Test
  void toVerifySubjectResponseDto_invalid_setsErrorCode() {
    var result = new ValidationResult(() -> "ERROR_EMPTY_FIELD", "empty");
    var response = service.toVerifySubjectResponseDto(result);
    assertFalse(response.isValid());
    assertEquals("ERROR_EMPTY_FIELD", response.getError().getMessageKey());
  }

  @Test
  void toValidationResponseDto_valid() {
    var result = new ValidationByContainerResult(true, SignFormat.CADES);
    var response = service.toValidationResponseDto(result);
    assertTrue(response.isValid());
    assertNull(response.getError());
    assertEquals(SignFormat.CADES, response.getContainer());
  }

  @Test
  void toValidationResponseDto_invalid_setsErrorCodeAndContainer() {
    var result = new ValidationByContainerResult(
        () -> "ERROR_SIGNATURE_EXPIRED", "expired", SignFormat.CADES);
    var response = service.toValidationResponseDto(result);
    assertFalse(response.isValid());
    assertEquals("ERROR_SIGNATURE_EXPIRED", response.getError().getMessageKey());
    assertEquals(SignFormat.CADES, response.getContainer());
  }
}
