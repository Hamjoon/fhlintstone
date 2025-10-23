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
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.DomainResource;
import org.hl7.fhir.r5.model.Organization;
import org.hl7.fhir.r5.model.Person;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class DomainResourceAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(DomainResourceAccessorR5.class)
                .withRedefinedSuperclass()
                .withRedefinedSubclass(MetadataResourceAccessorR5.class)
                .withPrefabValues(Base.class, new Bundle().setId("red"), new Bundle().setId("blue"))
                .withPrefabValues(Resource.class, (Organization) new Organization().setId("red"), (Organization)
                        new Organization().setId("blue"))
                .withPrefabValues(
                        DomainResource.class, (Person) new Person().setId("red"), (Person) new Person().setId("blue"))
                .withPrefabValues(StringType.class, new StringType("red"), new StringType("blue"))
                .verify();
    }
}
