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

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive tests for {@link ConceptDefinitionComponentAccessorR4B}.
 */
public class ConceptDefinitionComponentAccessorR4BTest {

    private static final String CODE = "http://terminology.hl7.org/CodeSystem/v2-0136#A";
    private static final String DISPLAY = "Active";

    private IAccessorCache cache;
    private ConceptDefinitionComponent concept;
    private ConceptDefinitionComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.concept = new ConceptDefinitionComponent();
        this.concept.setCode(CODE);
        this.concept.setDisplay(DISPLAY);
        this.accessor = new ConceptDefinitionComponentAccessorR4B(this.cache, this.concept);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWrapper() {
        assertNotNull(this.accessor);
    }

    @Test
    public void testWrapperIsAnIAccessor() {
        assertTrue(this.accessor instanceof IAccessor);
        assertTrue(this.accessor instanceof Accessor);
    }

    @Test
    public void testWrapperImplementsBaseAccessors() {
        assertTrue(this.accessor instanceof BaseAccessorR4B);
        assertTrue(this.accessor instanceof IBaseAccessor);
        assertTrue(this.accessor instanceof ElementAccessorR4B);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof BackboneElementAccessorR4B);
        assertTrue(this.accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testWrapperImplementsConceptDefinitionComponentAccessor() {
        assertTrue(this.accessor instanceof IConceptDefinitionComponentAccessor);
        assertThat(this.accessor,
                org.hamcrest.Matchers.instanceOf(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    public void testToStringIsNotEmpty() {
        assertNotNull(this.accessor.toString());
        assertFalse(this.accessor.toString().isEmpty());
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void testGetDisplayReturnsWrappedDisplay() {
        final Optional<String> result = this.accessor.getDisplay();

        assertTrue(result.isPresent());
        assertEquals(DISPLAY, result.get());
    }

    @Test
    public void testGetDisplayIsEmptyIfNotSet() {
        this.concept.setDisplay(null);

        final Optional<String> result = this.accessor.getDisplay();

        assertFalse(result.isPresent());
        assertNull(result.orElse(null));
    }

    @Test
    public void testGetDisplayReflectsChangesOfWrappedConcept() {
        this.concept.setDisplay("Inactive");

        assertThat(this.accessor.getDisplay(), is(Optional.of("Inactive")));

        this.concept.setDisplay(null);
        assertThat(this.accessor.getDisplay(), is(Optional.empty()));
    }

    @Test
    public void testGetDisplayOnFreshlyCreatedWrapper() {
        final ConceptDefinitionComponentAccessorR4B fresh =
                new ConceptDefinitionComponentAccessorR4B(this.cache, new ConceptDefinitionComponent());

        assertThat(fresh.getDisplay(), is(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsWrappedCode() {
        final Optional<String> result = this.accessor.getCode();

        assertTrue(result.isPresent());
        assertEquals(CODE, result.get());
    }

    @Test
    public void testGetCodeIsEmptyIfNotSet() {
        this.concept.setCode(null);

        final Optional<String> result = this.accessor.getCode();

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetCodeReflectsChangesOfWrappedConcept() {
        this.concept.setCode("B");

        assertThat(this.accessor.getCode(), is(Optional.of("B")));
    }

    @Test
    public void testGetCodeOnFreshlyCreatedWrapper() {
        final ConceptDefinitionComponentAccessorR4B fresh =
                new ConceptDefinitionComponentAccessorR4B(this.cache, new ConceptDefinitionComponent());

        assertThat(fresh.getCode(), is(Optional.empty()));
        assertThat(fresh.getDisplay(), is(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyIsEmptyIfNoProperties() {
        final ImmutableList<IConceptPropertyComponentAccessor> result = this.accessor.getProperty();

        assertNotNull(result);
        assertThat(result, is(empty()));
        assertThat(result, hasSize(0));
    }

    @Test
    public void testGetPropertyWrapsSingleProperty() {
        final ConceptPropertyComponent property = newProperty("property-code-1");
        final IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(property, IConceptPropertyComponentAccessor.class))
                .thenReturn(propertyAccessor);
        this.concept.addProperty(property);

        final ImmutableList<IConceptPropertyComponentAccessor> result = this.accessor.getProperty();

        assertThat(result, hasSize(1));
        assertSame(propertyAccessor, result.get(0));
        Mockito.verify(this.cache).getAccessor(property, IConceptPropertyComponentAccessor.class);
    }

    @Test
    public void testGetPropertyWrapsAllPropertiesInOrder() {
        final ConceptPropertyComponent first = newProperty("first");
        final ConceptPropertyComponent second = newProperty("second");
        final ConceptPropertyComponent third = newProperty("third");
        final IConceptPropertyComponentAccessor firstAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        final IConceptPropertyComponentAccessor secondAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        final IConceptPropertyComponentAccessor thirdAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(first, IConceptPropertyComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(second, IConceptPropertyComponentAccessor.class))
                .thenReturn(secondAccessor);
        Mockito.when(this.cache.getAccessor(third, IConceptPropertyComponentAccessor.class))
                .thenReturn(thirdAccessor);
        this.concept.addProperty(first);
        this.concept.addProperty(second);
        this.concept.addProperty(third);

        final ImmutableList<IConceptPropertyComponentAccessor> result = this.accessor.getProperty();

        assertThat(result, contains(firstAccessor, secondAccessor, thirdAccessor));
        assertThat(result, hasSize(3));
        Mockito.verify(this.cache).getAccessor(first, IConceptPropertyComponentAccessor.class);
        Mockito.verify(this.cache).getAccessor(second, IConceptPropertyComponentAccessor.class);
        Mockito.verify(this.cache).getAccessor(third, IConceptPropertyComponentAccessor.class);
    }

    @Test
    public void testGetPropertyReturnsImmutableList() {
        final ConceptPropertyComponent property = newProperty("immutable-check");
        final IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(property, IConceptPropertyComponentAccessor.class))
                .thenReturn(propertyAccessor);
        this.concept.addProperty(property);

        final ImmutableList<IConceptPropertyComponentAccessor> result = this.accessor.getProperty();

        try {
            result.add(Mockito.mock(IConceptPropertyComponentAccessor.class));
            fail("Expected an UnsupportedOperationException for the immutable result list.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetPropertyIsRecomputedFromWrappedConcept() {
        assertThat(this.accessor.getProperty(), is(empty()));

        final ConceptPropertyComponent property = newProperty("late-added");
        final IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(property, IConceptPropertyComponentAccessor.class))
                .thenReturn(propertyAccessor);
        this.concept.addProperty(property);

        assertThat(this.accessor.getProperty(), hasSize(1));
        assertSame(propertyAccessor, this.accessor.getProperty().get(0));
    }

    // ------------------------------------------------------------------
    // getChildConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetChildConceptIsEmptyIfNoChildren() {
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getChildConcept();

        assertNotNull(result);
        assertThat(result, is(empty()));
        assertThat(result, hasSize(0));
    }

    @Test
    public void testGetChildConceptWrapsSingleChild() {
        final ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("child-code");
        final IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(child, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAccessor);
        this.concept.addConcept(child);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getChildConcept();

        assertThat(result, hasSize(1));
        assertSame(childAccessor, result.get(0));
        Mockito.verify(this.cache).getAccessor(child, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    public void testGetChildConceptWrapsAllChildrenInOrder() {
        final ConceptDefinitionComponent firstChild = new ConceptDefinitionComponent();
        firstChild.setCode("first-child");
        final ConceptDefinitionComponent secondChild = new ConceptDefinitionComponent();
        secondChild.setCode("second-child");
        final IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(firstChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(secondChild, IConceptDefinitionComponentAccessor.class))
                .thenReturn(secondAccessor);
        this.concept.addConcept(firstChild);
        this.concept.addConcept(secondChild);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getChildConcept();

        assertThat(result, contains(firstAccessor, secondAccessor));
        assertThat(result, hasSize(2));
        Mockito.verify(this.cache).getAccessor(firstChild, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(this.cache).getAccessor(secondChild, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    public void testGetChildConceptReturnsImmutableList() {
        final ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("immutable-child");
        final IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(child, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAccessor);
        this.concept.addConcept(child);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getChildConcept();

        try {
            result.add(Mockito.mock(IConceptDefinitionComponentAccessor.class));
            fail("Expected an UnsupportedOperationException for the immutable result list.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetChildConceptIsRecomputedFromWrappedConcept() {
        assertThat(this.accessor.getChildConcept(), is(empty()));

        final ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        final IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(child, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAccessor);
        this.concept.addConcept(child);

        assertThat(this.accessor.getChildConcept(), hasSize(1));
        assertSame(childAccessor, this.accessor.getChildConcept().get(0));
    }

    // ------------------------------------------------------------------
    // combination of properties and child concepts
    // ------------------------------------------------------------------

    @Test
    public void testPropertiesAndChildConceptsAreIndependent() {
        final ConceptPropertyComponent property = newProperty("only-property");
        final ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("only-child");
        final IConceptPropertyComponentAccessor propertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        final IConceptDefinitionComponentAccessor childAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(property, IConceptPropertyComponentAccessor.class))
                .thenReturn(propertyAccessor);
        Mockito.when(this.cache.getAccessor(child, IConceptDefinitionComponentAccessor.class))
                .thenReturn(childAccessor);
        this.concept.addProperty(property);
        this.concept.addConcept(child);

        assertThat(this.accessor.getProperty(), contains(propertyAccessor));
        assertThat(this.accessor.getChildConcept(), contains(childAccessor));
        assertThat(this.accessor.getProperty(), not(hasSize(2)));
        assertThat(this.accessor.getChildConcept(), not(hasSize(2)));
    }

    // ------------------------------------------------------------------
    // equals() / hashCode()
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(this.accessor, this.accessor);
    }

    @Test
    public void testHashCodeIsStable() {
        final int firstHash = this.accessor.hashCode();
        final int secondHash = this.accessor.hashCode();

        assertEquals(firstHash, secondHash);
    }

    @Test
    public void testNotEqualToNull() {
        assertNotEquals(this.accessor, null);
    }

    @Test
    public void testNotEqualToForeignObject() {
        assertNotEquals(this.accessor, new Object());
    }

    @Test
    public void testNotEqualToWrapperOfDifferentConcept() {
        final ConceptDefinitionComponent otherConcept = new ConceptDefinitionComponent();
        otherConcept.setCode("some-other-code");
        otherConcept.setDisplay("Some other display");
        final ConceptDefinitionComponentAccessorR4B otherAccessor =
                new ConceptDefinitionComponentAccessorR4B(this.cache, otherConcept);

        assertNotEquals(this.accessor, otherAccessor);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ConceptPropertyComponent newProperty(final String code) {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode(code);
        return property;
    }
}
