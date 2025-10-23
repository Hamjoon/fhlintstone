/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.hl7.fhir.r4b.model.CanonicalResource;
import org.hl7.fhir.r4b.model.DomainResource;
import org.hl7.fhir.r4b.model.NamingSystem;
import org.hl7.fhir.r4b.model.Resource;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class CanonicalResourceAccessorR4BTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(CanonicalResourceAccessorR4B.class)
                .withRedefinedSubclass(CodeSystemAccessorR4B.class)
                .withRedefinedSuperclass()
                .withPrefabValues(
                        CanonicalResource.class,
                        (CanonicalResource) new NamingSystem().setId("red"),
                        (CanonicalResource) new NamingSystem().setId("blue"))
                .withPrefabValues(
                        DomainResource.class, (DomainResource) new NamingSystem().setId("red"), (DomainResource)
                                new NamingSystem().setId("blue"))
                .withPrefabValues(Resource.class, new NamingSystem().setId("red"), new NamingSystem().setId("blue"))
                .withPrefabValues(StringType.class, new StringType("red"), new StringType("blue"))
                .verify();
    }
}
