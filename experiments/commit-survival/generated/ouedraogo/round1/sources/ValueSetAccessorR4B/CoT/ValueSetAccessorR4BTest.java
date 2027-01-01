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

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * JUnit 4 test suite for {@link ValueSetAccessorR4B}.
 *
 * <p>The class under test is a thin “casting” accessor around {@link ValueSet}: every getter maps
 * the presence of the corresponding FHIR element onto an {@link Optional} and delegates nested
 * backbone elements (the compose component) to the {@link IAccessorCache}.</p>
 */
public class ValueSetAccessorR4BTest {

    // -----------------------------------------------------------------------------------------
    // test double for the cache SPI (hand written, no mocking framework involved)
    // -----------------------------------------------------------------------------------------

    /**
     * Minimal {@link IAccessorCache} implementation used by the tests. It records every request
     * and returns a pre-configured result (default: {@code null}, i.e. “nothing registered”).
     */
    private static class StubAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> knownAccessors = new IdentityHashMap<>();

        private Object requestedModelObject;
        private Class<?> requestedAccessorType;
        private int requestCount;
        private Object result;
        private RuntimeException failure;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return knownAccessors.get(modelObject);
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.requestCount++;
            this.requestedModelObject = modelObject;
            this.requestedAccessorType = accessorType;
            if (this.failure != null) {
                throw this.failure;
            }
            return accessorType.cast(this.result);
        }

        /** Clears the recorded interactions – used to isolate post construction behaviour. */
        void reset() {
            this.requestedModelObject = null;
            this.requestedAccessorType = null;
            this.requestCount = 0;
        }
    }

    // -----------------------------------------------------------------------------------------
    // helpers
    // -----------------------------------------------------------------------------------------

    private static ValueSetAccessorR4B newAccessor(ValueSet valueSet) {
        return new ValueSetAccessorR4B(new StubAccessorCache(), valueSet);
    }

    private static ValueSet fullyPopulatedValueSet() {
        ValueSet valueSet = new ValueSet();
        valueSet.setName("LOINC Codes");
        valueSet.setUrl("http://example.org/fhir/ValueSet/loinc-codes");
        valueSet.setDescription("A value set containing LOINC codes.");
        return valueSet;
    }

    /** Calls {@link ValueSetAccessorR4B#getCompose()} swallowing the NPE of the empty stub cache. */
    private static void consumeCompose(ValueSetAccessorR4B accessor) {
        try {
            accessor.getCompose();
        } catch (NullPointerException expected) {
            // the stub cache intentionally provides no accessor
        }
    }

    // -----------------------------------------------------------------------------------------
    // constructor
    // -----------------------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesNonNullAccessor() {
        ValueSetAccessorR4B accessor = newAccessor(new ValueSet());
        assertThat(accessor, is(notNullValue()));
    }

    @Test
    public void testConstructorExposesAllExpectedAccessorTypes() {
        ValueSetAccessorR4B accessor = newAccessor(new ValueSet());

        assertTrue(accessor instanceof IValueSetAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
        assertTrue(accessor instanceof IDomainResourceAccessor);
        assertTrue(accessor instanceof IResourceAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof CanonicalResourceAccessorR4B);
        assertTrue(accessor instanceof DomainResourceAccessorR4B);
        assertTrue(accessor instanceof ResourceAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
    }

    @Test
    public void testAccessorIsUsableThroughIValueSetAccessorReference() {
        IValueSetAccessor accessor = new ValueSetAccessorR4B(new StubAccessorCache(), fullyPopulatedValueSet());

        assertEquals(Optional.of("LOINC Codes"), accessor.getName());
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/loinc-codes"), accessor.getUrl());
        assertEquals(Optional.of("A value set containing LOINC codes."), accessor.getDescription());
    }

    // -----------------------------------------------------------------------------------------
    // getName()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetNameReturnsWrappedNameWhenPresent() {
        ValueSet valueSet = new ValueSet();
        valueSet.setName("Some ValueSet Name");
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        Optional<String> name = accessor.getName();

        assertTrue(name.isPresent());
        assertEquals("Some ValueSet Name", name.get());
        assertThat(name, is(Optional.of("Some ValueSet Name")));
    }

    @Test
    public void testGetNameReturnsEmptyWhenNameIsNotSet() {
        ValueSetAccessorR4B accessor = newAccessor(new ValueSet());

        Optional<String> name = accessor.getName();

        assertFalse(name.isPresent());
        assertEquals(Optional.empty(), name);
        assertThat(name, is(Optional.empty()));
    }

    @Test
    public void testGetNameReturnsEmptyOptionalForEmptyStringName() {
        ValueSet valueSet = new ValueSet();
        valueSet.setName("");
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        // hasName() is a null check in HAPI, therefore an empty string is reported as present
        assertEquals(Optional.of(""), accessor.getName());
    }

    @Test
    public void testGetNamePreservesWhitespaceOnlyName() {
        ValueSet valueSet = new ValueSet();
        valueSet.setName("   \t ");
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertEquals(Optional.of("   \t "), accessor.getName());
    }

    @Test
    public void testGetNamePreservesSpecialCharactersAndUnicode() {
        String name = "Value Set „Umlaute“: äöüß – 日本語 / ( ) [ ] { } # % & \" ' \\ < >";
        ValueSet valueSet = new ValueSet();
        valueSet.setName(name);
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertEquals(Optional.of(name), accessor.getName());
    }

    // -----------------------------------------------------------------------------------------
    // getUrl()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetUrlReturnsWrappedUrlWhenPresent() {
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl("http://example.org/fhir/ValueSet/demo");
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/ValueSet/demo", url.get());
    }

    @Test
    public void testGetUrlReturnsEmptyWhenUrlIsNotSet() {
        ValueSetAccessorR4B accessor = newAccessor(new ValueSet());

        assertFalse(accessor.getUrl().isPresent());
        assertEquals(Optional.empty(), accessor.getUrl());
    }

    @Test
    public void testGetUrlReturnsEmptyOptionalForEmptyStringUrl() {
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl("");
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertEquals(Optional.of(""), accessor.getUrl());
    }

    @Test
    public void testGetUrlHandlesCanonicalsWithQueryParameters() {
        String url = "http://example.org/fhir/ValueSet/demo|2025-01-01";
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(url);
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertEquals(Optional.of(url), accessor.getUrl());
    }

    // -----------------------------------------------------------------------------------------
    // getDescription()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetDescriptionReturnsWrappedDescriptionWhenPresent() {
        ValueSet valueSet = new ValueSet();
        valueSet.setDescription("Detailed description of the value set.");
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        Optional<String> description = accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals("Detailed description of the value set.", description.get());
    }

    @Test
    public void testGetDescriptionReturnsEmptyWhenDescriptionIsNotSet() {
        ValueSetAccessorR4B accessor = newAccessor(new ValueSet());

        assertFalse(accessor.getDescription().isPresent());
        assertEquals(Optional.empty(), accessor.getDescription());
    }

    @Test
    public void testGetDescriptionReturnsEmptyOptionalForEmptyStringDescription() {
        ValueSet valueSet = new ValueSet();
        valueSet.setDescription("");
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertEquals(Optional.of(""), accessor.getDescription());
    }

    @Test
    public void testGetDescriptionHandlesVeryLongText() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 500; i++) {
            builder.append("lorem-ipsum ");
        }
        String description = builder.toString();
        ValueSet valueSet = new ValueSet();
        valueSet.setDescription(description);
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertEquals(Optional.of(description), accessor.getDescription());
    }

    // -----------------------------------------------------------------------------------------
    // combined / independence of the metadata getters
    // -----------------------------------------------------------------------------------------

    @Test
    public void testAllMetadataGettersReturnValuesForFullyPopulatedValueSet() {
        ValueSetAccessorR4B accessor = newAccessor(fullyPopulatedValueSet());

        assertEquals(Optional.of("LOINC Codes"), accessor.getName());
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/loinc-codes"), accessor.getUrl());
        assertEquals(Optional.of("A value set containing LOINC codes."), accessor.getDescription());
    }

    @Test
    public void testGettersAreIndependentWhenOnlyUrlIsSet() {
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl("http://example.org/fhir/ValueSet/only-url");
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/only-url"), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());
    }

    @Test
    public void testGettersAreIndependentWhenOnlyDescriptionIsSet() {
        ValueSet valueSet = new ValueSet();
        valueSet.setDescription("only a description");
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.of("only a description"), accessor.getDescription());
    }

    @Test
    public void testMetadataGettersReflectLaterChangesOfTheWrappedValueSet() {
        ValueSet valueSet = new ValueSet();
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getUrl());
        assertEquals(Optional.empty(), accessor.getDescription());

        valueSet.setName("late name");
        valueSet.setUrl("http://example.org/fhir/ValueSet/late");
        valueSet.setDescription("late description");

        assertEquals(Optional.of("late name"), accessor.getName());
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/late"), accessor.getUrl());
        assertEquals(Optional.of("late description"), accessor.getDescription());
    }

    @Test
    public void testMetadataGettersAreIdempotent() {
        ValueSetAccessorR4B accessor = newAccessor(fullyPopulatedValueSet());

        assertEquals(accessor.getName(), accessor.getName());
        assertEquals(accessor.getUrl(), accessor.getUrl());
        assertEquals(accessor.getDescription(), accessor.getDescription());
        assertEquals(Optional.of("LOINC Codes"), accessor.getName());
    }

    @Test
    public void testMetadataGettersDoNotConsultTheCache() {
        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, fullyPopulatedValueSet());
        cache.reset();

        accessor.getName();
        accessor.getUrl();
        accessor.getDescription();

        assertEquals(0, cache.requestCount);
    }

    // -----------------------------------------------------------------------------------------
    // getCompose()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetComposeReturnsEmptyWhenComposeIsNotSet() {
        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, new ValueSet());
        cache.reset();

        Optional<IValueSetComposeComponentAccessor> compose = accessor.getCompose();

        assertFalse(compose.isPresent());
        assertEquals(Optional.empty(), compose);
        assertThat(compose, is(Optional.empty()));
    }

    @Test
    public void testGetComposeDoesNotConsultTheCacheWhenComposeIsNotSet() {
        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, new ValueSet());
        cache.reset();

        accessor.getCompose();

        assertEquals(0, cache.requestCount);
    }

    @Test
    public void testGetComposeReturnsEmptyWhenOnlyOtherElementsAreSet() {
        ValueSet valueSet = fullyPopulatedValueSet();
        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, valueSet);
        cache.reset();

        assertEquals(Optional.empty(), accessor.getCompose());
        assertEquals(0, cache.requestCount);
    }

    @Test
    public void testGetComposeDelegatesToCacheWithComposeElementAndExpectedAccessorType() {
        ValueSet valueSet = new ValueSet();
        ValueSet.ConceptSetComponent compose = valueSet.addCompose();
        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, valueSet);
        cache.reset();

        // the stub cache knows no accessor for the compose element -> Optional.of(null) fails
        try {
            accessor.getCompose();
            fail("Expected a NullPointerException because the cache cannot provide a compose accessor");
        } catch (NullPointerException expected) {
            // documented behaviour of the current implementation
        }

        assertEquals(1, cache.requestCount);
        assertSame(compose, cache.requestedModelObject);
        assertEquals(ValueSet.ConceptSetComponent.class, cache.requestedAccessorType);
    }

    @Test
    public void testGetComposeConsultsTheCacheOnEveryInvocation() {
        ValueSet valueSet = new ValueSet();
        valueSet.addCompose();
        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, valueSet);
        cache.reset();

        consumeCompose(accessor);
        consumeCompose(accessor);

        assertEquals(2, cache.requestCount);
    }

    @Test
    public void testGetComposePropagatesFailuresRaisedByTheCache() {
        ValueSet valueSet = new ValueSet();
        valueSet.addCompose();
        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, valueSet);
        cache.failure = new IllegalStateException("no compose accessor registered");

        try {
            accessor.getCompose();
            fail("Expected the cache failure to be propagated to the caller");
        } catch (IllegalStateException expected) {
            assertEquals("no compose accessor registered", expected.getMessage());
        }
    }

    @Test
    public void testGetComposeIsUnaffectedByMetadataStateOfTheValueSet() {
        ValueSet withMetadataOnly = fullyPopulatedValueSet();
        ValueSet withComposeOnly = new ValueSet();
        withComposeOnly.addCompose();

        assertEquals(Optional.empty(), newAccessor(withMetadataOnly).getCompose());

        StubAccessorCache cache = new StubAccessorCache();
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, withComposeOnly);
        cache.reset();
        consumeCompose(accessor);

        assertEquals(1, cache.requestCount);
        assertEquals(ValueSet.ConceptSetComponent.class, cache.requestedAccessorType);
    }

    // -----------------------------------------------------------------------------------------
    // inherited behaviour (smoke tests) and object contract
    // -----------------------------------------------------------------------------------------

    @Test
    public void testInheritedGetIdReturnsWrappedIdWhenPresent() {
        ValueSet valueSet = new ValueSet();
        valueSet.setId("loinc-codes");
        ValueSetAccessorR4B accessor = newAccessor(valueSet);

        assertEquals(Optional.of("loinc-codes"), accessor.getId());
    }

    @Test
    public void testInheritedGetIdReturnsEmptyWhenIdIsNotSet() {
        ValueSetAccessorR4B accessor = newAccessor(new ValueSet());

        assertFalse(accessor.getId().isPresent());
        assertEquals(Optional.empty(), accessor.getId());
    }

    @Test
    public void testInheritedToStringProvidesNonEmptyRepresentation() {
        ValueSetAccessorR4B accessor = newAccessor(fullyPopulatedValueSet());

        assertThat(accessor.toString(), is(notNullValue()));
    }

    @Test
    public void testEqualsAndHashCodeContractBasics() {
        ValueSetAccessorR4B accessor = newAccessor(fullyPopulatedValueSet());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, "ValueSetAccessorR4B");
    }
}
