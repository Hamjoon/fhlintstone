/*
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
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ValueSetAccessorR4B}.
 *
 * <p>All FHIR model objects used here are real instances built through their public
 * constructors/setters. Only the collaborator {@link IAccessorCache} - for which no concrete
 * implementation is part of the accessible API surface - is replaced by a test double.</p>
 */
public class ValueSetAccessorR4BTest {

    private static final String NAME = "urn:fhlintstone:test:local-name";
    private static final String URL = "http://terminology.fhlintstone.example.org/ValueSet/test-value-set";
    private static final String DESCRIPTION =
            "Test value set with special characters: ä, ö, ü, <tag>, &amp;, \"quotes\" and \\backslash";

    private IAccessorCache cache;
    private ValueSet valueSet;
    private ValueSetAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        valueSet = new ValueSet();
        accessor = new ValueSetAccessorR4B(cache, valueSet);
    }

    // ------------------------------------------------------------------
    // Construction / wiring
    // ------------------------------------------------------------------

    @Test
    public void testConstructorProducesValueSetAccessorInExpectedHierarchy() {
        assertNotNull(accessor);
        assertThat("accessor must expose the value set contract",
                accessor, org.hamcrest.Matchers.instanceOf(IValueSetAccessor.class));
        assertThat(accessor, org.hamcrest.Matchers.instanceOf(CanonicalResourceAccessorR4B.class));
        assertThat(accessor, org.hamcrest.Matchers.instanceOf(DomainResourceAccessorR4B.class));
        assertThat(accessor, org.hamcrest.Matchers.instanceOf(ResourceAccessorR4B.class));
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsWrappedNameWhenPresent() {
        valueSet.setName(NAME);

        Optional<String> result = accessor.getName();

        assertTrue("a set name must be reported", result.isPresent());
        assertThat(result, equalTo(Optional.of(NAME)));
        assertThat("the wrapped value must be passed through unchanged", result.get(), equalTo(NAME));
    }

    @Test
    public void testGetNameReturnsEmptyOptionalWhenNameIsNotSet() {
        Optional<String> result = accessor.getName();

        assertFalse(result.isPresent());
        assertThat(result, equalTo(Optional.empty()));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetNameWithExplicitlyEmptyStringStaysVisible() {
        valueSet.setName("");

        Optional<String> result = accessor.getName();

        assertTrue("hasName() is element presence, therefore an empty string is still a name",
                result.isPresent());
        assertThat(result.get(), equalTo(valueSet.getName()));
    }

    @Test
    public void testGetNameIsIdempotent() {
        valueSet.setName(NAME);

        assertThat(accessor.getName(), equalTo(accessor.getName()));
        assertThat(accessor.getName(), equalTo(Optional.of(NAME)));
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsWrappedUrlWhenPresent() {
        valueSet.setUrl(URL);

        Optional<String> result = accessor.getUrl();

        assertTrue(result.isPresent());
        assertThat(result, equalTo(Optional.of(URL)));
    }

    @Test
    public void testGetUrlReturnsEmptyOptionalWhenUrlIsNotSet() {
        assertFalse(accessor.getUrl().isPresent());
        assertThat(accessor.getUrl(), equalTo(Optional.empty()));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetUrlWithWhitespaceOnlyValueIsStillReported() {
        valueSet.setUrl("   ");

        Optional<String> result = accessor.getUrl();

        assertTrue(result.isPresent());
        assertThat(result.get(), equalTo("   "));
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsWrappedDescriptionWhenPresent() {
        valueSet.setDescription(DESCRIPTION);

        Optional<String> result = accessor.getDescription();

        assertTrue(result.isPresent());
        assertThat(result.get(), equalTo(DESCRIPTION));
    }

    @Test
    public void testGetDescriptionReturnsEmptyOptionalWhenDescriptionIsNotSet() {
        assertFalse(accessor.getDescription().isPresent());
        assertThat(accessor.getDescription(), equalTo(Optional.empty()));
    }

    @Test
    public void testGetDescriptionWithEmptyStringStaysVisible() {
        valueSet.setDescription("");

        Optional<String> result = accessor.getDescription();

        assertTrue(result.isPresent());
        assertThat(result.get(), equalTo(valueSet.getDescription()));
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void testGetComposeReturnsEmptyOptionalWhenComposeIsNotSet() {
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertFalse(result.isPresent());
        assertThat(result, equalTo(Optional.empty()));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetComposeDelegatesExactWrappedComposeToCache() {
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        valueSet.setCompose(compose);
        IValueSetComposeComponentAccessor expected =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(compose, IValueSetComposeComponentAccessor.class))
                .thenReturn(expected);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertTrue(result.isPresent());
        assertThat(result.get(), sameInstance(expected));
        Mockito.verify(cache).getAccessor(compose, IValueSetComposeComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetComposeIsRepeatable() {
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        valueSet.setCompose(compose);
        IValueSetComposeComponentAccessor expected =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(cache.getAccessor(compose, IValueSetComposeComponentAccessor.class))
                .thenReturn(expected);

        Optional<IValueSetComposeComponentAccessor> first = accessor.getCompose();
        Optional<IValueSetComposeComponentAccessor> second = accessor.getCompose();

        assertThat(first, equalTo(second));
        assertThat(second.get(), sameInstance(expected));
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }

    @Test
    public void testGetComposeFailsFastWhenCacheCannotSupplyAnAccessor() {
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        valueSet.setCompose(compose);
        Mockito.when(cache.getAccessor(compose, IValueSetComposeComponentAccessor.class))
                .thenReturn(null);

        try {
            accessor.getCompose();
            fail("Optional.of(null) must raise a NullPointerException");
        } catch (NullPointerException expected) {
            // documented fail-fast behaviour of the wrapper
        }
    }

    // ------------------------------------------------------------------
    // Cross-cutting edge cases / contracts
    // ------------------------------------------------------------------

    @Test
    public void testAllOptionalAccessorsAreEmptyForAFreshValueSet() {
        assertThat(accessor.getName(), equalTo(Optional.empty()));
        assertThat(accessor.getUrl(), equalTo(Optional.empty()));
        assertThat(accessor.getDescription(), equalTo(Optional.empty()));
        assertThat(accessor.getCompose(), equalTo(Optional.empty()));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testAccessorIsALiveViewOnTheWrappedValueSet() {
        assertThat(accessor.getName(), equalTo(Optional.empty()));

        valueSet.setName(NAME);
        valueSet.setUrl(URL);
        valueSet.setDescription(DESCRIPTION);

        assertThat(accessor.getName(), equalTo(Optional.of(NAME)));
        assertThat(accessor.getUrl(), equalTo(Optional.of(URL)));
        assertThat(accessor.getDescription(), equalTo(Optional.of(DESCRIPTION)));

        valueSet.setName("replaced");
        assertThat(accessor.getName(), equalTo(Optional.of("replaced")));
    }

    @Test
    public void testEqualsHashCodeContractOfGeneratedImplementation() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "not-an-accessor");
        assertThat(accessor, not(equalTo(new ValueSetAccessorR4B(cache, new ValueSet()))));
    }

    @Test
    public void testToStringIsAvailableWithoutTouchingTheCache() {
        valueSet.setName(NAME);
        valueSet.setUrl(URL);

        assertNotNull(accessor.toString());
        Mockito.verifyNoMoreInteractions(cache);
    }
}
