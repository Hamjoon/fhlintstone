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
package org.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.Property;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.jupiter.api.Test;

class PropertyAccessorR4BTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(PropertyAccessorR4B.class)
                .withRedefinedSuperclass()
                .withPrefabValues(
                        Property.class,
                        new Property("red", "red", "red", 0, 2, new StringType("red")),
                        new Property("blue", "blue", "blue", 0, 4, new StringType("blue")))
                .verify();
    }

    @Test
    void test_GetValues() {
        final var value1 = mock(Base.class, "value 1");
        final var value2 = mock(Base.class, "value 2");
        final var value3 = mock(Base.class, "value 3");

        final var property = mock(Property.class);
        when(property.getValues()).thenReturn(List.of(value1, value2, value3));

        final var valueAccessor1 = mock(IBaseAccessor.class, "accessor 1");
        final var valueAccessor2 = mock(IBaseAccessor.class, "accessor 2");
        final var valueAccessor3 = mock(IBaseAccessor.class, "accessor 3");
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value1, IBaseAccessor.class)).thenReturn(valueAccessor1);
        when(cache.getAccessor(value2, IBaseAccessor.class)).thenReturn(valueAccessor2);
        when(cache.getAccessor(value3, IBaseAccessor.class)).thenReturn(valueAccessor3);

        final var accessor = new PropertyAccessorR4B(cache, property);
        assertThat(accessor.getValues()).contains(valueAccessor1, valueAccessor2, valueAccessor3);
    }
}
