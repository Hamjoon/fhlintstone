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
package de.fhlintstone.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.uhn.fhir.context.FhirVersionEnum;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class ContextProviderTest {

    @Test
    void test_ChangeVersionBeforeContextInstantiation() {
        final var provider = new ContextProvider();
        assertTrue(provider.getFhirVersion().isEmpty());
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().orElseThrow());
        provider.setFhirVersion(FhirVersionEnum.R5);
        assertEquals(FhirVersionEnum.R5, provider.getFhirVersion().orElseThrow());
    }

    @Test
    void test_PreventVersionChangeAfterContextInstantiation() {
        final var provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        final var parser = provider.newJsonParser();
        assertNotNull(parser);
        assertThrows(IllegalStateException.class, () -> {
            provider.setFhirVersion(FhirVersionEnum.R4B);
        });
    }

    @Test
    void test_PreventContextInstantiationWithoutVersion() {
        final var provider = new ContextProvider();
        assertThrows(IllegalStateException.class, provider::newJsonParser);
    }
}
