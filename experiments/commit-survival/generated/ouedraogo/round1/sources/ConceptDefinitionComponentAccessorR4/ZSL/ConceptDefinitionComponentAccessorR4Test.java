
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

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent.ConceptPropertyComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptDefinitionComponentAccessorR4}.
 */
public class ConceptDefinitionComponentAccessorR4Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ConceptDefinitionComponent newConcept(final String code, final String display) {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        if (code != null) {
            concept.setCode(code);
        }
        if (display != null) {
            concept.setDisplay(display);
        }
        return concept;
    }

    private static ConceptPropertyComponent newProperty(final String system, final String code) {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        if (system != null) {
            property.setSystem(system);
        }
        if (code != null) {
            property.setCode(code);
        }
        return property;
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWrapperForTheGivenConcept() {
        final ConceptDefinitionComponent concept = newConcept("code-a", "Display A");

        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        assertNotNull(accessor);
        assertTrue("accessor must implement IConceptDefinitionComponentAccessor",
                accessor instanceof IConceptDefinitionComponentAccessor);
        assertTrue("accessor must be a BackboneElementAccessorR4",
                accessor instanceof BackboneElementAccessorR4);
        assertTrue("accessor must be an ElementAccessorR4",
                accessor instanceof ElementAccessorR4);
        assertTrue("accessor must be a BaseAccessorR4",
                accessor instanceof BaseAccessorR4);
        assertTrue("accessor must be an IAccessor",
                accessor instanceof de.fhlintstone.accessors.IAccessor);
    }

    @Test
    public void testConstructorAcceptsCompletelyEmptyConcept() {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        assertNotNull(accessor);
        assertFalse(accessor.getDisplay().isPresent());
        assertFalse(accessor.getCode().isPresent());
        assertThat(accessor.getProperty(), hasSize(0));
        assertThat(accessor.getChildConcept(), hasSize(0));
    }

    @Test
    public void testToStringIsSupported() {
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept("code-a", "Display A"));

        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void testGetDisplayReturnsValueIfPresent() {
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept("code-a", "Alpha Concept"));

        final Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals("Alpha Concept", display.get());
    }

    @Test
    public void testGetDisplayReturnsEmptyOptionalIfNotPresent() {
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept("code-a", null));

        final Optional<String> display = accessor.getDisplay();

        assertNotNull(display);
        assertFalse("display must be absent", display.isPresent());
    }

    @Test
    public void testGetDisplayReturnsEmptyStringIfExplicitlySet() {
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept("code-a", ""));

        final Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals("", display.get());
    }

    @Test
    public void testGetDisplayPreservesSpecialCharacters() {
        final String display = "Ärger mit \"Anführungszeichen\" \n\t und Unicode: äöüß – …";
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept("code-a", display));

        assertThat(accessor.getDisplay().get(), org.hamcrest.Matchers.is(display));
    }

    @Test
    public void testGetDisplayReflectsLaterChangesOfTheWrappedConcept() {
        final ConceptDefinitionComponent concept = newConcept("code-a", null);
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        assertFalse(accessor.getDisplay().isPresent());

        concept.setDisplay("later display");

        assertTrue(accessor.getDisplay().isPresent());
        assertEquals("later display", accessor.getDisplay().get());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsValueIfPresent() {
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept("code-a", "Display A"));

        final Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals("code-a", code.get());
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalIfNotPresent() {
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept(null, "Display A"));

        final Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertFalse("code must be absent", code.isPresent());
    }

    @Test
    public void testGetCodePreservesSpecialCharacters() {
        final String code = "urn:oid:1.2.276.0.7635...#special chars/with-slashes";
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept(code, null));

        assertThat(accessor.getCode().get(), org.hamcrest.Matchers.is(code));
    }

    @Test
    public void testGetCodeReflectsLaterChangesOfTheWrappedConcept() {
        final ConceptDefinitionComponent concept = newConcept(null, "Display A");
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        assertFalse(accessor.getCode().isPresent());

        concept.setCode("code-b");

        assertTrue(accessor.getCode().isPresent());
        assertEquals("code-b", accessor.getCode().get());
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyIsEmptyIfNoPropertiesAreDefined() {
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept("code-a", "Display A"));

        final List<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertNotNull(properties);
        assertThat(properties, hasSize(0));
        assertTrue(properties.isEmpty());
    }

    @Test
    public void testGetPropertyMapsEveryPropertyThroughTheCache() {
        final ConceptDefinitionComponent concept = newConcept("code-a", "Display A");
        final ConceptPropertyComponent first = newProperty("http://example.com/sys", "prop-1");
        final ConceptPropertyComponent second = newProperty("http://example.com/sys", "prop-2");
        concept.addProperty(first);
        concept.addProperty(second);

        final IConceptPropertyComponentAccessor firstAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        final IConceptPropertyComponentAccessor secondAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(first, IConceptPropertyComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(second, IConceptPropertyComponentAccessor.class))
                .thenReturn(secondAccessor);

        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        final ImmutableListHolder holder = new ImmutableListHolder(accessor.getProperty());

        assertThat(holder.list, hasSize(2));
        assertSame("first entry must be the accessor of the first property",
                firstAccessor, holder.list.get(0));
        assertSame("second entry must be the accessor of the second property",
                secondAccessor, holder.list.get(1));

        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptPropertyComponentAccessor.class));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetPropertyHandlesManyProperties() {
        final ConceptDefinitionComponent concept = newConcept("code-a", "Display A");
        for (int i = 0; i < 5; i++) {
            concept.addProperty(newProperty("http://example.com/sys", "prop-" + i));
        }

        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        assertThat(accessor.getProperty(), hasSize(5));
    }

    @Test
    public void testGetPropertyReturnsImmutableList() {
        final ConceptDefinitionComponent concept = newConcept("code-a", "Display A");
        concept.addProperty(newProperty("http://example.com/sys", "prop-1"));

        final IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(ConceptPropertyComponent.class),
                Mockito.eq(IConceptPropertyComponentAccessor.class))).thenReturn(propertyAccessor);

        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        final ImmutableListHolder holder = new ImmutableListHolder(accessor.getProperty());

        try {
            holder.list.add(Mockito.mock(IConceptPropertyComponentAccessor.class));
            fail("expected the property list to be immutable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetPropertyReturnsConsistentResultsOnRepeatedCalls() {
        final ConceptDefinitionComponent concept = newConcept("code-a", "Display A");
        concept.addProperty(newProperty("http://example.com/sys", "prop-1"));

        final IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(ConceptPropertyComponent.class),
                Mockito.eq(IConceptPropertyComponentAccessor.class))).thenReturn(propertyAccessor);

        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        final ImmutableListHolder first = new ImmutableListHolder(accessor.getProperty());
        final ImmutableListHolder second = new ImmutableListHolder(accessor.getProperty());

        assertThat(first.list, hasSize(1));
        assertEquals("repeated calls must deliver equivalent lists", first.list, second.list);
        assertNotSame("each call must deliver a new list instance", first.list, second.list);
        assertSame(propertyAccessor, first.list.get(0));
    }

    // ------------------------------------------------------------------
    // getChildConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetChildConceptIsEmptyIfNoChildConceptsAreDefined() {
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept("code-a", "Display A"));

        final List<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertNotNull(children);
        assertThat(children, hasSize(0));
        assertTrue(children.isEmpty());
    }

    @Test
    public void testGetChildConceptMapsEveryChildConceptThroughTheCache() {
        final ConceptDefinitionComponent concept = newConcept("parent", "Parent Concept");
        final ConceptDefinitionComponent childA = newConcept("child-a", "Child A");
        final ConceptDefinitionComponent childB = newConcept("child-b", "Child B");
        concept.addConcept(childA);
        concept.addConcept(childB);

        final IConceptDefinitionComponentAccessor childAAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor childBAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(childA, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAAccessor);
        Mockito.when(this.cache.getAccessor(childB, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childBAccessor);

        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        final ImmutableListHolder holder = new ImmutableListHolder(accessor.getChildConcept());

        assertThat(holder.list, hasSize(2));
        assertSame("first entry must be the accessor of the first child concept",
                childAAccessor, holder.list.get(0));
        assertSame("second entry must be the accessor of the second child concept",
                childBAccessor, holder.list.get(1));

        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void testGetChildConceptSupportsDeeplyNestedHierarchies() {
        final ConceptDefinitionComponent root = newConcept("root", "Root");
        final ConceptDefinitionComponent childA = newConcept("child-a", "Child A");
        final ConceptDefinitionComponent childB = newConcept("child-b", "Child B");
        final ConceptDefinitionComponent grandChildA1 = newConcept("child-a-1", "Child A 1");
        final ConceptDefinitionComponent grandChildA2 = newConcept("child-a-2", "Child A 2");

        childA.addConcept(grandChildA1);
        childA.addConcept(grandChildA2);
        childB.addConcept(newConcept("child-b-1", "Child B 1"));

        root.addConcept(childA);
        root.addConcept(childB);

        final ConceptDefinitionComponentAccessorR4 rootAccessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, root);

        assertThat(rootAccessor.getChildConcept(), hasSize(2));

        final IConceptDefinitionComponentAccessor childAAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(childA, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAAccessor);

        final ImmutableListHolder holder =
                new ImmutableListHolder(rootAccessor.getChildConcept());
        assertSame(childAAccessor, holder.list.get(0));

        // wrap the child manually and check that its own children are exposed
        final ConceptDefinitionComponentAccessorR4 childAccessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, childA);

        assertEquals("child-a", childAccessor.getCode().get());
        assertEquals("Child A", childAccessor.getDisplay().get());
        assertThat(childAccessor.getChildConcept(), hasSize(2));
        assertThat(childAccessor.getProperty(), hasSize(0));
    }

    @Test
    public void testGetChildConceptReturnsImmutableList() {
        final ConceptDefinitionComponent concept = newConcept("parent", "Parent Concept");
        concept.addConcept(newConcept("child-a", "Child A"));

        final IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(ConceptDefinitionComponent.class),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(childAccessor);

        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        final ImmutableListHolder holder = new ImmutableListHolder(accessor.getChildConcept());

        try {
            holder.list.add(Mockito.mock(IConceptDefinitionComponentAccessor.class));
            fail("expected the child concept list to be immutable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetChildConceptReturnsConsistentResultsOnRepeatedCalls() {
        final ConceptDefinitionComponent concept = newConcept("parent", "Parent Concept");
        concept.addConcept(newConcept("child-a", "Child A"));

        final IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.any(ConceptDefinitionComponent.class),
                Mockito.eq(IConceptDefinitionComponentAccessor.class))).thenReturn(childAccessor);

        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        final ImmutableListHolder first = new ImmutableListHolder(accessor.getChildConcept());
        final ImmutableListHolder second = new ImmutableListHolder(accessor.getChildConcept());

        assertThat(first.list, hasSize(1));
        assertEquals(first.list, second.list);
        assertNotSame(first.list, second.list);
    }

    // ------------------------------------------------------------------
    // combined behaviour
    // ------------------------------------------------------------------

    @Test
    public void testAllAccessorsWorkTogetherForAFullyPopulatedConcept() {
        final ConceptDefinitionComponent concept = newConcept("icd-10", "ICD-10");
        concept.addProperty(newProperty("http://terminology.hl7.org/CodeSystem/concept-property-type",
                "designation-use"));
        concept.addConcept(newConcept("A00", "Cholera"));
        concept.addConcept(newConcept("B01", "Viral hepatitis"));

        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, concept);

        assertEquals("icd-10", accessor.getCode().get());
        assertEquals("ICD-10", accessor.getDisplay().get());
        assertThat(accessor.getProperty(), hasSize(1));
        assertThat(accessor.getChildConcept(), hasSize(2));
    }

    @Test
    public void testTwoAccessorsWrappingDifferentConceptsAreIndependent() {
        final ConceptDefinitionComponent firstConcept = newConcept("code-a", "Display A");
        final ConceptDefinitionComponent secondConcept = newConcept("code-b", "Display B");

        final ConceptDefinitionComponentAccessorR4 firstAccessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, firstConcept);
        final ConceptDefinitionComponentAccessorR4 secondAccessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, secondConcept);

        assertEquals("code-a", firstAccessor.getCode().get());
        assertEquals("code-b", secondAccessor.getCode().get());
        assertEquals("Display A", firstAccessor.getDisplay().get());
        assertEquals("Display B", secondAccessor.getDisplay().get());
        assertNotEquals(firstAccessor, secondAccessor);
    }

    // ------------------------------------------------------------------
    // equals() / hashCode() contract
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept("code-a", "Display A"));

        final int firstHash = accessor.hashCode();

        assertEquals(accessor, accessor);
        assertEquals(firstHash, accessor.hashCode());
        assertEquals(accessor, accessor);
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(this.cache, newConcept("code-a", "Display A"));

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals("code-a"));
        assertFalse(accessor.equals(new ConceptDefinitionComponent()));
    }

    /**
     * Small holder that keeps the compiler happy while treating the returned lists as
     * {@code ? extends List<? extends ...}} types.
     */
    private static final class ImmutableListHolder {
        private final List<?> list;

        private ImmutableListHolder(final List<?> list) {
            this.list = list;
        }
    }
}
