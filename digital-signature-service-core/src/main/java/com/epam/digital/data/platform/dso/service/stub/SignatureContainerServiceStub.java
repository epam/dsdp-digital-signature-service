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

import com.epam.digital.data.platform.dso.api.dto.ContentDto;
import com.epam.digital.data.platform.dso.api.dto.SignDataResponseDto;
import com.epam.digital.data.platform.dso.api.dto.SignFormat;
import com.epam.digital.data.platform.dso.api.dto.SignatureInfoResponseDto;
import com.epam.digital.data.platform.dso.spi.api.SignatureContainerService;
import com.epam.digital.data.platform.dso.spi.api.model.ValidationByContainerResult;

import java.util.List;

public class SignatureContainerServiceStub implements SignatureContainerService {

  @Override
  public ValidationByContainerResult validate(String data, SignFormat container) {
    return new ValidationByContainerResult(true, SignFormat.ALL);
  }

  @Override
  public SignatureInfoResponseDto getSignDetails(String data, SignFormat container) {
    return new SignatureInfoResponseDto(List.of());
  }

  @Override
  public SignDataResponseDto getSignContent(String data, SignFormat container) {
    return new SignDataResponseDto(
        List.of(ContentDto.builder().data("stub-data").name("stub-name").build()));
  }
}
