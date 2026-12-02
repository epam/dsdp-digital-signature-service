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

import static org.assertj.core.api.Assertions.assertThat;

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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = DsoStubAutoConfiguration.class,
    webEnvironment = SpringBootTest.WebEnvironment.NONE)
class DsoStubAutoConfigurationTest {

  @Autowired SignatureSealService signatureSealService;
  @Autowired UserSignatureValidation userSignatureValidation;
  @Autowired SignatureContainerService signatureContainerService;
  @Autowired SignatureOwnerService signatureOwnerService;
  @Autowired SignatureFileService signatureFileService;
  @Autowired KeyService keyService;
  @Autowired ResponseMapperService responseMapperService;

  @Test
  void allSevenBeansRegistered() {
    assertThat(signatureSealService).isNotNull();
    assertThat(userSignatureValidation).isNotNull();
    assertThat(signatureContainerService).isNotNull();
    assertThat(signatureOwnerService).isNotNull();
    assertThat(signatureFileService).isNotNull();
    assertThat(keyService).isNotNull();
    assertThat(responseMapperService).isNotNull();
  }

  @Test
  void beansAreStubInstances() {
    assertThat(signatureSealService).isInstanceOf(SignatureSealServiceStub.class);
    assertThat(userSignatureValidation).isInstanceOf(UserSignatureValidationStub.class);
    assertThat(signatureContainerService).isInstanceOf(SignatureContainerServiceStub.class);
    assertThat(signatureOwnerService).isInstanceOf(SignatureOwnerServiceStub.class);
    assertThat(signatureFileService).isInstanceOf(SignatureFileServiceStub.class);
    assertThat(keyService).isInstanceOf(KeyServiceStub.class);
  }
}
