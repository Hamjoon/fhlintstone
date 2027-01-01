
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

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link ValueSetAccessorR4B}.
 *
 * <p>The wrapped {@link ValueSet} objects are built as real objects through the
 * HAPI FHIR R4B model constructors/setters. Only the {@link IAccessorCache} - for
 * which no implementation is available in the public API - is replaced by a test
 * double created with Mockito, as the accessor delegates the creation of the
 * compose component accessor to that cache.</p>
 */
public class ValueSetAccessorR4BTest {

    private static final String NAME = "Test ValueSet";
    private static final String URL = "http://example.org/fhir/ValueSet/test-value-set";
    private static final String DESCRIPTION = "A value set which is used for testing purposes.";
    private static final String ID = "test-value-set";

    private IAccessorCache cache;
    private ValueSet valueSet;
    private ValueSetAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.valueSet = new ValueSet();
        this.accessor = new ValueSetAccessorR4B(this.cache, this.valueSet);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessor() {
        assertNotNull(this.accessor);
    }

    @Test
    public void testAccessorImplementsExpectedInterfaces() {
        assertTrue(this.accessor instanceof IValueSetAccessor);
        assertTrue(this.accessor instanceof IValueSetComposeComponentAccessorTestHelper);
    }

    /**
     * Small helper interface used above to keep the assertions readable.
     */
    private interface IValueSetComposeComponentAccessorTestHelper {
    }

    @Test
    public void testAccessorIsCanonicalResourceAccessor() {
        assertTrue(this.accessor instanceof CanonicalResourceAccessorR4B);
        assertTrue(this.accessor instanceof DomainResourceAccessorR4B);
        assertTrue(this.accessor instanceof ResourceAccessorR4B);
        assertTrue(this.accessor instanceof BaseAccessorR4B);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsNameIfPresent() {
        this.valueSet.setName(NAME);

        Optional<String> name = this.accessor.getName();

        assertTrue(name.isPresent());
        assertEquals(NAME, name.get());
        assertThat(name, is(Optional.of(NAME)));
    }

    @Test
    public void testGetNameReturnsEmptyIfNotSet() {
        Optional<String> name = this.accessor.getName();

        assertFalse(name.isPresent());
        assertThat(name, is(Optional.empty()));
        assertEquals(Optional.empty(), name);
    }

    @Test
    public void testGetNameReturnsEmptyStringIfNameSetToEmptyString() {
        this.valueSet.setName("");

        Optional<String> name = this.accessor.getName();

        assertTrue(name.isPresent());
        assertThat(name.get(), is(emptyString()));
        assertThat(name, is(Optional.of("")));
    }

    @Test
    public void testGetNameReflectsMutationOfWrappedValueSet() {
        assertFalse(this.accessor.getName().isPresent());

        this.valueSet.setName(NAME);

        assertThat(this.accessor.getName(), is(Optional.of(NAME)));
    }

    @Test
    public void testGetNameDoesNotUseCache() {
        this.valueSet.setName(NAME);

        assertThat(this.accessor.getName(), is(Optional.of(NAME)));

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsUrlIfPresent() {
        this.valueSet.setUrl(URL);

        Optional<String> url = this.accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals(URL, url.get());
        assertThat(url, is(Optional.of(URL)));
    }

    @Test
    public void testGetUrlReturnsEmptyIfNotSet() {
        Optional<String> url = this.accessor.getUrl();

        assertFalse(url.isPresent());
        assertThat(url, is(Optional.empty()));
    }

    @Test
    public void testGetUrlReturnsEmptyStringIfUrlSetToEmptyString() {
        this.valueSet.setUrl("");

        Optional<String> url = this.accessor.getUrl();

        assertTrue(url.isPresent());
        assertThat(url.get(), is(emptyString()));
    }

    @Test
    public void testGetUrlReflectsMutationOfWrappedValueSet() {
        assertFalse(this.accessor.getUrl().isPresent());

        this.valueSet.setUrl(URL);

        assertThat(this.accessor.getUrl(), is(Optional.of(URL)));
    }

    @Test
    public void testGetUrlDoesNotUseCache() {
        this.valueSet.setUrl(URL);

        assertThat(this.accessor.getUrl(), is(Optional.of(URL)));

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsDescriptionIfPresent() {
        this.valueSet.setDescription(DESCRIPTION);

        Optional<String> description = this.accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals(DESCRIPTION, description.get());
        assertThat(description, is(Optional.of(DESCRIPTION)));
    }

    @Test
    public void testGetDescriptionReturnsEmptyIfNotSet() {
        Optional<String> description = this.accessor.getDescription();

        assertFalse(description.isPresent());
        assertThat(description, is(Optional.empty()));
    }

    @Test
    public void testGetDescriptionReturnsEmptyStringIfDescriptionSetToEmptyString() {
        this.valueSet.setDescription("");

        Optional<String> description = this.accessor.getDescription();

        assertTrue(description.isPresent());
        assertThat(description.get(), is(emptyString()));
    }

    @Test
    public void testGetDescriptionReflectsMutationOfWrappedValueSet() {
        assertFalse(this.accessor.getDescription().isPresent());

        this.valueSet.setDescription(DESCRIPTION);

        assertThat(this.accessor.getDescription(), is(Optional.of(DESCRIPTION)));
    }

    @Test
    public void testGetDescriptionDoesNotUseCache() {
        this.valueSet.setDescription(DESCRIPTION);

        assertThat(this.accessor.getDescription(), is(Optional.of(DESCRIPTION)));

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void testGetComposeReturnsEmptyIfNotSet() {
        Optional<IValueSetComposeComponentAccessor> compose = this.accessor.getCompose();

        assertFalse(compose.isPresent());
        assertThat(compose, is(Optional.empty()));

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetComposeReturnsAccessorFromCacheIfPresent() {
        ValueSet.Compose compose = new ValueSet.Compose();
        this.valueSet.setCompose(compose);
        IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(this.cache.<IValueSetComposeComponentAccessor>getAccessor(
                Mockito.any(ValueSet.Compose.class),
                Mockito.eq(IValueSetComposeComponentAccessor.class))).thenReturn(composeAccessor);

        Optional<IValueSetComposeComponentAccessor> result = this.accessor.getCompose();

        assertTrue(result.isPresent());
        assertSame(composeAccessor, result.get());
        assertThat(result, is(Optional.of(composeAccessor)));
        Mockito.verify(this.cache).getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }

    @Test
    public void testGetComposeReturnsNewOptionalOnEveryCall() {
        ValueSet.Compose compose = new ValueSet.Compose();
        this.valueSet.setCompose(compose);
        IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(this.cache.<IValueSetComposeComponentAccessor>getAccessor(
                Mockito.any(ValueSet.Compose.class),
                Mockito.eq(IValueSetComposeComponentAccessor.class))).thenReturn(composeAccessor);

        Optional<IValueSetComposeComponentAccessor> first = this.accessor.getCompose();
        Optional<IValueSetComposeComponentAccessor> second = this.accessor.getCompose();

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
        assertEquals(first, second);
        assertThat(first, is(second));
    }

    @Test
    public void testGetComposeReflectsMutationOfWrappedValueSet() {
        assertFalse(this.accessor.getCompose().isPresent());

        this.valueSet.setCompose(new ValueSet.Compose());
        IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(this.cache.<IValueSetComposeComponentAccessor>getAccessor(
                Mockito.any(ValueSet.Compose.class),
                Mockito.eq(IValueSetComposeComponentAccessor.class))).thenReturn(composeAccessor);

        Optional<IValueSetComposeComponentAccessor> result = this.accessor.getCompose();

        assertTrue(result.isPresent());
        assertSame(composeAccessor, result.get());
    }

    @Test
    public void testGetComposeDoesNotTouchOtherAccessors() {
        this.valueSet.setName(NAME);
        this.valueSet.setUrl(URL);
        this.valueSet.setDescription(DESCRIPTION);

        assertFalse(this.accessor.getCompose().isPresent());

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    // ------------------------------------------------------------------
    // inherited behaviour (sanity checks on the wrapped resource)
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsIdIfPresent() {
        this.valueSet.setId(ID);

        Optional<String> id = this.accessor.getId();

        assertTrue(id.isPresent());
        assertEquals(ID, id.get());
        assertThat(id, is(Optional.of(ID)));
    }

    @Test
    public void testGetIdReturnsEmptyIfNotSet() {
        Optional<String> id = this.accessor.getId();

        assertFalse(id.isPresent());
        assertThat(id, is(Optional.empty()));
    }

    @Test
    public void testAllAccessorsOnFullyPopulatedValueSet() {
        this.valueSet.setId(ID);
        this.valueSet.setName(NAME);
        this.valueSet.setUrl(URL);
        this.valueSet.setDescription(DESCRIPTION);
        this.valueSet.setCompose(new ValueSet.Compose());
        IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(this.cache.<IValueSetComposeComponentAccessor>getAccessor(
                Mockito.any(ValueSet.Compose.class),
                Mockito.eq(IValueSetComposeComponentAccessor.class))).thenReturn(composeAccessor);

        assertThat(this.accessor.getId(), is(Optional.of(ID)));
        assertThat(this.accessor.getName(), is(Optional.of(NAME)));
        assertThat(this.accessor.getUrl(), is(Optional.of(URL)));
        assertThat(this.accessor.getDescription(), is(Optional.of(DESCRIPTION)));
        assertThat(this.accessor.getCompose(), is(Optional.of(composeAccessor)));
    }

    @Test
    public void testAllAccessorsOnEmptyValueSet() {
        assertThat(this.accessor.getId(), is(Optional.empty()));
        assertThat(this.accessor.getName(), is(Optional.empty()));
        assertThat(this.accessor.getUrl(), is(Optional.empty()));
        assertThat(this.accessor.getDescription(), is(Optional.empty()));
        assertThat(this.accessor.getCompose(), is(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(this.accessor, this.accessor);
    }

    @Test
    public void testEqualsWithSameCacheAndSameValueSet() {
        ValueSetAccessorR4B other = new ValueSetAccessorR4B(this.cache, this.valueSet);

        assertEquals(this.accessor, other);
        assertEquals(other, this.accessor);
        assertEquals(this.accessor.hashCode(), other.hashCode());
    }

    @Test
    public void testNotEqualsWithDifferentValueSet() {
        ValueSet otherValueSet = new ValueSet();
        otherValueSet.setName("Another ValueSet");
        otherValueSet.setUrl("http://example.org/fhir/ValueSet/another");
        ValueSetAccessorR4B other = new ValueSetAccessorR4B(this.cache, otherValueSet);

        assertNotEquals(this.accessor, other);
        assertThat(this.accessor, is(not(other)));
    }

    @Test
    public void testNotEqualsWithNull() {
        assertNotEquals(this.accessor, null);
    }

    @Test
    public void testNotEqualsWithOtherType() {
        assertNotEquals(this.accessor, new Object());
        assertNotEquals(this.accessor, new ValueSet());
    }

    @Test
    public void testHashCodeIsStable() {
        int first = this.accessor.hashCode();
        int second = this.accessor.hashCode();

        assertEquals(first, second);
    }

    @Test
    public void testToStringIsNotNull() {
        assertNotNull(this.accessor.toString());
    }

    @Test
    public void testAccessorHoldsNotNullValueSet() {
        ValueSet vs = new ValueSet();
        ValueSetAccessorR4B local = new ValueSetAccessorR4B(this.cache, vs);

        assertNotNull(local);
        assertThat(local.getName(), is(notNullValue()));
    }
}

Wait - the helper interface assertion above is not meaningful; the corrected file follows.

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

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link ValueSetAccessorR4B}.
 */
public class ValueSetAccessorR4BTest {

    private static final String NAME = "Test ValueSet";
    private static final String URL = "http://example.org/fhir/ValueSet/test-value-set";
    private static final String DESCRIPTION = "A value set which is used for testing purposes.";
    private static final String ID = "test-value-set";

    private IAccessorCache cache;
    private ValueSet valueSet;
    private ValueSetAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.valueSet = new ValueSet();
        this.accessor = new ValueSetAccessorR4B(this.cache, this.valueSet);
    }

    private IValueSetComposeComponentAccessor stubComposeAccessor() {
        IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        Mockito.when(this.cache.<IValueSetComposeComponentAccessor>getAccessor(
                Mockito.any(ValueSet.Compose.class),
                Mockito.eq(IValueSetComposeComponentAccessor.class))).thenReturn(composeAccessor);
        return composeAccessor;
    }

    @Test
    public void testConstructorCreatesAccessor() {
        assertNotNull(this.accessor);
    }

    @Test
    public void testAccessorImplementsExpectedInterfaces() {
        assertTrue(this.accessor instanceof IValueSetAccessor);
        assertTrue(this.accessor instanceof CanonicalResourceAccessorR4B);
        assertTrue(this.accessor instanceof DomainResourceAccessorR4B);
        assertTrue(this.accessor instanceof ResourceAccessorR4B);
        assertTrue(this.accessor instanceof BaseAccessorR4B);
    }

    @Test
    public void testGetNameReturnsNameIfPresent() {
        this.valueSet.setName(NAME);

        Optional<String> name = this.accessor.getName();

        assertTrue(name.isPresent());
        assertEquals(NAME, name.get());
        assertThat(name, is(Optional.of(NAME)));
    }

    @Test
    public void testGetNameReturnsEmptyIfNotSet() {
        Optional<String> name = this.accessor.getName();

        assertFalse(name.isPresent());
        assertThat(name, is(Optional.empty()));
        assertEquals(Optional.empty(), name);
    }

    @Test
    public void testGetNameReturnsEmptyStringIfNameSetToEmptyString() {
        this.valueSet.setName("");

        Optional<String> name = this.accessor.getName();

        assertTrue(name.isPresent());
        assertThat(name.get(), is(emptyString()));
        assertThat(name, is(Optional.of("")));
    }

    @Test
    public void testGetNameReflectsMutationOfWrappedValueSet() {
        assertFalse(this.accessor.getName().isPresent());

        this.valueSet.setName(NAME);

        assertThat(this.accessor.getName(), is(Optional.of(NAME)));
    }

    @Test
    public void testGetNameDoesNotUseCache() {
        this.valueSet.setName(NAME);

        assertThat(this.accessor.getName(), is(Optional.of(NAME)));

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetUrlReturnsUrlIfPresent() {
        this.valueSet.setUrl(URL);

        Optional<String> url = this.accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals(URL, url.get());
        assertThat(url, is(Optional.of(URL)));
    }

    @Test
    public void testGetUrlReturnsEmptyIfNotSet() {
        Optional<String> url = this.accessor.getUrl();

        assertFalse(url.isPresent());
        assertThat(url, is(Optional.empty()));
    }

    @Test
    public void testGetUrlReturnsEmptyStringIfUrlSetToEmptyString() {
        this.valueSet.setUrl("");

        Optional<String> url = this.accessor.getUrl();

        assertTrue(url.isPresent());
        assertThat(url.get(), is(emptyString()));
    }

    @Test
    public void testGetUrlReflectsMutationOfWrappedValueSet() {
        assertFalse(this.accessor.getUrl().isPresent());

        this.valueSet.setUrl(URL);

        assertThat(this.accessor.getUrl(), is(Optional.of(URL)));
    }

    @Test
    public void testGetUrlDoesNotUseCache() {
        this.valueSet.setUrl(URL);

        assertThat(this.accessor.getUrl(), is(Optional.of(URL)));

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetDescriptionReturnsDescriptionIfPresent() {
        this.valueSet.setDescription(DESCRIPTION);

        Optional<String> description = this.accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals(DESCRIPTION, description.get());
        assertThat(description, is(Optional.of(DESCRIPTION)));
    }

    @Test
    public void testGetDescriptionReturnsEmptyIfNotSet() {
        Optional<String> description = this.accessor.getDescription();

        assertFalse(description.isPresent());
        assertThat(description, is(Optional.empty()));
    }

    @Test
    public void testGetDescriptionReturnsEmptyStringIfDescriptionSetToEmptyString() {
        this.valueSet.setDescription("");

        Optional<String> description = this.accessor.getDescription();

        assertTrue(description.isPresent());
        assertThat(description.get(), is(emptyString()));
    }

    @Test
    public void testGetDescriptionReflectsMutationOfWrappedValueSet() {
        assertFalse(this.accessor.getDescription().isPresent());

        this.valueSet.setDescription(DESCRIPTION);

        assertThat(this.accessor.getDescription(), is(Optional.of(DESCRIPTION)));
    }

    @Test
    public void testGetDescriptionDoesNotUseCache() {
        this.valueSet.setDescription(DESCRIPTION);

        assertThat(this.accessor.getDescription(), is(Optional.of(DESCRIPTION)));

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetComposeReturnsEmptyIfNotSet() {
        Optional<IValueSetComposeComponentAccessor> compose = this.accessor.getCompose();

        assertFalse(compose.isPresent());
        assertThat(compose, is(Optional.empty()));

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetComposeReturnsAccessorFromCacheIfPresent() {
        ValueSet.Compose compose = new ValueSet.Compose();
        this.valueSet.setCompose(compose);
        IValueSetComposeComponentAccessor composeAccessor = stubComposeAccessor();

        Optional<IValueSetComposeComponentAccessor> result = this.accessor.getCompose();

        assertTrue(result.isPresent());
        assertSame(composeAccessor, result.get());
        assertThat(result, is(Optional.of(composeAccessor)));
        Mockito.verify(this.cache).getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }

    @Test
    public void testGetComposeReturnsNewOptionalOnEveryCall() {
        ValueSet.Compose compose = new ValueSet.Compose();
        this.valueSet.setCompose(compose);
        IValueSetComposeComponentAccessor composeAccessor = stubComposeAccessor();

        Optional<IValueSetComposeComponentAccessor> first = this.accessor.getCompose();
        Optional<IValueSetComposeComponentAccessor> second = this.accessor.getCompose();

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
        assertEquals(first, second);
        assertThat(first, is(second));
        assertSame(composeAccessor, first.get());
    }

    @Test
    public void testGetComposeReflectsMutationOfWrappedValueSet() {
        assertFalse(this.accessor.getCompose().isPresent());

        this.valueSet.setCompose(new ValueSet.Compose());
        IValueSetComposeComponentAccessor composeAccessor = stubComposeAccessor();

        Optional<IValueSetComposeComponentAccessor> result = this.accessor.getCompose();

        assertTrue(result.isPresent());
        assertSame(composeAccessor, result.get());
    }

    @Test
    public void testGetComposeDoesNotTouchOtherProperties() {
        this.valueSet.setName(NAME);
        this.valueSet.setUrl(URL);
        this.valueSet.setDescription(DESCRIPTION);

        assertFalse(this.accessor.getCompose().isPresent());

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetIdReturnsIdIfPresent() {
        this.valueSet.setId(ID);

        Optional<String> id = this.accessor.getId();

        assertTrue(id.isPresent());
        assertEquals(ID, id.get());
        assertThat(id, is(Optional.of(ID)));
    }

    @Test
    public void testGetIdReturnsEmptyIfNotSet() {
        Optional<String> id = this.accessor.getId();

        assertFalse(id.isPresent());
        assertThat(id, is(Optional.empty()));
    }

    @Test
    public void testAllAccessorsOnFullyPopulatedValueSet() {
        this.valueSet.setId(ID);
        this.valueSet.setName(NAME);
        this.valueSet.setUrl(URL);
        this.valueSet.setDescription(DESCRIPTION);
        this.valueSet.setCompose(new ValueSet.Compose());
        IValueSetComposeComponentAccessor composeAccessor = stubComposeAccessor();

        assertThat(this.accessor.getId(), is(Optional.of(ID)));
        assertThat(this.accessor.getName(), is(Optional.of(NAME)));
        assertThat(this.accessor.getUrl(), is(Optional.of(URL)));
        assertThat(this.accessor.getDescription(), is(Optional.of(DESCRIPTION)));
        assertThat(this.accessor.getCompose(), is(Optional.of(composeAccessor)));
    }

    @Test
    public void testAllAccessorsOnEmptyValueSet() {
        assertThat(this.accessor.getId(), is(Optional.empty()));
        assertThat(this.accessor.getName(), is(Optional.empty()));
        assertThat(this.accessor.getUrl(), is(Optional.empty()));
        assertThat(this.accessor.getDescription(), is(Optional.empty()));
        assertThat(this.accessor.getCompose(), is(Optional.empty()));
    }

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(this.accessor, this.accessor);
    }

    @Test
    public void testEqualsWithSameCacheAndSameValueSet() {
        ValueSetAccessorR4B other = new ValueSetAccessorR4B(this.cache, this.valueSet);

        assertEquals(this.accessor, other);
        assertEquals(other, this.accessor);
        assertEquals(this.accessor.hashCode(), other.hashCode());
    }

    @Test
    public void testNotEqualsWithDifferentValueSet() {
        ValueSet otherValueSet = new ValueSet();
        otherValueSet.setName("Another ValueSet");
        otherValueSet.setUrl("http://example.org/fhir/ValueSet/another");
        ValueSetAccessorR4B other = new ValueSetAccessorR4B(this.cache, otherValueSet);

        assertNotEquals(this.accessor, other);
        assertThat(this.accessor, is(not(other)));
    }

    @Test
    public void testNotEqualsWithNull() {
        assertNotEquals(this.accessor, null);
    }

    @Test
    public void testNotEqualsWithOtherType() {
        assertNotEquals(this.accessor, new Object());
        assertNotEquals(this.accessor, new ValueSet());
    }

    @Test
    public void testHashCodeIsStable() {
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
    }

    @Test
    public void testToStringIsNotNull() {
        assertNotNull(this.accessor.toString());
    }

    @Test
    public void testAccessorHoldsUsableValueSet() {
        ValueSet vs = new ValueSet();
        ValueSetAccessorR4B local = new ValueSetAccessorR4B(this.cache, vs);

        assertNotNull(local);
        assertThat(local.getName(), is(notNullValue()));
        assertThat(local.getName(), is(Optional.empty()));
    }
}
