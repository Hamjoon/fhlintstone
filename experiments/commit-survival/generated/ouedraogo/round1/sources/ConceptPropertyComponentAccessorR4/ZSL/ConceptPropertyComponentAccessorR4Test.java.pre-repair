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

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR4}.
 *
 * <p>Note: {@link IAccessorCache} has no public implementation inside the tested API surface,
 * therefore a test double is used for the cache (and for the accessor returned by the cache).
 * All behaviour of the class under test itself is exercised with real
 * {@link ConceptPropertyComponent} objects.</p>
 */
public class ConceptPropertyComponentAccessorR4Test {

    private static final String CODE = "urn:test:property-code";
    private static final String OTHER_CODE = "urn:test:other-property-code";

    private IAccessorCache cache;
    private ConceptPropertyComponent property;
    private ConceptPropertyComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        property = new ConceptPropertyComponent();
        accessor = new ConceptPropertyComponentAccessorR4(cache, property);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesWrapperForGivenProperty() {
        assertNotNull(accessor);
        assertThat(accessor, notNullValue());
    }

    @Test
    public void accessorImplementsExpectedInterfaces() {
        assertThat(accessor, instanceOf(IConceptPropertyComponentAccessor.class));
        assertThat(accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));
        assertThat(accessor, instanceOf(Accessor.class));
        assertThat(accessor, instanceOf(BackboneElementAccessorR4.class));
        assertThat(accessor, instanceOf(ElementAccessorR4.class));
        assertThat(accessor, instanceOf(BaseAccessorR4.class));
    }

    @Test
    public void accessorIsUsableThroughItsInterface() {
        IConceptPropertyComponentAccessor underTest = accessor;
        property.setCode(CODE);

        assertThat(underTest.getCode(), equalTo(Optional.of(CODE)));
        assertFalse(underTest.getValue().isPresent());
    }

    @Test
    public void accessorIsReflexivelyEqualAndHasStableHashCode() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void twoAccessorsWrappingTheSamePropertyReportTheSameState() {
        ConceptPropertyComponentAccessorR4 second = new ConceptPropertyComponentAccessorR4(cache, property);
        property.setCode(CODE);

        assertThat(second.getCode(), equalTo(accessor.getCode()));
        assertThat(second.getValue().isPresent(), equalTo(accessor.getValue().isPresent()));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void getCodeIsEmptyWhenNoCodeIsSet() {
        Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertFalse(code.isPresent());
        assertThat(code, equalTo(Optional.<String>empty()));
        assertNull(code.orElse(null));
    }

    @Test
    public void getCodeReturnsCodeWhenCodeIsSet() {
        property.setCode(CODE);

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertThat(code, equalTo(Optional.of(CODE)));
        assertEquals(CODE, code.get());
    }

    @Test
    public void getCodeReflectsChangesOfTheWrappedProperty() {
        property.setCode(CODE);
        assertThat(accessor.getCode(), equalTo(Optional.of(CODE)));

        property.setCode(OTHER_CODE);
        assertThat(accessor.getCode(), equalTo(Optional.of(OTHER_CODE)));
    }

    @Test
    public void getCodeRepeatedCallsReturnConsistentResults() {
        property.setCode(CODE);

        Optional<String> first = accessor.getCode();
        Optional<String> second = accessor.getCode();

        assertThat(first, equalTo(second));
        assertThat(first, not(sameInstance(second)));
    }

    @Test
    public void getCodeNeverQueriesTheCache() {
        property.setCode(CODE);

        accessor.getCode();

        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void getValueIsEmptyWhenNoValueIsSet() {
        Optional<ITypeAccessor> value = accessor.getValue();

        assertNotNull(value);
        assertFalse(value.isPresent());
        assertThat(value, equalTo(Optional.<ITypeAccessor>empty()));
        assertNull(value.orElse(null));
    }

    @Test
    public void getValueIsEmptyEvenWhenACodeIsSet() {
        property.setCode(CODE);

        assertFalse(accessor.getValue().isPresent());
        assertThat(accessor.getValue(), equalTo(Optional.<ITypeAccessor>empty()));
    }

    @Test
    public void getValueNeverQueriesTheCacheWhenNoValueIsSet() {
        accessor.getValue();

        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void getValueReturnsAccessorFromCacheWhenValueIsPresent() {
        ConceptPropertyComponent valued = propertyWithValue();
        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class))).thenReturn(expected);

        ConceptPropertyComponentAccessorR4 underTest = new ConceptPropertyComponentAccessorR4(cache, valued);

        Optional<ITypeAccessor> value = underTest.getValue();

        assertTrue(value.isPresent());
        assertSame(expected, value.get());
        assertThat(value, equalTo(Optional.of(expected)));
    }

    @Test
    public void getValueDelegatesToCacheWithTheUnderlyingValueAndAccessorType() {
        ConceptPropertyComponent valued = propertyWithValue();
        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class))).thenReturn(expected);

        ConceptPropertyComponentAccessorR4 underTest = new ConceptPropertyComponentAccessorR4(cache, valued);
        underTest.getValue();

        Mockito.verify(valued).hasValue();
        Mockito.verify(valued).getValue();
        Mockito.verify(cache).getAccessor(Mockito.notNull(), Mockito.eq(ITypeAccessor.class));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void getValueIsIndependentFromAnExistingCode() {
        ConceptPropertyComponent valued = propertyWithValue();
        Mockito.when(valued.hasCode()).thenReturn(true);
        Mockito.when(valued.getCode()).thenReturn(CODE);
        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class))).thenReturn(expected);

        ConceptPropertyComponentAccessorR4 underTest = new ConceptPropertyComponentAccessorR4(cache, valued);

        assertThat(underTest.getCode(), equalTo(Optional.of(CODE)));
        assertThat(underTest.getValue(), equalTo(Optional.of(expected)));
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Creates a property reporting that it has a value set. The concrete value type is not part of
     * the tested API, hence a deep stubbed property is used so that {@code getValue()} yields a
     * non-null model object without knowing its static type.
     */
    private ConceptPropertyComponent propertyWithValue() {
        ConceptPropertyComponent valued = Mockito.mock(ConceptPropertyComponent.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(valued.hasValue()).thenReturn(true);
        Mockito.when(valued.hasCode()).thenReturn(false);
        // make sure the deep stubbed value is materialised
        assertNotNull(valued.getValue());
        return valued;
    }
}
