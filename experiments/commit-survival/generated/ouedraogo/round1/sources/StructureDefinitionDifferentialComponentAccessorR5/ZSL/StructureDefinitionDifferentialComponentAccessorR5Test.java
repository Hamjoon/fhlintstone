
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
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR5}.
 */
public class StructureDefinitionDifferentialComponentAccessorR5Test {

    private TestAccessorCache cache;

    private StructureDefinitionDifferentialComponent differential;

    private StructureDefinitionDifferentialComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = new TestAccessorCache();
        this.differential = new StructureDefinitionDifferentialComponent();
        this.accessor = new StructureDefinitionDifferentialComponentAccessorR5(cache, differential);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Adds a new element definition component to the wrapped differential component and
     * registers a placeholder accessor for it in the test cache.
     */
    private StructureDefinition.ElementDefinitionComponent addElement(String path) {
        StructureDefinition.ElementDefinitionComponent element =
                new StructureDefinition.ElementDefinitionComponent();
        element.setPath(path);
        this.differential.addElement(element);
        this.cache.registerElementAccessor(element, Mockito.mock(IElementDefinitionAccessor.class));
        return element;
    }

    private IElementDefinitionAccessor accessorFor(StructureDefinition.ElementDefinitionComponent element) {
        return this.cache.lookupElementAccessor(element);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWrapperForGivenComponent() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof StructureDefinitionDifferentialComponentAccessorR5);
    }

    @Test
    public void testAccessorImplementsExpectedTypes() {
        assertTrue(accessor instanceof BackboneElementAccessorR5);
        assertTrue(accessor instanceof ElementAccessorR5);
        assertTrue(accessor instanceof BaseAccessorR5);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
    }

    @Test
    public void testConstructorWorksWithFreshComponent() {
        StructureDefinitionDifferentialComponent fresh = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR5 freshAccessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, fresh);

        assertNotNull(freshAccessor);
        assertFalse(fresh.hasElement());
        assertNotNull(freshAccessor.getElement());
        assertTrue(freshAccessor.getElement().isEmpty());
    }

    // ------------------------------------------------------------------
    // getElement() - no elements
    // ------------------------------------------------------------------

    @Test
    public void testGetElementWithoutElementsReturnsEmptyList() {
        assertFalse(differential.hasElement());

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertNotNull(result);
        assertThat(result, is(empty()));
        assertThat(result, hasSize(0));
        assertTrue(result instanceof ImmutableList);
    }

    @Test
    public void testGetElementWithoutElementsDoesNotQueryCache() {
        cache.reset();

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertThat(result, is(empty()));
        assertThat(cache.getRequestedModelObjects(), is(empty()));
        assertThat(cache.getRequestedAccessorTypes(), is(empty()));
    }

    @Test
    public void testGetElementWithoutElementsReturnsImmutableList() {
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        try {
            result.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected the returned list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getElement() - with elements
    // ------------------------------------------------------------------

    @Test
    public void testGetElementWithSingleElement() {
        StructureDefinition.ElementDefinitionComponent element = addElement("Patient.name");
        IElementDefinitionAccessor expected = accessorFor(element);
        assertNotNull(expected);
        cache.reset();

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertThat(result, hasSize(1));
        assertThat(result, contains(expected));
        assertSame(expected, result.get(0));
        assertNotSame(differential, element);
    }

    @Test
    public void testGetElementRequestsElementDefinitionAccessorsFromCache() {
        StructureDefinition.ElementDefinitionComponent element = addElement("Patient.gender");
        cache.reset();

        accessor.getElement();

        assertThat(cache.getRequestedModelObjects(), contains((Object) element));
        assertThat(cache.getRequestedAccessorTypes(),
                contains((Class<?>) IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementWithMultipleElementsPreservesOrder() {
        StructureDefinition.ElementDefinitionComponent first = addElement("Patient.identifier");
        StructureDefinition.ElementDefinitionComponent second = addElement("Patient.active");
        StructureDefinition.ElementDefinitionComponent third = addElement("Patient.birthDate");

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertThat(result, hasSize(3));
        assertThat(result, contains(
                accessorFor(first),
                accessorFor(second),
                accessorFor(third)));
        assertSame(accessorFor(first), result.get(0));
        assertSame(accessorFor(second), result.get(1));
        assertSame(accessorFor(third), result.get(2));
    }

    @Test
    public void testGetElementQueriesCacheOncePerElement() {
        StructureDefinition.ElementDefinitionComponent first = addElement("Observation.code");
        StructureDefinition.ElementDefinitionComponent second = addElement("Observation.value");
        cache.reset();

        accessor.getElement();

        assertThat(cache.getRequestedModelObjects(), contains((Object) first, (Object) second));
        assertThat(cache.getRequestedAccessorTypes(), contains(
                (Class<?>) IElementDefinitionAccessor.class,
                (Class<?>) IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementHandlesStructurallyIdenticalElements() {
        StructureDefinition.ElementDefinitionComponent first = addElement("Observation.value");

        StructureDefinition.ElementDefinitionComponent second =
                new StructureDefinition.ElementDefinitionComponent();
        second.setPath("Observation.value");
        differential.addElement(second);
        IElementDefinitionAccessor secondAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        cache.registerElementAccessor(second, secondAccessor);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertThat(result, hasSize(2));
        assertSame(accessorFor(first), result.get(0));
        assertSame(secondAccessor, result.get(1));
    }

    @Test
    public void testGetElementResultIsImmutableWhenElementsPresent() {
        addElement("Patient.id");

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        try {
            result.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected the returned list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetElementIsRepeatable() {
        StructureDefinition.ElementDefinitionComponent element = addElement("Patient.deceased");
        IElementDefinitionAccessor expected = accessorFor(element);

        ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> secondCall = accessor.getElement();

        assertEquals(firstCall, secondCall);
        assertThat(secondCall, hasSize(1));
        assertSame(expected, secondCall.get(0));
    }

    @Test
    public void testGetElementReflectsElementsAddedAfterWrapping() {
        assertThat(accessor.getElement(), is(empty()));

        StructureDefinition.ElementDefinitionComponent element = addElement("Patient.telecom");
        IElementDefinitionAccessor expected = accessorFor(element);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        assertThat(result, hasSize(1));
        assertSame(expected, result.get(0));
    }

    @Test
    public void testTwoAccessorsWrapIndependentComponents() {
        StructureDefinitionDifferentialComponent otherComponent = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR5 otherAccessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, otherComponent);

        StructureDefinition.ElementDefinitionComponent ownElement = addElement("Patient.name");

        StructureDefinition.ElementDefinitionComponent otherElement =
                new StructureDefinition.ElementDefinitionComponent();
        otherElement.setPath("Encounter.status");
        otherComponent.addElement(otherElement);
        IElementDefinitionAccessor otherElementAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        cache.registerElementAccessor(otherElement, otherElementAccessor);

        ImmutableList<IElementDefinitionAccessor> ownResult = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> otherResult = otherAccessor.getElement();

        assertThat(ownResult, hasSize(1));
        assertThat(otherResult, hasSize(1));
        assertSame(accessorFor(ownElement), ownResult.get(0));
        assertSame(otherElementAccessor, otherResult.get(0));
        assertNotSame(ownResult, otherResult);
    }

    // ------------------------------------------------------------------
    // inherited behaviour that must stay usable
    // ------------------------------------------------------------------

    @Test
    public void testToStringIsAvailable() {
        addElement("Patient.name");

        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // equals / hashCode contract (lombok @EqualsAndHashCode)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(accessor, accessor);
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("differential-component"));
    }

    @Test
    public void testHashCodeIsStable() {
        int firstHash = accessor.hashCode();
        int secondHash = accessor.hashCode();

        assertEquals(firstHash, secondHash);
    }

    @Test
    public void testEqualInstancesHaveSameHashCode() {
        StructureDefinitionDifferentialComponentAccessorR5 sameArguments =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, differential);

        if (accessor.equals(sameArguments)) {
            assertEquals(accessor.hashCode(), sameArguments.hashCode());
            assertEquals(sameArguments, accessor);
        } else {
            assertEquals(sameArguments, sameArguments);
        }
    }

    // ------------------------------------------------------------------
    // test support
    // ------------------------------------------------------------------

    /**
     * Minimal, deterministic {@link IAccessorCache} implementation used by these tests. It hands out
     * the accessors registered for the concrete model instances (identity based) and records every
     * request so that the interaction of the accessor with the cache can be verified.
     */
    private static final class TestAccessorCache implements IAccessorCache {

        private final Map<StructureDefinition.ElementDefinitionComponent, IElementDefinitionAccessor> elementAccessors =
                new IdentityHashMap<>();
        private final List<Object> requestedModelObjects = new ArrayList<>();
        private final List<Class<?>> requestedAccessorTypes = new ArrayList<>();

        void registerElementAccessor(
                StructureDefinition.ElementDefinitionComponent element,
                IElementDefinitionAccessor elementAccessor) {
            this.elementAccessors.put(element, elementAccessor);
        }

        IElementDefinitionAccessor lookupElementAccessor(StructureDefinition.ElementDefinitionComponent element) {
            return this.elementAccessors.get(element);
        }

        List<Object> getRequestedModelObjects() {
            return new ArrayList<>(requestedModelObjects);
        }

        List<Class<?>> getRequestedAccessorTypes() {
            return new ArrayList<>(requestedAccessorTypes);
        }

        void reset() {
            requestedModelObjects.clear();
            requestedAccessorTypes.clear();
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            requestedModelObjects.add(modelObject);
            if (modelObject instanceof StructureDefinition.ElementDefinitionComponent) {
                IElementDefinitionAccessor elementAccessor = elementAccessors
                        .get((StructureDefinition.ElementDefinitionComponent) modelObject);
                if (elementAccessor != null) {
                    return elementAccessor;
                }
            }
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            requestedModelObjects.add(modelObject);
            requestedAccessorTypes.add(accessorType);
            if (accessorType == IElementDefinitionAccessor.class
                    && modelObject instanceof StructureDefinition.ElementDefinitionComponent) {
                IElementDefinitionAccessor elementAccessor = elementAccessors
                        .get((StructureDefinition.ElementDefinitionComponent) modelObject);
                if (elementAccessor != null) {
                    return accessorType.cast(elementAccessor);
                }
            }
            return null;
        }
    }
}

