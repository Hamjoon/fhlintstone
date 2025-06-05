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
import org.hl7.fhir.r4b.model.DataType;
import org.hl7.fhir.r4b.model.Element;
import org.hl7.fhir.r4b.model.PrimitiveType;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.jupiter.api.Test;

class PrimitiveTypeAccessorR4BTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(PrimitiveTypeAccessorR4B.class)
                .withRedefinedSuperclass()
                .withRedefinedSubclass(UriTypeAccessorR4B.class)
                .withPrefabValues(Element.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(DataType.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(PrimitiveType.class, new StringType("red"), new StringType("blue"))
                .verify();
    }
}
