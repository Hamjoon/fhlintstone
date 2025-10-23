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
package de.fhlintstone.packages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class FhirResourceTypeTest {

    @Test
    void test_FromString_WithValidType() {
        assertEquals(FhirResourceType.VALUE_SET, FhirResourceType.fromString("ValueSet"));
    }

    @Test
    void test_FromString_WithInvalidType() {
        assertThrows(IllegalArgumentException.class, () -> {
            FhirResourceType.fromString("FooBar");
        });
    }

    @Test
    void test_FromResource_WithValidType() {
        final var resource = mock(IBaseResource.class);
        when(resource.fhirType()).thenReturn("StructureDefinition");
        assertEquals(FhirResourceType.STRUCTURE_DEFINITION, FhirResourceType.fromResource(resource));
    }

    @Test
    void test_FromResource_WithInalidType() {
        final var resource = mock(IBaseResource.class);
        when(resource.fhirType()).thenReturn("BooFar");
        assertThrows(IllegalArgumentException.class, () -> {
            FhirResourceType.fromResource(resource);
        });
    }

    @Test
    void test_FromResource_WithNoType() {
        final var resource = mock(IBaseResource.class);
        when(resource.fhirType()).thenReturn("");
        assertThrows(IllegalArgumentException.class, () -> {
            FhirResourceType.fromResource(resource);
        });
    }

    @Test
    void test_ToString() {
        assertEquals("CodeSystem", FhirResourceType.CODE_SYSTEM.toString());
    }
}
