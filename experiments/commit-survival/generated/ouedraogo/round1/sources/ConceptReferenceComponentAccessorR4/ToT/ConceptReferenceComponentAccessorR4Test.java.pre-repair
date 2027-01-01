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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Optional;

import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;

import org.mockito.Mockito;

/**
 * Tests for {@link ConceptReferenceComponentAccessorR4}.
 *
 * <p>The accessor is a thin, presence-aware wrapper around a real
 * {@link ValueSet.ConceptReferenceComponent}: both {@code getCode()} and
 * {@code getDisplay()} are guarded by the corresponding HAPI {@code hasXxx()}
 * predicate, so the returned {@link Optional} mirrors HAPI's notion of
 * "value present" ({@code value != null && !value.isEmpty()}).</p>
 */
public class ConceptReferenceComponentAccessorR4Test {

    private static final String CODE = "clinical-test-code";
    private static final String DISPLAY = "Clinical test display";

    /**
     * The cache is a mandatory collaborator of the constructor chain
     * (ConceptReferenceComponentAccessorR4 -> BackboneElementAccessorR4 ->
     * ElementAccessorR4 -> BaseAccessorR4 -> Accessor) and no factory for it is
     * exposed. A neutral stub instance is therefore supplied; the object under
     * test and the wrapped FHIR component are always real objects and no
     * assertion in this test relies on the stub.
     */
    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    private ConceptReferenceComponentAccessorR4 accessorOf(ValueSet.ConceptReferenceComponent component) {
        return new ConceptReferenceComponentAccessorR4(cache, component);
    }

    private static ValueSet.ConceptReferenceComponent newComponent() {
        return new ValueSet.ConceptReferenceComponent();
    }

    // ------------------------------------------------------------------
    // getCode() - typical use cases
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsWrappedCodeWhenCodeIsPresent() {
        ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode(CODE);

        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        Optional<String> code = accessor.getCode();
        assertTrue("an existing code must be reported as present", code.isPresent());
        assertEquals(CODE, code.get());
        assertThat(code, Matchers.equalTo(Optional.of(CODE)));
    }

    @Test
    public void getCodeWorksThroughTheDeclaredInterface() {
        ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode("117398-3");
        component.setDisplay("WBC count");

        IConceptReferenceComponentAccessor accessor = accessorOf(component);

        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of("117398-3")));
        assertThat(accessor.getDisplay(), Matchers.equalTo(Optional.of("WBC count")));
        assertTrue(accessor.getCode().isPresent());
        assertTrue(accessor.getDisplay().isPresent());
    }

    // ------------------------------------------------------------------
    // getCode() - absence / boundary
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsEmptyOptionalWhenNoCodeWasEverSet() {
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(newComponent());

        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertEquals(Optional.empty(), code);
        assertThat(code, Matchers.<Optional<String>>equalTo(Optional.empty()));
        assertFalse(code.isPresent());
    }

    @Test
    public void getCodeReturnsEmptyOptionalWhenCodeIsEmptyString() {
        ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode("");

        // document the HAPI presence contract the accessor relies on
        assertFalse("HAPI treats an empty string as 'no code'", component.hasCode());

        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        assertEquals(Optional.empty(), accessor.getCode());
        assertThat(accessor.getCode(), Matchers.<Optional<String>>equalTo(Optional.empty()));
    }

    @Test
    public void getCodeStillReportsPresenceForWhitespaceOnlyCode() {
        ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode(" ");

        assertTrue("a blank string is not empty", component.hasCode());

        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        assertEquals(Optional.of(" "), accessor.getCode());
    }

    // ------------------------------------------------------------------
    // getDisplay() - typical use cases
    // ------------------------------------------------------------------

    @Test
    public void getDisplayReturnsWrappedDisplayWhenDisplayIsPresent() {
        ValueSet.ConceptReferenceComponent component = newComponent();
        component.setDisplay(DISPLAY);

        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        Optional<String> display = accessor.getDisplay();
        assertTrue("an existing display must be reported as present", display.isPresent());
        assertEquals(DISPLAY, display.get());
        assertThat(display, Matchers.equalTo(Optional.of(DISPLAY)));
    }

    // ------------------------------------------------------------------
    // getDisplay() - absence / boundary
    // ------------------------------------------------------------------

    @Test
    public void getDisplayReturnsEmptyOptionalWhenNoDisplayWasEverSet() {
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(newComponent());

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertEquals(Optional.empty(), display);
        assertThat(display, Matchers.<Optional<String>>equalTo(Optional.empty()));
        assertFalse(display.isPresent());
    }

    @Test
    public void getDisplayReturnsEmptyOptionalWhenDisplayIsEmptyString() {
        ValueSet.ConceptReferenceComponent component = newComponent();
        component.setDisplay("");

        assertFalse("HAPI treats an empty string as 'no display'", component.hasDisplay());

        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        assertEquals(Optional.empty(), accessor.getDisplay());
        assertThat(accessor.getDisplay(), Matchers.<Optional<String>>equalTo(Optional.empty()));
    }

    @Test
    public void getDisplayStillReportsPresenceForWhitespaceOnlyDisplay() {
        ValueSet.ConceptReferenceComponent component = newComponent();
        component.setDisplay("\t");

        assertTrue(component.hasDisplay());

        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        assertEquals(Optional.of("\t"), accessor.getDisplay());
    }

    // ------------------------------------------------------------------
    // Interaction between the two properties
    // ------------------------------------------------------------------

    @Test
    public void codeAndDisplayAreReportedIndependently() {
        ValueSet.ConceptReferenceComponent codeOnly = newComponent();
        codeOnly.setCode(CODE);
        ConceptReferenceComponentAccessorR4 codeOnlyAccessor = accessorOf(codeOnly);
        assertEquals(Optional.of(CODE), codeOnlyAccessor.getCode());
        assertEquals(Optional.empty(), codeOnlyAccessor.getDisplay());

        ValueSet.ConceptReferenceComponent displayOnly = newComponent();
        displayOnly.setDisplay(DISPLAY);
        ConceptReferenceComponentAccessorR4 displayOnlyAccessor = accessorOf(displayOnly);
        assertEquals(Optional.empty(), displayOnlyAccessor.getCode());
        assertEquals(Optional.of(DISPLAY), displayOnlyAccessor.getDisplay());

        // filling in the second property later must not disturb the first one
        displayOnly.setCode(CODE);
        assertEquals(Optional.of(CODE), displayOnlyAccessor.getCode());
        assertEquals(Optional.of(DISPLAY), displayOnlyAccessor.getDisplay());
    }

    @Test
    public void specialCharactersAndNonAsciiTextArePassedThroughUnchanged() {
        String code = "urn:oid:1.2.3.4.5#117398-3 ^ \"quoted\" <tag> & %s \u00e4\u00f6\u00fc";
        String display = "  leading/trailing blanks\tinside\nline breaks  ";

        ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode(code);
        component.setDisplay(display);

        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        assertEquals(Optional.of(code), accessor.getCode());
        assertEquals(Optional.of(display), accessor.getDisplay());
    }

    // ------------------------------------------------------------------
    // Delegation semantics / immutability of the wrapped model
    // ------------------------------------------------------------------

    @Test
    public void accessorIsALiveViewOntoTheWrappedComponent() {
        ValueSet.ConceptReferenceComponent component = newComponent();
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());

        component.setCode("late-code");
        component.setDisplay("Late display");

        assertEquals(Optional.of("late-code"), accessor.getCode());
        assertEquals(Optional.of("Late display"), accessor.getDisplay());
    }

    @Test
    public void readingTheAccessorsDoesNotModifyTheWrappedComponent() {
        ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode(CODE);
        component.setDisplay(DISPLAY);

        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());

        assertTrue(component.hasCode());
        assertTrue(component.hasDisplay());
        assertEquals(CODE, component.getCode());
        assertEquals(DISPLAY, component.getDisplay());
    }

    @Test
    public void repeatedInvocationsReturnConsistentResults() {
        ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode(CODE);
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(CODE), accessor.getCode());
            assertEquals(Optional.empty(), accessor.getDisplay());
        }
    }

    // ------------------------------------------------------------------
    // Type contract / object contract
    // ------------------------------------------------------------------

    @Test
    public void accessorImplementsTheDocumentedTypeHierarchy() {
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(newComponent());

        assertTrue(accessor instanceof IConceptReferenceComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
    }

    @Test
    public void equalsIsReflexiveAndHashCodeIsStable() {
        ValueSet.ConceptReferenceComponent component = newComponent();
        component.setCode(CODE);
        ConceptReferenceComponentAccessorR4 accessor = accessorOf(component);

        assertEquals(accessor, accessor);

        int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
    }

    // ------------------------------------------------------------------
    // Error scenario
    // ------------------------------------------------------------------

    @Test
    public void accessorWithoutWrappedComponentFailsOnAccess() {
        ConceptReferenceComponentAccessorR4 accessor;
        try {
            accessor = new ConceptReferenceComponentAccessorR4(cache, null);
        } catch (NullPointerException failFastInConstructor) {
            // failing fast while building the wrapper is an acceptable outcome
            return;
        }

        assertNotNull(accessor);
        try {
            accessor.getCode();
            fail("expected a NullPointerException for an accessor without a wrapped component");
        } catch (NullPointerException expected) {
            // the missing delegate surfaces here
        }
        try {
            accessor.getDisplay();
            fail("expected a NullPointerException for an accessor without a wrapped component");
        } catch (NullPointerException expected) {
            // the missing delegate surfaces here
        }
    }
}
