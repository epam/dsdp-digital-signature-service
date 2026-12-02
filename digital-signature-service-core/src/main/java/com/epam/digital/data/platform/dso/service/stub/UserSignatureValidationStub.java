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

package com.epam.digital.data.platform.dso.service.stub;

import com.epam.digital.data.platform.dso.api.dto.Subject;
import com.epam.digital.data.platform.dso.spi.api.UserSignatureValidation;
import com.epam.digital.data.platform.dso.spi.api.model.ValidationResult;

import java.util.List;

public class UserSignatureValidationStub implements UserSignatureValidation {

  @Override
  public ValidationResult verifyOfficer(String xAccessToken, String data, String signature) {
    return new ValidationResult(true);
  }

  @Override
  public ValidationResult verifyCitizen(String xAccessToken, String data, String signature,
      List<Subject> allowedSubjects) {
    return new ValidationResult(true);
  }
}
