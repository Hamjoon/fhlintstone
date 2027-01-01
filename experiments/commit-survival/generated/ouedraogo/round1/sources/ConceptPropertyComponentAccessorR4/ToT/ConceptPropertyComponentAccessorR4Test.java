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
import org.hl7.fhir.r4.model.StringType;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR4}.
 *
 * <p>All tests build real HAPI R4 model objects ({@link ConceptPropertyComponent}) and wrap them
 * in a real accessor. {@link IAccessorCache} is an interface of the library under test, therefore it
 * is neither mocked nor implemented here; the library exposes no public implementation that could be
 * instantiated. Consequently the cache handed to the accessor is {@literal null}, which restricts the
 * tests to those code paths that do not dereference the cache plus the error path that does.</p>
 */
public class ConceptPropertyComponentAccessorR4Test {

    /**
     * Wraps the given property. The cache is deliberately {@literal null} (see class javadoc):
     * {@link IAccessorCache} must not be mocked or implemented by these tests and no public
     * implementation is available.
     *
     * @param property the model object to wrap
     * @return a new accessor wrapping {@code property}
     */
    private static ConceptPropertyComponentAccessorR4 accessorFor(final ConceptPropertyComponent property) {
        final IAccessorCache cache = null;
        return new ConceptPropertyComponentAccessorR4(cache, property);
    }

    // ------------------------------------------------------------------
    // constructor / type contract
    // ------------------------------------------------------------------

    /**
     * Typical use case: the constructor accepts a real {@link ConceptPropertyComponent} and produces
     * an accessor that satisfies the whole accessor hierarchy.
     */
    @Test
    public void constructorWrapsModelObjectAndExposesFullAccessorTypeHierarchy() {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("http://example.com/CodeSystem/cs#some-code");

        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(property);

        assertNotNull("accessor must be created", accessor);
        assertTrue("must implement IConceptPropertyComponentAccessor",
                accessor instanceof IConceptPropertyComponentAccessor);
        assertTrue("must implement IBackboneElementAccessor",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("must implement IElementAccessor", accessor instanceof IElementAccessor);
        assertTrue("must implement IBaseAccessor", accessor instanceof IBaseAccessor);
        assertTrue("must implement IAccessor", accessor instanceof IAccessor);
        assertTrue("must extend BackboneElementAccessorR4",
                accessor instanceof BackboneElementAccessorR4);
        assertTrue("must extend Accessor", accessor instanceof Accessor);
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    /**
     * Typical use case: a code is set on the wrapped component, so {@code getCode()} must return it.
     */
    @Test
    public void getCodeReturnsWrappedCodeWhenCodeIsPresent() {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("http://hl7.org/fhir/code-systems#example");

        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(property);

        assertTrue("precondition: model reports a code", property.hasCode());
        assertThat(accessor.getCode(), equalTo(Optional.of("http://hl7.org/fhir/code-systems#example")));
    }

    /**
     * Edge case: nothing was set at all, {@code hasCode()} is {@literal false}, so the result must be
     * an empty {@link Optional} (never {@literal null}).
     */
    @Test
    public void getCodeReturnsEmptyOptionalWhenNoCodeWasSet() {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();

        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(property);

        assertFalse("precondition: model reports no code", property.hasCode());
        assertEquals("absent code must map to Optional.empty()",
                Optional.empty(), accessor.getCode());
        assertNotNull("result must never be null", accessor.getCode());
    }

    /**
     * Edge case: HAPI treats an empty string as "not set", therefore a blank code must yield
     * {@link Optional#empty()} instead of an {@code Optional} holding an empty string.
     */
    @Test
    public void getCodeReturnsEmptyOptionalWhenCodeIsBlank() {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("");

        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(property);

        assertFalse("HAPI must report an empty string as 'no code'", property.hasCode());
        assertEquals(Optional.empty(), accessor.getCode());
    }

    /**
     * Delegation semantics: the accessor is a thin wrapper, so it must observe changes made to the
     * wrapped model object after the accessor was created.
     */
    @Test
    public void getCodeReflectsSubsequentChangesOfTheWrappedModelObject() {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(property);

        assertEquals("initially absent", Optional.empty(), accessor.getCode());

        property.setCode("http://example.com/cs#a");
        assertThat(accessor.getCode(), equalTo(Optional.of("http://example.com/cs#a")));

        property.setCode("");
        assertEquals("blanking the code must switch back to Optional.empty()",
                Optional.empty(), accessor.getCode());
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    /**
     * Typical use case: no value element at all, so {@code getValue()} must be empty and must not
     * touch the cache.
     */
    @Test
    public void getValueReturnsEmptyOptionalWhenNoValueWasSet() {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();

        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(property);

        assertFalse("precondition: model reports no value", property.hasValue());
        assertThat(accessor.getValue(), equalTo(Optional.<ITypeAccessor>empty()));
        // repeated calls stay stable
        assertEquals(accessor.getValue(), accessor.getValue());
    }

    /**
     * Boundary case: the value element exists but is empty (HAPI distinguishes "element present" from
     * "element has content"). {@code hasValue()} is {@literal false}, hence the empty branch is taken
     * and again no cache interaction happens.
     */
    @Test
    public void getValueReturnsEmptyOptionalWhenValueElementIsEmpty() {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setValue(new StringType()); // non-null, but empty

        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(property);

        assertFalse("an empty Type must not count as a value", property.hasValue());
        assertEquals(Optional.<ITypeAccessor>empty(), accessor.getValue());
    }

    /**
     * Error scenario for the positive branch: a non-empty value forces the accessor to look the type
     * accessor up in its cache. With no usable cache available the lookup fails with a
     * {@link NullPointerException} - which proves that the {@code hasValue()} branch is really taken
     * instead of silently returning {@link Optional#empty()}. The wrapped model object stays untouched.
     */
    @Test
    public void getValueDelegatesToCacheForNonEmptyValueAndFailsWithoutUsableCache() {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setValue(new StringType("urn:oid:1.2.3.4"));

        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(property);

        assertTrue("precondition: model reports a value", property.hasValue());
        assertThat("wrapped value must still be the original type",
                property.getValue(), org.hamcrest.Matchers.instanceOf(StringType.class));

        Optional<ITypeAccessor> result = null;
        try {
            result = accessor.getValue();
            fail("Expected the cache lookup to be attempted and to fail, "
                    + "but getValue() returned " + result);
        } catch (final NullPointerException expected) {
            // expected: getCache() is null, so getAccessor(modelObject, ITypeAccessor.class)
            // cannot be invoked - the positive branch was nevertheless entered
        }
        assertNull("no accessor may be produced without a usable cache", result);

        // the failed lookup must not corrupt the wrapped model object
        assertTrue(property.hasValue());
        assertThat(property.getValue(), org.hamcrest.Matchers.instanceOf(StringType.class));
    }

    // ------------------------------------------------------------------
    // inherited contract: equals / hashCode
    // ------------------------------------------------------------------

    /**
     * The accessor uses {@code @EqualsAndHashCode(callSuper = true)}; the superclass equality contract
     * is outside the scope of this class, therefore only properties that hold for any conforming
     * implementation are asserted.
     */
    @Test
    public void equalsIsReflexiveAndRejectsNullAndForeignObjects() {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("http://example.com/cs#b");
        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(property);

        assertEquals("equals must be reflexive", accessor, accessor);
        assertThat("identity must be preserved", accessor, sameInstance(accessor));
        assertNotEquals("null must not be equal", accessor, null);
        assertFalse("null must not be equal", accessor.equals(null));
        assertNotEquals("unrelated objects must not be equal", accessor, new Object());
        assertFalse("unrelated objects must not be equal", accessor.equals(new Object()));
    }

    /**
     * Hash code must be reproducible for an unchanged wrapper.
     */
    @Test
    public void hashCodeIsStableForUnchangedWrapper() {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("http://example.com/cs#c");
        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(property);

        final int first = accessor.hashCode();
        final int second = accessor.hashCode();

        assertEquals("hashCode must be stable", first, second);
    }
}
