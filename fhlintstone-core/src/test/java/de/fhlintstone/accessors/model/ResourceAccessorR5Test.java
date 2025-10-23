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
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.Resource;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class ResourceAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ResourceAccessorR5.class)
                .withRedefinedSuperclass()
                .withRedefinedSubclass(DomainResourceAccessorR5.class)
                .withPrefabValues(Base.class, new Bundle().setId("red"), new Bundle().setId("blue"))
                .withPrefabValues(Resource.class, new Bundle().setId("red"), new Bundle().setId("blue"))
                .verify();
    }

    @Test
    void test_GetId_WithoutValue() {
        final var wrapped = mock(Resource.class);
        when(wrapped.hasId()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ResourceAccessorR5(cache, wrapped);
        assertThat(accessor.getId()).isEmpty();
    }

    @Test
    void test_GetId_WithValue() {
        final var wrapped = mock(Resource.class);
        when(wrapped.hasId()).thenReturn(true);
        when(wrapped.getId()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ResourceAccessorR5(cache, wrapped);
        assertThat(accessor.getId()).contains("Lorem ipsum");
    }
}
