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

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.BackboneElementAccessorR5;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.CodeableConcept;
import org.hl7.fhir.r5.model.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.IntegerType;
import org.hl7.fhir.r5.model.Reference;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR5}.
 *
 * <p>{@link IAccessorCache} is part of the library under test and therefore must not be
 * mocked; instead a small hand written, recording cache implementation is used together
 * with a minimal {@link ITypeAccessor} stub.</p>
 */
public class ConceptPropertyComponentAccessorR5Test {

    private RecordingAccessorCache cache;
    private ConceptPropertyComponent property;
    private ConceptPropertyComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = new RecordingAccessorCache();
        property = new ConceptPropertyComponent();
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorImplementingAllInterfaces() {
        ConceptPropertyComponent component = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR5 created =
                new ConceptPropertyComponentAccessorR5(cache, component);

        assertNotNull(created);
        assertTrue(created instanceof ConceptPropertyComponentAccessorR5);
        assertTrue(created instanceof IConceptPropertyComponentAccessor);
        assertTrue(created instanceof IBackboneElementAccessor);
        assertTrue(created instanceof IElementAccessor);
        assertTrue(created instanceof IBaseAccessor);
        assertTrue(created instanceof BackboneElementAccessorR5);
        assertTrue(created instanceof ElementAccessorR5);
        assertTrue(created instanceof BaseAccessorR5);
        assertTrue(created instanceof Accessor);
        assertTrue(created instanceof IAccessor);
    }

    @Test
    public void testConstructorDoesNotQueryTheCache() {
        ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setCode("some-code");
        component.setValue(new StringType("some-value"));

        new ConceptPropertyComponentAccessorR5(cache, component);

        assertEquals("construction must not perform any cache lookup", 0, cache.totalLookups());
        assertEquals(0, cache.typedLookups);
        assertEquals(0, cache.untypedLookups);
        assertNullValue(cache.lastModelObject);
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsEmptyWhenNoCodeIsSet() {
        assertFalse(accessor.getCode().isPresent());
        assertEquals(Optional.empty(), accessor.getCode());
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetCodeReturnsTheConfiguredCode() {
        property.setCode("value-code");

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals("value-code", code.get());
        assertEquals(Optional.of("value-code"), code);
        assertThat(code, Matchers.equalTo(Optional.of("value-code")));
    }

    @Test
    public void testGetCodeIsRepeatableAndStable() {
        property.setCode("stable-code");

        assertEquals(accessor.getCode(), accessor.getCode());
        assertEquals(accessor.getCode(), accessor.getCode());
        assertEquals("stable-code", accessor.getCode().get());
    }

    @Test
    public void testGetCodeIsEmptyForEmptyString() {
        // HAPI treats an empty simple element as "not present"
        property.setCode("");

        assertFalse(accessor.getCode().isPresent());
        assertEquals(Optional.empty(), accessor.getCode());
    }

    @Test
    public void testGetCodeKeepsBlankCodeVerbatim() {
        property.setCode(" ");

        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of(" ")));
        assertEquals(" ", accessor.getCode().get());
    }

    @Test
    public void testGetCodeHandlesSpecialCharacters() {
        String tricky = " \t\n<>\"&'\\üäö-_/:.?";
        property.setCode(tricky);

        assertEquals(tricky, accessor.getCode().get());
        assertThat(accessor.getCode().get(), Matchers.is(tricky));
    }

    @Test
    public void testGetCodeFollowsLaterMutationsOfTheWrappedProperty() {
        // before the code is set
        assertFalse(accessor.getCode().isPresent());

        // code added afterwards - the accessor wraps the very same instance
        property.setCode("added-later");
        assertEquals(Optional.of("added-later"), accessor.getCode());

        // code replaced
        property.setCode("replaced");
        assertEquals(Optional.of("replaced"), accessor.getCode());

        // code cleared again (empty string == absent)
        property.setCode("");
        assertFalse(accessor.getCode().isPresent());
    }

    @Test
    public void testGetCodeNeverTouchesTheCache() {
        property.setCode("cached-out");

        assertEquals(Optional.of("cached-out"), accessor.getCode());
        assertEquals(Optional.of("cached-out"), accessor.getCode());

        assertEquals(0, cache.totalLookups());
        assertEquals(0, cache.typedLookups);
        assertEquals(0, cache.untypedLookups);
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueReturnsEmptyWhenNoValueIsSet() {
        assertFalse(accessor.getValue().isPresent());
        assertEquals(Optional.empty(), accessor.getValue());
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.<ITypeAccessor>empty()));

        assertEquals("an absent value must not trigger a cache lookup", 0, cache.totalLookups());
    }

    @Test
    public void testGetValueReturnsTheAccessorDeliveredByTheCache() {
        CodeableConcept value = new CodeableConcept();
        property.setValue(value);
        StubTypeAccessor stub = new StubTypeAccessor();
        cache.result = stub;

        Optional<ITypeAccessor> result = accessor.getValue();

        assertTrue(result.isPresent());
        assertSame(stub, result.get());
        assertEquals(1, cache.typedLookups);
        assertEquals(0, cache.untypedLookups);
        assertSame(value, cache.lastModelObject);
        assertEquals(ITypeAccessor.class, cache.lastAccessorType);
    }

    @Test
    public void testGetValueSupportsVariousValueTypes() {
        cache.result = new StubTypeAccessor();

        DataType[] values = new DataType[]{
                new StringType("string-value"),
                new CodeableConcept(),
                new Reference().setReference("Patient/123"),
                new BooleanType(true),
                new IntegerType(42)
        };

        for (DataType value : values) {
            setUp(); // fresh cache + fresh accessor for every value type
            property.setValue(value);
            cache.result = new StubTypeAccessor();

            Optional<ITypeAccessor> result = accessor.getValue();

            assertTrue("expected a value accessor for " + value.fhirType(), result.isPresent());
            assertSame(value, cache.lastModelObject);
            assertEquals(ITypeAccessor.class, cache.lastAccessorType);
            assertEquals(1, cache.typedLookups);
        }
    }

    @Test
    public void testGetValueSeesValuesAddedAfterConstruction() {
        assertFalse(accessor.getValue().isPresent());
        assertEquals(0, cache.totalLookups());

        StringType value = new StringType("late-value");
        property.setValue(value);

        StubTypeAccessor stub = new StubTypeAccessor();
        cache.result = stub;

        Optional<ITypeAccessor> result = accessor.getValue();

        assertTrue(result.isPresent());
        assertSame(stub, result.get());
        assertSame(value, cache.lastModelObject);
    }

    @Test
    public void testGetValueQueriesCacheOnEveryInvocation() {
        property.setValue(new StringType("first"));
        StubTypeAccessor stub = new StubTypeAccessor();
        cache.result = stub;

        Optional<ITypeAccessor> first = accessor.getValue();
        Optional<ITypeAccessor> second = accessor.getValue();
        Optional<ITypeAccessor> third = accessor.getValue();

        assertEquals(3, cache.typedLookups);
        assertSame(stub, first.get());
        assertSame(stub, second.get());
        assertSame(stub, third.get());
        assertEquals(first, second);
        assertEquals(second, third);
    }

    @Test
    public void testGetValueWithBothCodeAndValueSet() {
        CodeableConcept value = new CodeableConcept();
        property.setCode("both-set");
        property.setValue(value);
        cache.result = new StubTypeAccessor();

        assertEquals(Optional.of("both-set"), accessor.getCode());

        Optional<ITypeAccessor> result = accessor.getValue();
        assertTrue(result.isPresent());
        assertSame(value, cache.lastModelObject);

        // reading the code must not disturb the value lookup bookkeeping
        assertEquals(1, cache.typedLookups);
    }

    @Test
    public void testGetValueFailsWhenCacheReturnsNull() {
        property.setValue(new StringType("dangling"));
        cache.result = null; // cache knows nothing about this model object

        try {
            accessor.getValue();
            fail("Expected a NullPointerException because Optional.of(...) rejects null");
        } catch (NullPointerException e) {
            assertEquals("the lookup was attempted exactly once", 1, cache.typedLookups);
            assertEquals(ITypeAccessor.class, cache.lastAccessorType);
        }
    }

    @Test
    public void testGetValuePropagatesCacheFailure() {
        property.setValue(new StringType("broken-cache"));
        cache.failure = new IllegalStateException("no accessor registered");

        try {
            accessor.getValue();
            fail("Expected the cache failure to be propagated");
        } catch (IllegalStateException e) {
            assertEquals("no accessor registered", e.getMessage());
        }

        assertEquals(1, cache.typedLookups);
    }

    // ------------------------------------------------------------------
    // Object contract (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsHashCodeAndToStringContract() {
        ConceptPropertyComponentAccessorR5 self =
                new ConceptPropertyComponentAccessorR5(cache, property);

        assertEquals(self, self);
        assertEquals(self, accessor);
        assertEquals(self.hashCode(), accessor.hashCode());

        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, "concept-property");

        ConceptPropertyComponent otherProperty = new ConceptPropertyComponent();
        otherProperty.setCode("other");
        ConceptPropertyComponentAccessorR5 other =
                new ConceptPropertyComponentAccessorR5(cache, otherProperty);
        assertNotEquals(accessor, other);

        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static void assertNullValue(Object value) {
        assertTrue("expected null but was " + value, value == null);
    }

    /**
     * Minimal {@link ITypeAccessor} used as the canned answer of {@link RecordingAccessorCache}.
     */
    private static final class StubTypeAccessor implements ITypeAccessor {

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /**
     * Hand written (non mocking) {@link IAccessorCache} that records every lookup and
     * returns a configurable result or throws a configurable failure.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private int untypedLookups;
        private int typedLookups;
        private Object lastModelObject;
        private Class<?> lastAccessorType;
        private IAccessor result;
        private RuntimeException failure;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            this.untypedLookups++;
            this.lastModelObject = modelObject;
            if (failure != null) {
                throw failure;
            }
            return result;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.typedLookups++;
            this.lastModelObject = modelObject;
            this.lastAccessorType = accessorType;
            if (failure != null) {
                throw failure;
            }
            return accessorType.cast(result);
        }

        int totalLookups() {
            return untypedLookups + typedLookups;
        }
    }
}
