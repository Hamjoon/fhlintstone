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
package org.fhlintstone.accessors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.List;
import java.util.stream.Stream;
import org.fhlintstone.accessors.model.IBaseAccessor;
import org.fhlintstone.accessors.model.IDomainResourceAccessor;
import org.fhlintstone.accessors.model.IElementAccessor;
import org.fhlintstone.accessors.model.IMetadataResourceAccessor;
import org.fhlintstone.accessors.model.IPropertyAccessor;
import org.fhlintstone.accessors.model.IResourceAccessor;
import org.hl7.fhir.r5.model.Address;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.Questionnaire;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.utilities.FhirPublication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class AccessorCacheR5Test {

    @Test
    void test_UnsupportedObjectType() {
        final var cache = new AccessorCacheR5();
        final var object = Integer.valueOf(42);
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cache.getAccessor(object));
        assertThatExceptionOfType(UnsupportedTypeException.class)
                .isThrownBy(() -> cache.getAccessor(object, IBaseAccessor.class));
    }

    @ParameterizedTest
    @MethodSource("wrappableTypeProvider")
    void test_GetAccessorObject(
            Class<? extends IAccessor> accessorType, Object object, Class<? extends IAccessor> differentType) {
        final var cache = new AccessorCacheR5();
        final var accessor1 = cache.getAccessor(object);
        final var accessor2 = cache.getAccessor(object);
        assertThat(accessor2).isSameAs(accessor1);
        assertThat(accessor1).isInstanceOf(accessorType);
        final var accessor3 = cache.getAccessor(object, accessorType);
        assertThat(accessor3).isSameAs(accessor1);
        assertThatExceptionOfType(InvalidTypeException.class)
                .isThrownBy(() -> cache.getAccessor(object, differentType));
    }

    private static Stream<Arguments> wrappableTypeProvider() {
        return Stream.of(
                arguments(
                        IPropertyAccessor.class,
                        new Property("red", "red", "red", 0, 2, new StringType("red")),
                        IBaseAccessor.class),
                arguments(IMetadataResourceAccessor.class, new Questionnaire(), IPropertyAccessor.class),
                arguments(IDomainResourceAccessor.class, new Patient(), IPropertyAccessor.class),
                arguments(IResourceAccessor.class, new Bundle(), IPropertyAccessor.class),
                arguments(IElementAccessor.class, new Address(), IPropertyAccessor.class),
                arguments(IBaseAccessor.class, new MyBase(), IPropertyAccessor.class));
    }

    static class MyBase extends Base {

        @Override
        public String fhirType() {
            // not required for this test
            return null;
        }

        @Override
        protected void listChildren(List<Property> result) {
            // not required for this test
        }

        @Override
        public String getIdBase() {
            // not required for this test
            return null;
        }

        @Override
        public void setIdBase(String value) {
            // not required for this test
        }

        @Override
        public Base copy() {
            // not required for this test
            return null;
        }

        @Override
        public FhirPublication getFHIRPublicationVersion() {
            // not required for this test
            return null;
        }
    }
}
