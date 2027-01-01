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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;

import org.hamcrest.Matchers;

/**
 * Unit tests for {@link ConceptReferenceComponentAccessorR4B}.
 *
 * <p>Covers the declared API surface only:</p>
 * <ul>
 *   <li>{@code ConceptReferenceComponentAccessorR4B(IAccessorCache, ConceptReferenceComponent)}</li>
 *   <li>{@code Optional<String> getCode()}</li>
 *   <li>{@code Optional<String> getDisplay()}</li>
 * </ul>
 * <p>Inherited behaviour ({@code children()}, {@code getChildByName(String)}, {@code toString()})
 * is owned by the {@code BaseAccessorR4B} test suite and is only verified structurally here.</p>
 */
public class ConceptReferenceComponentAccessorR4BTest {

    private static final String CODE = "act-iv_1.2";
    private static final String DISPLAY = "Ärztliche λ ↔ Überweisung ✔";

    private IAccessorCache cache;
    private ConceptReferenceComponent component;

    @Before
    public void setUp() {
        // The cache is a pure collaborator that is merely handed down to the super class;
        // it is neither the object under test nor a behavioural expectation, hence a stub.
        cache = Mockito.mock(IAccessorCache.class);
        component = new ConceptReferenceComponent();
    }

    private ConceptReferenceComponentAccessorR4B newAccessor(final ConceptReferenceComponent target) {
        return new ConceptReferenceComponentAccessorR4B(cache, target);
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsGivenComponentAndExposesExpectedTypeHierarchy() {
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertNotNull(accessor);
        assertTrue("must implement the R4B concept reference accessor contract",
                accessor instanceof IConceptReferenceComponentAccessor);
        assertTrue("must implement the backbone element accessor contract",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("must be a BackboneElementAccessorR4B", accessor instanceof BackboneElementAccessorR4B);
        assertTrue("must be rooted in the common Accessor hierarchy", accessor instanceof Accessor);
    }

    @Test
    public void constructorOnEmptyComponentProducesEmptyOptionals() {
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertFalse("precondition: no code in the model", component.hasCode());
        assertFalse("precondition: no display in the model", component.hasDisplay());

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void accessorIsUsableThroughItsInterface() {
        component.setCode(CODE);
        component.setDisplay(DISPLAY);

        IConceptReferenceComponentAccessor accessor = newAccessor(component);

        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsPresentOptionalWithModelValue() {
        component.setCode(CODE);
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        Optional<String> code = accessor.getCode();

        assertTrue("code must be reported as present", code.isPresent());
        assertEquals(CODE, code.get());
        assertEquals(Optional.of(CODE), code);
    }

    @Test
    public void getCodeReturnsEmptyOptionalWhenCodeIsUnset() {
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        Optional<String> code = accessor.getCode();

        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void getDisplayReturnsPresentOptionalWithModelValue() {
        component.setDisplay(DISPLAY);
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        Optional<String> display = accessor.getDisplay();

        assertTrue("display must be reported as present", display.isPresent());
        assertEquals(DISPLAY, display.get());
        assertEquals(Optional.of(DISPLAY), display);
    }

    @Test
    public void getDisplayReturnsEmptyOptionalWhenDisplayIsUnset() {
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        Optional<String> display = accessor.getDisplay();

        assertFalse(display.isPresent());
        assertEquals(Optional.empty(), display);
    }

    // ------------------------------------------------------------------
    // interaction between the two getters
    // ------------------------------------------------------------------

    @Test
    public void codeAndDisplayAreResolvedIndependently() {
        component.setCode(CODE);
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertTrue(accessor.getCode().isPresent());
        assertFalse("setting a code must not invent a display", accessor.getDisplay().isPresent());

        component.setDisplay(DISPLAY);

        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
    }

    @Test
    public void accessorSeesChangesAppliedAfterConstruction() {
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);
        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());

        component.setCode(CODE);
        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());

        component.setDisplay(DISPLAY);
        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
    }

    @Test
    public void repeatedReadsAreStableAndDoNotMutateWrappedModel() {
        component.setCode(CODE);
        component.setDisplay(DISPLAY);
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        for (int i = 0; i < 5; i++) {
            assertEquals(Optional.of(CODE), accessor.getCode());
            assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
        }

        // the accessor must be a read-only view
        assertTrue(component.hasCode());
        assertTrue(component.hasDisplay());
        assertEquals(CODE, component.getCode());
        assertEquals(DISPLAY, component.getDisplay());
    }

    @Test
    public void separateAccessorsAroundDifferentComponentsAreIsolated() {
        ConceptReferenceComponent first = new ConceptReferenceComponent();
        first.setCode("first-code");
        ConceptReferenceComponent second = new ConceptReferenceComponent();
        second.setDisplay("second-display");

        ConceptReferenceComponentAccessorR4B firstAccessor = newAccessor(first);
        ConceptReferenceComponentAccessorR4B secondAccessor = newAccessor(second);

        assertEquals(Optional.of("first-code"), firstAccessor.getCode());
        assertEquals(Optional.empty(), firstAccessor.getDisplay());
        assertEquals(Optional.empty(), secondAccessor.getCode());
        assertEquals(Optional.of("second-display"), secondAccessor.getDisplay());
    }

    @Test
    public void valuesAreVisibleThroughSeveralWrappersOfTheSameComponent() {
        component.setCode(CODE);
        component.setDisplay(DISPLAY);

        ConceptReferenceComponentAccessorR4B first = newAccessor(component);
        ConceptReferenceComponentAccessorR4B second = newAccessor(component);

        assertEquals(first.getCode(), second.getCode());
        assertEquals(first.getDisplay(), second.getDisplay());
        assertEquals(Optional.of(CODE), second.getCode());
        assertEquals(Optional.of(DISPLAY), second.getDisplay());
    }

    // ------------------------------------------------------------------
    // edge cases
    // ------------------------------------------------------------------

    @Test
    public void emptyStringsAreReportedAsAbsent() {
        component.setCode("");
        component.setDisplay("");
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        // the underlying FHIR model treats empty primitives as "not present"
        assertFalse(component.hasCode());
        assertFalse(component.hasDisplay());

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void specialCharactersAndNonAsciiValuesAreReturnedVerbatim() {
        String code = "urn:oid:1.2.276.0#lambda/a+b";
        String display = "Ärzte im Nordosten ↔ Überweisung ✔ (final)";
        component.setCode(code);
        component.setDisplay(display);

        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        assertThat(accessor.getCode(), Matchers.is(Optional.of(code)));
        assertThat(accessor.getDisplay(), Matchers.is(Optional.of(display)));
    }

    @Test
    public void longValuesAreReturnedUntruncated() {
        StringBuilder builder = new StringBuilder(1024);
        for (int i = 0; i < 1024; i++) {
            builder.append('x');
        }
        String longCode = builder.toString();

        component.setCode(longCode);
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);

        Optional<String> code = accessor.getCode();
        assertTrue(code.isPresent());
        assertEquals(longCode.length(), code.get().length());
        assertThat(code, Matchers.is(Optional.of(longCode)));
    }

    @Test
    public void equalsAndHashCodeUseIdentitySemanticsBecauseOfCallSuperTrue() {
        ConceptReferenceComponentAccessorR4B accessor = newAccessor(component);
        ConceptReferenceComponentAccessorR4B twin = newAccessor(component);

        // reflexivity + stable hash code of the very same instance
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());

        // no accidental equality against foreign objects
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "not an accessor");

        // @EqualsAndHashCode(callSuper = true) delegates to super.equals(), which is
        // Object identity in this hierarchy => distinct wrappers are never equal.
        assertNotEquals(accessor, twin);
    }

    // ------------------------------------------------------------------
    // error / defensive scenarios
    // ------------------------------------------------------------------

    @Test
    public void gettersOnPristineComponentDoNotThrowAndStayConsistent() {
        ConceptReferenceComponentAccessorR4B pristine = newAccessor(new ConceptReferenceComponent());

        assertEquals(Optional.empty(), pristine.getCode());
        assertEquals(Optional.empty(), pristine.getDisplay());
        // reading must not create state
        assertEquals(Optional.empty(), pristine.getCode());
        assertEquals(Optional.empty(), pristine.getDisplay());
    }

    /**
     * The contract for a {@literal null} model object is not specified anywhere in the class.
     * Either the super class rejects it eagerly (any {@link RuntimeException}) or the wrapper is
     * created successfully - in both cases the suite must simply not blow up unexpectedly.
     */
    @Test
    public void nullComponentIsRejectedEagerlyOrToleratedSilently() {
        try {
            ConceptReferenceComponentAccessorR4B accessor = newAccessor(null);
            assertNotNull("if a null model object is tolerated, the wrapper must still be created", accessor);
        } catch (final RuntimeException nullIsRejected) {
            assertNotNull(nullIsRejected);
        }
    }
}
