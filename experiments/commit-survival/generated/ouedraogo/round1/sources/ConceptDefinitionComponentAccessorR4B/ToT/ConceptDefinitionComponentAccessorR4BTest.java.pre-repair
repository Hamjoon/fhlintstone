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

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConceptDefinitionComponentAccessorR4B}.
 *
 * <p>{@link IAccessorCache} is an interface of the library under test and may neither be mocked
 * nor re-implemented by a test, therefore every accessor in this test is created without a cache.
 * That is sufficient because
 *
 * <ul>
 *   <li>{@code getDisplay()} and {@code getCode()} never consult the cache, and</li>
 *   <li>{@code getProperty()} / {@code getChildConcept()} only consult the cache once the wrapped
 *       model actually contains entries - the empty cases are cache free.</li>
 * </ul>
 *
 * The consequence of a missing cache is pinned down by
 * {@link #getPropertyRequiresACache()} and {@link #getChildConceptRequiresACache()}.
 */
public class ConceptDefinitionComponentAccessorR4BTest {

    /** Stand-in for a cache; see the class javadoc. */
    private static final IAccessorCache NO_CACHE = null;

    private static final String DISPLAY = "Acute simple pneumonia";
    private static final String CODE = "233604007";

    private static ConceptDefinitionComponentAccessorR4B accessorWrapping(ConceptDefinitionComponent concept) {
        return new ConceptDefinitionComponentAccessorR4B(NO_CACHE, concept);
    }

    // ------------------------------------------------------------------
    // constructor + type contracts
    // ------------------------------------------------------------------

    @Test
    public void constructorProducesAnAccessorForTheWholeInterfaceHierarchy() {
        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(new ConceptDefinitionComponent());

        assertNotNull(accessor);
        assertTrue(accessor instanceof ConceptDefinitionComponentAccessorR4B);
        assertTrue(accessor instanceof IConceptDefinitionComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void getDisplayReturnsPresentOptionalWhenDisplayIsSet() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay(DISPLAY);
        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(concept);

        Optional<String> display = accessor.getDisplay();

        assertNotNull(display);
        assertTrue(display.isPresent());
        assertEquals(DISPLAY, display.get());
        assertThat(accessor.getDisplay(), is(equalTo(Optional.of(DISPLAY))));
    }

    @Test
    public void getDisplayReturnsEmptyOptionalWhenDisplayIsAbsent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(concept);

        assertFalse("sanity check on the wrapped model", concept.hasDisplay());

        Optional<String> display = accessor.getDisplay();

        assertNotNull(display);
        assertFalse(display.isPresent());
        assertThat(display, is(equalTo(Optional.empty())));
        assertFalse(display.isPresent());
    }

    @Test
    public void getDisplayTreatsAnEmptyDisplayValueAsAbsent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("");

        assertFalse("an empty primitive is not 'has'", concept.hasDisplay());
        assertThat(accessorWrapping(concept).getDisplay(), is(equalTo(Optional.empty())));
    }

    @Test
    public void getDisplayAlwaysReadsTheCurrentlyWrappedConcept() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(concept);

        // nothing yet
        assertThat(accessor.getDisplay(), is(equalTo(Optional.empty())));

        // the wrapper is a live view, not a snapshot
        concept.setDisplay(DISPLAY);
        assertEquals(DISPLAY, accessor.getDisplay().orElse(null));

        concept.setDisplay("Chronic");
        assertEquals("Chronic", accessor.getDisplay().orElse(null));

        // clearing the value falls back to the empty branch
        concept.setDisplay("");
        assertThat(accessor.getDisplay(), is(equalTo(Optional.empty())));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsPresentOptionalWhenCodeIsSet() {
        // the accessor exposes the code as a String (see its Optional<String> signature)
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode(CODE);
        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(concept);

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
        assertThat(accessor.getCode(), is(equalTo(Optional.of(CODE))));
    }

    @Test
    public void getCodeReturnsEmptyOptionalWhenCodeIsAbsent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(concept);

        assertFalse(concept.hasCode());
        assertThat(accessor.getCode(), is(equalTo(Optional.empty())));
    }

    @Test
    public void getCodeDoesNotDependOnADisplayBeingPresent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay(DISPLAY);
        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(concept);

        assertTrue(accessor.getDisplay().isPresent());
        assertFalse("display must not leak into the code branch", accessor.getCode().isPresent());
        assertThat(accessor.getCode(), is(equalTo(Optional.empty())));
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void getPropertyReturnsEmptyImmutableListWhenThereAreNoProperties() {
        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(new ConceptDefinitionComponent());

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertNotNull(properties);
        assertTrue(properties.isEmpty());
        assertEquals(ImmutableList.of(), properties);

        // the caller must not be able to corrupt the accessor's state
        try {
            properties.add(null);
            fail("getProperty() must hand out an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected - ImmutableList refuses modification
        }
    }

    @Test
    public void getPropertyRequiresACache() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.addProperty(new ConceptPropertyComponent());
        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(concept);

        try {
            accessor.getProperty();
            fail("every wrapped property is resolved through the cache, so a missing cache must fail");
        } catch (NullPointerException expected) {
            // the accessor never instantiates accessors itself, it always delegates to the cache
        }
    }

    // ------------------------------------------------------------------
    // getChildConcept()
    // ------------------------------------------------------------------

    @Test
    public void getChildConceptReturnsEmptyImmutableListWhenThereAreNoChildConcepts() {
        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(new ConceptDefinitionComponent());

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertNotNull(children);
        assertTrue(children.isEmpty());
        assertEquals(ImmutableList.of(), children);

        try {
            children.add(null);
            fail("getChildConcept() must hand out an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected - ImmutableList refuses modification
        }
    }

    @Test
    public void getChildConceptRequiresACache() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.addConcept(new ConceptDefinitionComponent());
        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(concept);

        try {
            accessor.getChildConcept();
            fail("every wrapped child concept is resolved through the cache, "
                    + "so a missing cache must fail");
        } catch (NullPointerException expected) {
            // recursion is delegated to the cache, never done locally
        }
    }

    // ------------------------------------------------------------------
    // usage through the interface + value semantics
    // ------------------------------------------------------------------

    @Test
    public void accessorIsUsableThroughIConceptDefinitionComponentAccessor() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay(DISPLAY);
        concept.setCode(CODE);

        IConceptDefinitionComponentAccessor accessor =
                new ConceptDefinitionComponentAccessorR4B(NO_CACHE, concept);

        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
        assertEquals(Optional.of(CODE), accessor.getCode());
        assertTrue(accessor.getProperty().isEmpty());
        assertTrue(accessor.getChildConcept().isEmpty());
    }

    @Test
    public void equalsAndHashCodeAreDerivedFromTheWrappedConcept() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode(CODE);
        ConceptDefinitionComponent otherConcept = new ConceptDefinitionComponent();
        otherConcept.setCode("195967001");

        ConceptDefinitionComponentAccessorR4B accessor = accessorWrapping(concept);

        assertEquals(accessor, accessor);                        // reflexive
        assertEquals(accessor, accessorWrapping(concept));       // same wrapped concept
        assertEquals(accessor.hashCode(), accessorWrapping(concept).hashCode());

        assertNotEquals(accessor, accessorWrapping(otherConcept));
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
    }
}
