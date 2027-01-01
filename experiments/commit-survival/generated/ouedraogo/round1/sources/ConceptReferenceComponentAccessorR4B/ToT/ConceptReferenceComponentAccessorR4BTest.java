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
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;
import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ConceptReferenceComponentAccessorR4B}.
 *
 * <p>The wrapper is a thin delegate: every read forwards the presence decision to the wrapped
 * {@link ConceptReferenceComponent} ({@code hasCode()} / {@code hasDisplay()}) and therefore
 * converts the raw value into an {@link Optional}. The tests below consequently assert against
 * <em>what the model reports</em> instead of hard-coding presence semantics that belong to the
 * generated FHIR model.</p>
 *
 * <p>No mocking framework is used: the class under test never consults the {@link IAccessorCache}
 * while resolving {@code code} / {@code display}, so a hand written no-op cache is sufficient and
 * all FHIR model objects are created through their public constructors and setters.</p>
 */
public class ConceptReferenceComponentAccessorR4BTest {

    /** Inert, shared cache instance - the accessor under test only stores it. */
    private static final IAccessorCache CACHE = new NoOpAccessorCache();

    /** Hand written stand-in for the cache; deliberately free of any mock framework. */
    private static final class NoOpAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private static ConceptReferenceComponentAccessorR4B accessorFor(ConceptReferenceComponent component) {
        return new ConceptReferenceComponentAccessorR4B(CACHE, component);
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsPresentOptionalWhenModelReportsPresence() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("urn:oid:1.2.276.0.76");

        ConceptReferenceComponentAccessorR4B accessor = accessorFor(component);

        assertTrue("precondition: the model must report the code as present", component.hasCode());
        assertEquals(Optional.of("urn:oid:1.2.276.0.76"), accessor.getCode());
        assertThat(accessor.getCode(), Matchers.is(Matchers.equalTo(Optional.of("urn:oid:1.2.276.0.76"))));
        assertTrue(accessor.getCode().isPresent());
    }

    @Test
    public void getCodeReturnsEmptyOptionalWhenCodeIsAbsent() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4B accessor = accessorFor(component);

        assertFalse("precondition: a fresh component carries no code", component.hasCode());
        assertThat(accessor.getCode(), Matchers.is(Optional.empty()));
        assertFalse(accessor.getCode().isPresent());

        // repeated calls must be stable and side effect free
        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getCode());
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void getDisplayReturnsPresentOptionalWhenModelReportsPresence() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Blutdruck (messingsicher)");

        ConceptReferenceComponentAccessorR4B accessor = accessorFor(component);

        assertTrue("precondition: the model must report the display as present", component.hasDisplay());
        assertEquals(Optional.of("Blutdruck (messingsicher)"), accessor.getDisplay());
        assertThat(accessor.getDisplay(), Matchers.is(Matchers.equalTo(Optional.of("Blutdruck (messingsicher)"))));
    }

    @Test
    public void getDisplayReturnsEmptyOptionalWhenDisplayIsAbsent() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4B accessor = accessorFor(component);

        assertFalse("precondition: a fresh component carries no display", component.hasDisplay());
        assertThat(accessor.getDisplay(), Matchers.is(Optional.empty()));
        assertFalse(accessor.getDisplay().isPresent());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    // ------------------------------------------------------------------
    // interaction / independence of the two getters
    // ------------------------------------------------------------------

    @Test
    public void codeAndDisplayAreResolvedIndependently() {
        ConceptReferenceComponent codeOnly = new ConceptReferenceComponent();
        codeOnly.setCode("code-only");

        ConceptReferenceComponent displayOnly = new ConceptReferenceComponent();
        displayOnly.setDisplay("display-only");

        ConceptReferenceComponent both = new ConceptReferenceComponent();
        both.setCode("both-code");
        both.setDisplay("both-display");

        ConceptReferenceComponent neither = new ConceptReferenceComponent();

        ConceptReferenceComponentAccessorR4B codeOnlyAccessor = accessorFor(codeOnly);
        assertEquals(Optional.of("code-only"), codeOnlyAccessor.getCode());
        assertEquals(Optional.empty(), codeOnlyAccessor.getDisplay());

        ConceptReferenceComponentAccessorR4B displayOnlyAccessor = accessorFor(displayOnly);
        assertEquals(Optional.empty(), displayOnlyAccessor.getCode());
        assertEquals(Optional.of("display-only"), displayOnlyAccessor.getDisplay());

        ConceptReferenceComponentAccessorR4B bothAccessor = accessorFor(both);
        assertEquals(Optional.of("both-code"), bothAccessor.getCode());
        assertEquals(Optional.of("both-display"), bothAccessor.getDisplay());

        ConceptReferenceComponentAccessorR4B neitherAccessor = accessorFor(neither);
        assertEquals(Optional.empty(), neitherAccessor.getCode());
        assertEquals(Optional.empty(), neitherAccessor.getDisplay());
    }

    @Test
    public void wrapperDelegatesLiveToTheSharedModelInstance() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("initial-code");
        component.setDisplay("initial-display");

        ConceptReferenceComponentAccessorR4B first = accessorFor(component);
        ConceptReferenceComponentAccessorR4B second = accessorFor(component);

        assertNotSame(first, second);
        assertEquals(Optional.of("initial-code"), first.getCode());
        assertEquals(first.getCode(), second.getCode());

        // mutations applied after construction must be visible through every wrapper
        component.setCode("updated-code");
        component.setDisplay("updated-display");

        assertEquals(Optional.of("updated-code"), first.getCode());
        assertEquals(Optional.of("updated-code"), second.getCode());
        assertEquals(Optional.of("updated-display"), first.getDisplay());
        assertEquals(Optional.of("updated-display"), second.getDisplay());
    }

    @Test
    public void presenceSemanticsForEdgeCaseValuesAreMirroredFromTheModel() {
        String[] candidates = { "", " ", "\t", "0", "ÖÄÜ ß", "a code with spaces", "urn:oid:1.2.276.0.76" };

        for (String candidate : candidates) {
            ConceptReferenceComponent component = new ConceptReferenceComponent();
            component.setCode(candidate);
            component.setDisplay(candidate);

            ConceptReferenceComponentAccessorR4B accessor = accessorFor(component);

            assertEquals("presence of code must mirror the model for '" + candidate + "'",
                    component.hasCode(), accessor.getCode().isPresent());
            assertEquals("presence of display must mirror the model for '" + candidate + "'",
                    component.hasDisplay(), accessor.getDisplay().isPresent());

            if (accessor.getCode().isPresent()) {
                assertEquals(candidate, accessor.getCode().get());
            }
            if (accessor.getDisplay().isPresent()) {
                assertEquals(candidate, accessor.getDisplay().get());
            }
        }
    }

    // ------------------------------------------------------------------
    // declared type contract
    // ------------------------------------------------------------------

    @Test
    public void exposesTheDocumentedAccessorHierarchy() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("contract-code");
        ConceptReferenceComponentAccessorR4B accessor = accessorFor(component);

        assertTrue(accessor instanceof IConceptReferenceComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof Accessor);

        // the accessor must be usable through the interface it advertises
        IConceptReferenceComponentAccessor view = accessor;
        assertEquals(Optional.of("contract-code"), view.getCode());
        assertEquals(Optional.empty(), view.getDisplay());
    }

    // ------------------------------------------------------------------
    // @EqualsAndHashCode(callSuper = true) sanity
    // ------------------------------------------------------------------

    @Test
    public void equalsAndHashCodeRemainConsistentForDistinctWrappers() {
        ConceptReferenceComponent firstComponent = new ConceptReferenceComponent();
        firstComponent.setCode("a");

        ConceptReferenceComponent secondComponent = new ConceptReferenceComponent();
        secondComponent.setCode("b");

        ConceptReferenceComponentAccessorR4B first = accessorFor(firstComponent);
        ConceptReferenceComponentAccessorR4B second = accessorFor(secondComponent);

        assertEquals(first, first);                                  // reflexive
        assertEquals(first.hashCode(), first.hashCode());             // stable within one execution
        assertNotEquals(first, second);                              // different wrapped components
        assertNotEquals(first, null);
        assertNotEquals(first, new Object());
    }

    // ------------------------------------------------------------------
    // error scenario
    // ------------------------------------------------------------------

    @Test
    public void nullComponentIsRejectedEagerlyOrOnFirstRead() {
        ConceptReferenceComponentAccessorR4B accessor;
        try {
            accessor = new ConceptReferenceComponentAccessorR4B(CACHE, null);
        } catch (RuntimeException rejected) {
            // eager rejection of a null model object is an acceptable contract
            return;
        }

        // otherwise every read must fail loudly instead of pretending the value is absent
        try {
            accessor.getCode();
            fail("reading code from a wrapper around a null component must not succeed silently");
        } catch (NullPointerException expected) {
            // the wrapper delegates straight to the missing model object
        }

        try {
            accessor.getDisplay();
            fail("reading display from a wrapper around a null component must not succeed silently");
        } catch (NullPointerException expected) {
            // the wrapper delegates straight to the missing model object
        }
    }
}
