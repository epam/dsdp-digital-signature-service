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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.epam.digital.data.platform.dso.api.dto.SignFormat;
import com.epam.digital.data.platform.dso.api.dto.Subject;
import org.junit.jupiter.api.Test;

import java.util.List;

class SignatureServiceStubTest {

  private final SignatureSealServiceStub sealService = new SignatureSealServiceStub();
  private final UserSignatureValidationStub userValidation = new UserSignatureValidationStub();
  private final SignatureContainerServiceStub containerService = new SignatureContainerServiceStub();
  private final SignatureOwnerServiceStub ownerService = new SignatureOwnerServiceStub();
  private final KeyServiceStub keyService = new KeyServiceStub();

  @Test
  void signatureSeal_verifySeal_returnsValid() {
    assertTrue(sealService.verifySeal("data", "sig").isValid());
  }

  @Test
  void signatureSeal_sign_returnsStubValue() throws Exception {
    assertEquals("stub-eseal-value", sealService.sign("data", null).getSignature());
  }

  @Test
  void userValidation_verifyOfficer_returnsValid() {
    assertTrue(userValidation.verifyOfficer("token", "data", "sig").isValid());
  }

  @Test
  void userValidation_verifyCitizen_returnsValid() {
    assertTrue(userValidation.verifyCitizen("token", "data", "sig", List.of(Subject.INDIVIDUAL)).isValid());
  }

  @Test
  void container_validate_returnsValid() {
    assertTrue(containerService.validate("data", SignFormat.ALL).isValid());
  }

  @Test
  void container_getSignDetails_returnsEmptyList() {
    assertEquals(List.of(), containerService.getSignDetails("data", SignFormat.ALL).getInfo());
  }

  @Test
  void container_getSignContent_returnsStubContent() {
    var content = containerService.getSignContent("data", SignFormat.ALL).getContent();
    assertEquals("stub-data", content.get(0).getData());
    assertEquals("stub-name", content.get(0).getName());
  }

  @Test
  void owner_getOwner_returnsStubValues() {
    var owner = ownerService.getOwner("data", "sig");
    assertEquals("stub-drfo", owner.getDrfo());
    assertEquals("stub-edrpou", owner.getEdrpou());
    assertEquals("stub-fullName", owner.getFullName());
  }

  @Test
  void owner_getOwnerInfinite_returnsStubValues() {
    var owner = ownerService.getOwnerInfinite("data", "sig");
    assertEquals("stub-drfo", owner.getDrfo());
    assertEquals("stub-edrpou", owner.getEdrpou());
  }

  @Test
  void keyService_certificate_returnsNull() throws Exception {
    assertNull(keyService.certificate(null));
  }

  @Test
  void keyService_decryptUserInfo_returnsNull() throws Exception {
    assertNull(keyService.decryptUserInfo("enc", null));
  }
}
