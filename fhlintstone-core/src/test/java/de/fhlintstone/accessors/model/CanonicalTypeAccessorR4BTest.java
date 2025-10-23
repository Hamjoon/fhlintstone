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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.fhlintstone.accessors.IAccessorCache;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.DataType;
import org.hl7.fhir.r4b.model.Element;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.UriType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class CanonicalTypeAccessorR4BTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(CanonicalTypeAccessorR4B.class)
                .withRedefinedSuperclass()
                .withPrefabValues(Element.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(DataType.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(UriType.class, new UriType("red"), new UriType("blue"))
                .withPrefabValues(CanonicalType.class, new CanonicalType("red"), new CanonicalType("blue"))
                .verify();
    }

    @Test
    void test_GetValue_WithoutValue() {
        final var wrapped = mock(CanonicalType.class);
        when(wrapped.hasValue()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CanonicalTypeAccessorR4B(cache, wrapped);
        assertThat(accessor.getValue()).isEmpty();
    }

    @Test
    void test_GetValue_WithValue() {
        final var wrapped = mock(CanonicalType.class);
        when(wrapped.hasValue()).thenReturn(true);
        when(wrapped.getValue()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CanonicalTypeAccessorR4B(cache, wrapped);
        assertThat(accessor.getValue()).contains("Lorem ipsum");
    }
}
