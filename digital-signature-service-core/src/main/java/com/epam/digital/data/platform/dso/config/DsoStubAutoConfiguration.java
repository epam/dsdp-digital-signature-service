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

package com.epam.digital.data.platform.dso.config;

import com.epam.digital.data.platform.dso.service.ResponseMapperServiceImpl;
import com.epam.digital.data.platform.dso.service.stub.KeyServiceStub;
import com.epam.digital.data.platform.dso.service.stub.SignatureContainerServiceStub;
import com.epam.digital.data.platform.dso.service.stub.SignatureFileServiceStub;
import com.epam.digital.data.platform.dso.service.stub.SignatureOwnerServiceStub;
import com.epam.digital.data.platform.dso.service.stub.SignatureSealServiceStub;
import com.epam.digital.data.platform.dso.service.stub.UserSignatureValidationStub;
import com.epam.digital.data.platform.dso.spi.api.KeyService;
import com.epam.digital.data.platform.dso.spi.api.ResponseMapperService;
import com.epam.digital.data.platform.dso.spi.api.SignatureContainerService;
import com.epam.digital.data.platform.dso.spi.api.SignatureFileService;
import com.epam.digital.data.platform.dso.spi.api.SignatureOwnerService;
import com.epam.digital.data.platform.dso.spi.api.SignatureSealService;
import com.epam.digital.data.platform.dso.spi.api.UserSignatureValidation;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Registers stub implementations for all 6 SPI interfaces.
 * Each bean is annotated with @ConditionalOnMissingBean so a country-specific provider
 * (UA IIT or AZ ASAN) can override any or all of them simply by declaring its own beans.
 */
@AutoConfiguration
public class DsoStubAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  public SignatureSealService stubSignatureSealService() {
    return new SignatureSealServiceStub();
  }

  @Bean
  @ConditionalOnMissingBean
  public UserSignatureValidation stubUserSignatureValidation() {
    return new UserSignatureValidationStub();
  }

  @Bean
  @ConditionalOnMissingBean
  public SignatureContainerService stubSignatureContainerService() {
    return new SignatureContainerServiceStub();
  }

  @Bean
  @ConditionalOnMissingBean
  public SignatureOwnerService stubSignatureOwnerService() {
    return new SignatureOwnerServiceStub();
  }

  @Bean
  @ConditionalOnMissingBean
  public SignatureFileService stubSignatureFileService() {
    return new SignatureFileServiceStub();
  }

  @Bean
  @ConditionalOnMissingBean
  public KeyService stubKeyService() {
    return new KeyServiceStub();
  }

  @Bean
  @ConditionalOnMissingBean
  public ResponseMapperService responseMapperService() {
    return new ResponseMapperServiceImpl();
  }
}
