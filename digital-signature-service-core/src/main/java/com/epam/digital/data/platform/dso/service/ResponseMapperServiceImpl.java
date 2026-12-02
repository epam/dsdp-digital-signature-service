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

import com.epam.digital.data.platform.dso.api.dto.ErrorDto;
import com.epam.digital.data.platform.dso.api.dto.ValidationResponseDto;
import com.epam.digital.data.platform.dso.api.dto.VerificationResponseDto;
import com.epam.digital.data.platform.dso.api.dto.VerifySubjectResponseDto;
import com.epam.digital.data.platform.dso.spi.api.ResponseMapperService;
import com.epam.digital.data.platform.dso.spi.api.model.ValidationByContainerResult;
import com.epam.digital.data.platform.dso.spi.api.model.ValidationResult;
import org.springframework.stereotype.Component;

@Component
public class ResponseMapperServiceImpl implements ResponseMapperService {

  @Override
  public VerificationResponseDto toVerificationResponseDto(ValidationResult result) {
    return new VerificationResponseDto(result.isValid(), getErrorDto(result));
  }

  @Override
  public VerifySubjectResponseDto toVerifySubjectResponseDto(ValidationResult result) {
    return new VerifySubjectResponseDto(result.isValid(), getErrorDto(result));
  }

  @Override
  public ValidationResponseDto toValidationResponseDto(ValidationByContainerResult result) {
    return new ValidationResponseDto(result.isValid(), result.getContainer(), getErrorDto(result));
  }

  private ErrorDto getErrorDto(ValidationResult result) {
    if (result.isValid()) {
      return null;
    }
    var errorCode = result.getErrorCode().getName();
    var errorMessage = result.getErrorMessage();
    return new ErrorDto(errorCode, errorMessage, errorCode, null);
  }
}
