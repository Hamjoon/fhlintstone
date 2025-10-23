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
import org.hl7.fhir.r4.model.DomainResource;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.MetadataResource;
import org.hl7.fhir.r4.model.Parameters;
import org.hl7.fhir.r4.model.Person;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class MetadataResourceAccessorR4Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(MetadataResourceAccessorR4.class)
                .withRedefinedSubclass(CodeSystemAccessorR4.class)
                .withRedefinedSuperclass()
                .withPrefabValues(
                        MetadataResource.class, (MetadataResource) new ValueSet().setId("red"), (MetadataResource)
                                new ValueSet().setId("blue"))
                .withPrefabValues(DomainResource.class, (DomainResource) new Person().setId("red"), (DomainResource)
                        new Person().setId("blue"))
                .withPrefabValues(Resource.class, new Parameters().setId("red"), new Parameters().setId("blue"))
                .withPrefabValues(Element.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(StringType.class, new StringType("red"), new StringType("blue"))
                .verify();
    }
}
