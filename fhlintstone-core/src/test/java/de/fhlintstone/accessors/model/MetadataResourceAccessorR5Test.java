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
import org.hl7.fhir.r5.model.CanonicalResource;
import org.hl7.fhir.r5.model.DomainResource;
import org.hl7.fhir.r5.model.MetadataResource;
import org.hl7.fhir.r5.model.NamingSystem;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class MetadataResourceAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(MetadataResourceAccessorR5.class)
                .withRedefinedSuperclass()
                .withRedefinedSubclass(ValueSetAccessorR5.class)
                .withPrefabValues(
                        MetadataResource.class, (MetadataResource) new NamingSystem().setId("red"), (MetadataResource)
                                new NamingSystem().setId("blue"))
                .withPrefabValues(
                        CanonicalResource.class,
                        (CanonicalResource) new NamingSystem().setId("red"),
                        (CanonicalResource) new NamingSystem().setId("blue"))
                .withPrefabValues(
                        DomainResource.class, (DomainResource) new NamingSystem().setId("red"), (DomainResource)
                                new NamingSystem().setId("blue"))
                .withPrefabValues(Resource.class, new NamingSystem().setId("red"), new NamingSystem().setId("blue"))
                .withPrefabValues(
                        ValueSet.class, (ValueSet) new ValueSet().setId("red"), (ValueSet) new ValueSet().setId("blue"))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }
}
