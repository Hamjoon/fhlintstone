/*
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
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR4}.
 *
 * <p>All objects owned by the class under test ({@link ConceptPropertyComponent} and its
 * {@link Type} value) are constructed as real HAPI R4 instances. Only the collaborator
 * {@link IAccessorCache} - for which the public API exposes no concrete implementation - is
 * instantiated with Mockito.</p>
 */
public class ConceptPropertyComponentAccessorR4Test {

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
    // Constructor: ConceptPropertyComponentAccessorR4(IAccessorCache, ConceptPropertyComponent)
    // ------------------------------------------------------------------

    /**
     * Basic use case: the constructor wraps the given component and the wrapper is immediately
     * usable through its own contract.
     */
    @Test
    public void testConstructorWrapsGivenComponent() {
        ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode("wrapped-code");

        ConceptPropertyComponentAccessorR4 underTest =
                new ConceptPropertyComponentAccessorR4(cache, component);

        assertNotNull(underTest);
        assertTrue("accessor must implement its own interface",
                underTest instanceof IConceptPropertyComponentAccessor);
        assertTrue("accessor must extend the R4 backbone element accessor",
                underTest instanceof BackboneElementAccessorR4);
        assertEquals(Optional.of("wrapped-code"), underTest.getCode());
    }

    /**
     * Boundary case: a completely empty component is accepted without any exception.
     */
    @Test
    public void testConstructorAcceptsCompletelyEmptyComponent() {
        ConceptPropertyComponent empty = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR4 underTest =
                new ConceptPropertyComponentAccessorR4(cache, empty);

        assertFalse("precondition: component carries no code", empty.hasCode());
        assertFalse("precondition: component carries no value", empty.hasValue());

        assertNotNull(underTest);
        assertEquals(Optional.empty(), underTest.getCode());
        assertEquals(Optional.empty(), underTest.getValue());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    /**
     * Basic use case: a present code is reported as a present {@link Optional}.
     */
    @Test
    public void testGetCodeReturnsPresentOptionalWhenCodeIsSet() {
        property.setCode("value-set-code");

        Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals("value-set-code", code.get());
    }

    /**
     * Boundary case: no code set yields {@link Optional#empty()} instead of {@code null}
     * or an exception.
     */
    @Test
    public void testGetCodeReturnsEmptyOptionalWhenNoCodeIsSet() {
        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
        assertThat(code, Matchers.is(Optional.<String>empty()));
    }

    /**
     * The accessor wraps rather than snapshots: changes applied to the wrapped component
     * afterwards are visible.
     */
    @Test
    public void testGetCodeReflectsLaterChangesOfTheWrappedComponent() {
        assertThat(accessor.getCode(), Matchers.is(Optional.<String>empty()));

        property.setCode("assigned-after-construction");

        assertThat(accessor.getCode(), Matchers.is(Optional.of("assigned-after-construction")));
    }

    /**
     * Reading the code must not involve the accessor cache at all.
     */
    @Test
    public void testGetCodeNeverConsultsTheAccessorCache() {
        property.setCode("no-cache-required");

        assertEquals(Optional.of("no-cache-required"), accessor.getCode());
        assertEquals(Optional.of("no-cache-required"), accessor.getCode());

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    /**
     * Boundary case: no value set yields {@link Optional#empty()} and the cache is untouched.
     */
    @Test
    public void testGetValueReturnsEmptyOptionalWhenNoValueIsSet() {
        Optional<ITypeAccessor> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertFalse(value.isPresent());
        assertEquals(Optional.empty(), value);

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    /**
     * Basic use case: a present value is resolved through the cache and passed on verbatim
     * (exact instance + {@link ITypeAccessor} as requested type).
     */
    @Test
    public void testGetValueDelegatesToCacheWhenValueIsSet() {
        Type value = new StringType("example-value");
        property.setValue(value);

        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(expected);

        Optional<ITypeAccessor> actual = accessor.getValue();

        assertNotNull(actual);
        assertTrue(actual.isPresent());
        assertSame("the accessor from the cache must be returned unchanged",
                expected, actual.get());

        Mockito.verify(cache).getAccessor(Mockito.same(value), Mockito.eq(ITypeAccessor.class));
    }

    /**
     * Late binding: a value added after construction is picked up on the next call.
     */
    @Test
    public void testGetValuePicksUpValueAssignedAfterConstruction() {
        assertThat(accessor.getValue(), Matchers.is(Optional.<ITypeAccessor>empty()));

        Type value = new StringType("late-bound");
        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(expected);
        property.setValue(value);

        assertThat(accessor.getValue(), Matchers.is(Optional.of(expected)));
    }

    /**
     * Error scenario: the cache cannot provide an accessor for the wrapped value.
     * {@code Optional.of(...)} rejects {@code null}, so the current implementation propagates
     * a {@link NullPointerException}; this test pins that behaviour down.
     */
    @Test(expected = NullPointerException.class)
    public void testGetValuePropagatesMissingCacheEntryAsNullPointerException() {
        property.setValue(new StringType("type-without-known-accessor"));
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(null);

        accessor.getValue();
    }

    // ------------------------------------------------------------------
    // Cross cutting behaviour
    // ------------------------------------------------------------------

    /**
     * Repeated invocations are stable and side effect free.
     */
    @Test
    public void testRepeatedCallsReturnConsistentResults() {
        property.setCode("stable-code");
        Type value = new StringType("stable-value");
        property.setValue(value);

        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(expected);

        assertEquals(Optional.of("stable-code"), accessor.getCode());
        assertEquals(Optional.of("stable-code"), accessor.getCode());
        assertEquals(Optional.of(expected), accessor.getValue());
        assertEquals(Optional.of(expected), accessor.getValue());
    }

    /**
     * Two wrappers over two components stay independent.
     */
    @Test
    public void testSeparateAccessorsWrapIndependentComponents() {
        ConceptPropertyComponent other = new ConceptPropertyComponent();
        other.setCode("second-component");

        ConceptPropertyComponentAccessorR4 second =
                new ConceptPropertyComponentAccessorR4(cache, other);

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.of("second-component"), second.getCode());
        assertEquals(Optional.empty(), second.getValue());
    }

    /**
     * The wrapper still offers its full inherited surface (contract compatibility).
     */
    @Test
    public void testInheritedApiIsExposedThroughTheWrapper() {
        ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode("inherited-check");
        ConceptPropertyComponentAccessorR4 underTest =
                new ConceptPropertyComponentAccessorR4(cache, component);

        IBaseAccessor asBase = underTest;
        IElementAccessor asElement = underTest;
        IBackboneElementAccessor asBackbone = underTest;
        IConceptPropertyComponentAccessor asContract = underTest;

        assertNotNull(asBase);
        assertNotNull(asElement);
        assertNotNull(asBackbone);
        assertNotNull(asContract);

        assertEquals(Optional.of("inherited-check"), asContract.getCode());
        assertEquals(Optional.empty(), asContract.getValue());
        assertNotNull(underTest.toString());
    }
}
