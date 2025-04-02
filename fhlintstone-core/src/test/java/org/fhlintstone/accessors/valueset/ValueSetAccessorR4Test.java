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
package org.fhlintstone.accessors.valueset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.palantir.javapoet.ClassName;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class ValueSetAccessorR4Test {

    @Mock
    private ValueSet valueSet;

    MockitoSession mockito;

    @BeforeEach
    public void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.STRICT_STUBS)
                .startMocking();
    }

    @AfterEach
    public void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ValueSetAccessorR4.class)
                .withIgnoredFields("logger", "composeSupplier")
                .withPrefabValues(
                        ValueSet.class, mock(ValueSet.class, "ValueSet 1"), mock(ValueSet.class, "ValueSet 2"))
                .verify();
    }

    @Test
    void test_GetValueSetName() {
        when(this.valueSet.hasName()).thenReturn(true);
        when(this.valueSet.getName()).thenReturn("SomeValueSet");
        final IValueSetAccessor accessor = new ValueSetAccessorR4(this.valueSet);
        assertEquals("SomeValueSet", accessor.getName().orElseThrow());
    }

    @Test
    void test_GetValueSetUrl() {
        when(this.valueSet.hasUrl()).thenReturn(true);
        when(this.valueSet.getUrl()).thenReturn("http://foo.bar/baz");
        final IValueSetAccessor accessor = new ValueSetAccessorR4(this.valueSet);
        assertEquals("http://foo.bar/baz", accessor.getUrl().orElseThrow());
    }

    @Test
    void test_GetValueSetDescription_WithDescriptionPresent() {
        when(this.valueSet.hasDescription()).thenReturn(true);
        when(this.valueSet.getDescription()).thenReturn("Lorem ipsum dolor");
        final IValueSetAccessor accessor = new ValueSetAccessorR4(this.valueSet);
        final var desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("Lorem ipsum dolor", desc.get());
    }

    @Test
    void test_GetValueSetDescription_WithDescriptionAbsent() {
        when(this.valueSet.hasDescription()).thenReturn(false);
        final IValueSetAccessor accessor = new ValueSetAccessorR4(this.valueSet);
        final var desc = accessor.getDescription();
        assertFalse(desc.isPresent());
    }

    @Test
    void test_GetCodingType() {
        final IValueSetAccessor accessor = new ValueSetAccessorR4(this.valueSet);
        assertEquals(ClassName.get(Coding.class), accessor.getCodingType());
    }
}
