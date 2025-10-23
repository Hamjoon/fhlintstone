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
import java.util.List;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.Property;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class BaseAccessorR4BTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(BaseAccessorR4B.class)
                .withRedefinedSuperclass()
                .withRedefinedSubclass(ElementAccessorR4B.class)
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @Test
    void test_Id_WithValue() {
        final var base = mock(Base.class);
        when(base.getIdBase()).thenReturn("foo");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new BaseAccessorR4B(cache, base);
        assertThat(accessor.getId()).contains("foo");
    }

    @Test
    void test_Id_WithoutValue() {
        final var base = mock(Base.class);
        when(base.getIdBase()).thenReturn(null);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new BaseAccessorR4B(cache, base);
        assertThat(accessor.getId()).isEmpty();
    }

    @Test
    void test_FhirType_WithValue() {
        final var base = mock(Base.class);
        when(base.fhirType()).thenReturn("foo");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new BaseAccessorR4B(cache, base);
        assertThat(accessor.getFhirType()).contains("foo");
    }

    @Test
    void test_FhirType_WithoutValue() {
        final var base = mock(Base.class);
        when(base.fhirType()).thenReturn(null);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new BaseAccessorR4B(cache, base);
        assertThat(accessor.getFhirType()).isEmpty();
    }

    @Test
    void test_Children() {
        final var property1 = mock(Property.class, "property 1");
        final var property2 = mock(Property.class, "property 2");
        final var property3 = mock(Property.class, "property 3");

        final var base = mock(Base.class);
        when(base.children()).thenReturn(List.of(property1, property2, property3));

        final var propertyAccessor1 = mock(IPropertyAccessor.class, "accessor 1");
        final var propertyAccessor2 = mock(IPropertyAccessor.class, "accessor 2");
        final var propertyAccessor3 = mock(IPropertyAccessor.class, "accessor 3");
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(property1, IPropertyAccessor.class)).thenReturn(propertyAccessor1);
        when(cache.getAccessor(property2, IPropertyAccessor.class)).thenReturn(propertyAccessor2);
        when(cache.getAccessor(property3, IPropertyAccessor.class)).thenReturn(propertyAccessor3);

        final var accessor = new BaseAccessorR4B(cache, base);
        assertThat(accessor.children()).contains(propertyAccessor1, propertyAccessor2, propertyAccessor3);
    }

    @Test
    void test_getChildByName() {
        final var name = "foobar";
        final var property = mock(Property.class);
        final var base = mock(Base.class);
        when(base.getChildByName(name)).thenReturn(property);

        final var propertyAccessor = mock(IPropertyAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(property, IPropertyAccessor.class)).thenReturn(propertyAccessor);

        final var accessor = new BaseAccessorR4B(cache, base);
        assertThat(accessor.getChildByName(name)).contains(propertyAccessor);
        assertThat(accessor.getChildByName("boofar")).isEmpty();
    }
}
