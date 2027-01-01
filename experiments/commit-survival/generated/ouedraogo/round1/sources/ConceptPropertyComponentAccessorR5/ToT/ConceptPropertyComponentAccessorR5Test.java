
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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.StringType;
import org.hamcrest.Matchers;
import org.junit.Test;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR5}.
 *
 * <p><b>Note on the accessor cache:</b> the publicly available API of this library exposes
 * {@link IAccessorCache} as an interface only - there is neither a public implementation nor a
 * factory method that could be used to create a real cache instance, and mocking/implementing
 * library interfaces is out of scope here. Therefore the accessor is built with a {@code null}
 * cache and every asserted behaviour is one that never dereferences the cache. The single
 * exception is the documented error scenario {@link
 * #getValueCannotResolveAnAccessorWithoutAUsableCache()}, which pins down that resolving a
 * value <i>does</i> require a usable cache.</p>
 */
public class ConceptPropertyComponentAccessorR5Test {

    private static final String CODE = "value";
    private static final String FIRST_CODE = "first";
    private static final String SECOND_CODE = "second";
    private static final String VALUE_STRING = "a display value";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** Creates a brand new, completely empty R5 concept property component. */
    private static CodeSystem.ConceptPropertyComponent newProperty() {
        return new CodeSystem.ConceptPropertyComponent();
    }

    /**
     * Wraps the given property into the accessor under test.
     *
     * @param property the (real, freshly created) model object to wrap
     * @return the accessor wrapping {@code property}
     */
    private static ConceptPropertyComponentAccessorR5 accessorFor(
            final CodeSystem.ConceptPropertyComponent property) {
        final IAccessorCache cache = null; // no cache instance is reachable through the public API
        return new ConceptPropertyComponentAccessorR5(cache, property);
    }

    // ------------------------------------------------------------------
    // constructor / type contract
    // ------------------------------------------------------------------

    /**
     * Typical use case: the accessor is a thin wrapper around the given R5
     * {@link CodeSystem.ConceptPropertyComponent} and implements the whole accessor contract.
     */
    @Test
    public void accessorWrapsTheGivenPropertyAndHonoursTheWholeContract() {
        final ConceptPropertyComponentAccessorR5 accessor = accessorFor(newProperty());

        assertTrue(accessor instanceof ConceptPropertyComponentAccessorR5);
        assertTrue(accessor instanceof IConceptPropertyComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof BackboneElementAccessorR5);
        assertTrue(accessor instanceof ElementAccessorR5);
        assertTrue(accessor instanceof BaseAccessorR5);
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    /** Typical use case: a code is set, so it must be returned wrapped in an {@link Optional}. */
    @Test
    public void getCodeReturnsTheWrappedCodeWhenOneIsPresent() {
        final CodeSystem.ConceptPropertyComponent property = newProperty();
        property.setCode(CODE);

        final Optional<String> code = accessorFor(property).getCode();

        assertThat(code, Matchers.notNullValue());
        assertTrue("the code must be present", code.isPresent());
        assertEquals(CODE, code.get());
        assertThat(code, Matchers.equalTo(Optional.of(CODE)));
    }

    /** Edge case: a freshly created component carries no code at all. */
    @Test
    public void getCodeReturnsAnEmptyOptionalWhenNoCodeWasSet() {
        final Optional<String> code = accessorFor(newProperty()).getCode();

        assertThat(code, Matchers.notNullValue());
        assertFalse("no code must not be reported as present", code.isPresent());
        assertThat(code, Matchers.equalTo(Optional.empty()));
    }

    /** Edge case: unusual (but legal) code values are passed through verbatim. */
    @Test
    public void getCodePassesUnusualCodeValuesThroughVerbatim() {
        final String unusualCode = "http://example.com/code-system#special/chars \\ \" ";
        final CodeSystem.ConceptPropertyComponent property = newProperty();
        property.setCode(unusualCode);

        final Optional<String> code = accessorFor(property).getCode();

        assertTrue(code.isPresent());
        assertEquals(unusualCode, code.get());
    }

    /**
     * Wrapper semantics: the accessor does not snapshot the property, it reads through to it.
     * Setting, replacing and clearing the code afterwards is reflected immediately.
     */
    @Test
    public void getCodeReflectsLaterMutationsOfTheWrappedProperty() {
        final CodeSystem.ConceptPropertyComponent property = newProperty();
        final ConceptPropertyComponentAccessorR5 accessor = accessorFor(property);

        // before anything was set
        assertFalse(accessor.getCode().isPresent());

        // first value
        property.setCode(FIRST_CODE);
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of(FIRST_CODE)));

        // replaced value
        property.setCode(SECOND_CODE);
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of(SECOND_CODE)));

        // cleared again -> back to "absent"
        property.setCode(null);
        assertFalse(accessor.getCode().isPresent());
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    /** Typical use case (absent branch): no value -> {@link Optional#empty()} without cache use. */
    @Test
    public void getValueReturnsAnEmptyOptionalWhenNoValueWasSet() {
        final Optional<ITypeAccessor> value = accessorFor(newProperty()).getValue();

        assertThat(value, Matchers.notNullValue());
        assertFalse("an unset value must not be reported as present", value.isPresent());
        assertThat(value, Matchers.equalTo(Optional.<ITypeAccessor>empty()));
    }

    /** Edge case: a value that was set and removed again returns to the "absent" state. */
    @Test
    public void getValueReturnsAnEmptyOptionalAfterTheValueWasRemovedAgain() {
        final CodeSystem.ConceptPropertyComponent property = newProperty();
        property.setValue(new StringType(VALUE_STRING));
        final ConceptPropertyComponentAccessorR5 accessor = accessorFor(property);

        property.setValue(null);

        assertFalse(accessor.getValue().isPresent());
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.<ITypeAccessor>empty()));
    }

    /**
     * Error scenario: resolving a present value requires the accessor cache
     * ({@code getCache().getAccessor(property.getValue(), ITypeAccessor.class)}).
     * Without a usable cache this cannot succeed and fails with a {@link NullPointerException} -
     * independent of whether the constructor or the value resolution complains.
     */
    @Test(expected = NullPointerException.class)
    public void getValueCannotResolveAnAccessorWithoutAUsableCache() {
        final CodeSystem.ConceptPropertyComponent property = newProperty();
        property.setValue(new StringType(VALUE_STRING));

        final ConceptPropertyComponentAccessorR5 accessor = accessorFor(property);

        accessor.getValue();
    }

    // ------------------------------------------------------------------
    // equals()/hashCode() - generated by Lombok with callSuper = true
    // ------------------------------------------------------------------

    /**
     * Only the guarantees that hold regardless of how the super class implements {@code equals}:
     * reflexivity, rejection of {@code null} and of foreign objects, and a stable hash code.
     */
    @Test
    public void equalsIsReflexiveAndRejectsNullAndForeignObjects() {
        final ConceptPropertyComponentAccessorR5 accessor = accessorFor(newProperty());

        assertEquals(accessor, accessor);
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }
}

