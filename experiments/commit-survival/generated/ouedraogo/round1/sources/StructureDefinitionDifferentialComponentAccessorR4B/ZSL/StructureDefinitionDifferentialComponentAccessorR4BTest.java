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

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link StructureDefinitionDifferentialComponentAccessorR4B}.
 */
public class StructureDefinitionDifferentialComponentAccessorR4BTest {

    private IAccessorCache cache;
    private StructureDefinitionDifferentialComponent differentialComponent;
    private StructureDefinitionDifferentialComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.differentialComponent = new StructureDefinitionDifferentialComponent();
        this.accessor = new StructureDefinitionDifferentialComponentAccessorR4B(this.cache,
                this.differentialComponent);
    }

    /**
     * Creates a simple element definition with the given id and path.
     */
    private static ElementDefinition createElementDefinition(final String id, final String path) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        elementDefinition.setPath(path);
        return elementDefinition;
    }

    /**
     * Stubs the cache to return a fresh element definition accessor for the given element.
     */
    private IElementDefinitionAccessor stubAccessorFor(final ElementDefinition elementDefinition) {
        final IElementDefinitionAccessor elementDefinitionAccessor =
                Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.same(elementDefinition),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(elementDefinitionAccessor);
        return elementDefinitionAccessor;
    }

    @Test
    public void testConstructorShouldCreateWrapper() {
        final StructureDefinitionDifferentialComponent component =
                new StructureDefinitionDifferentialComponent();
        final StructureDefinitionDifferentialComponentAccessorR4B wrapper =
                new StructureDefinitionDifferentialComponentAccessorR4B(this.cache, component);

        assertNotNull(wrapper);
        assertFalse(component.hasElement());
        assertThat(wrapper.getElement(), Matchers.empty());
    }

    @Test
    public void testConstructorShouldAcceptNullCache() {
        final StructureDefinitionDifferentialComponent component =
                new StructureDefinitionDifferentialComponent();
        final StructureDefinitionDifferentialComponentAccessorR4B wrapper =
                new StructureDefinitionDifferentialComponentAccessorR4B(null, component);

        assertNotNull(wrapper);
        assertThat(wrapper.getElement(), Matchers.empty());
    }

    @Test
    public void testWrapperShouldImplementExpectedInterfaces() {
        assertTrue(this.accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue(this.accessor instanceof IBackboneElementAccessor);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof IBaseAccessor);
        assertTrue(this.accessor instanceof IAccessor);
        assertTrue(this.accessor instanceof BackboneElementAccessorR4B);
        assertTrue(this.accessor instanceof ElementAccessorR4B);
    }

    @Test
    public void testGetElementShouldBeAvailableThroughInterface() {
        final IStructureDefinitionDifferentialComponentAccessor interfaceAccessor = this.accessor;
        assertNotNull(interfaceAccessor.getElement());
        assertThat(interfaceAccessor.getElement(), Matchers.empty());
    }

    @Test
    public void testGetElementShouldReturnEmptyListIfComponentHasNoElements() {
        assertFalse(this.differentialComponent.hasElement());

        final List<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertNotNull(result);
        assertThat(result, Matchers.empty());
        Mockito.verify(this.cache, Mockito.never()).getAccessor(Mockito.any(),
                Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementShouldMapSingleElement() {
        final ElementDefinition elementDefinition =
                createElementDefinition("Patient.name", "Patient.name");
        this.differentialComponent.addElement(elementDefinition);
        final IElementDefinitionAccessor expected = stubAccessorFor(elementDefinition);

        final List<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(result, Matchers.contains(expected));
    }

    @Test
    public void testGetElementShouldMapAllElementsInOrder() {
        final ElementDefinition first = createElementDefinition("Patient.name", "Patient.name");
        final ElementDefinition second = createElementDefinition("Patient.gender", "Patient.gender");
        final ElementDefinition third = createElementDefinition("Patient.birthDate",
                "Patient.birthDate");
        this.differentialComponent.addElement(first);
        this.differentialComponent.addElement(second);
        this.differentialComponent.addElement(third);

        final IElementDefinitionAccessor firstAccessor = stubAccessorFor(first);
        final IElementDefinitionAccessor secondAccessor = stubAccessorFor(second);
        final IElementDefinitionAccessor thirdAccessor = stubAccessorFor(third);

        final List<IElementDefinitionAccessor> result = this.accessor.getElement();

        assertThat(result, Matchers.contains(firstAccessor, secondAccessor, thirdAccessor));
        assertEquals(3, result.size());
    }

    @Test
    public void testGetElementShouldRequestAccessorsFromCache() {
        final ElementDefinition first = createElementDefinition("a", "a");
        final ElementDefinition second = createElementDefinition("b", "b");
        this.differentialComponent.addElement(first);
        this.differentialComponent.addElement(second);
        stubAccessorFor(first);
        stubAccessorFor(second);

        this.accessor.getElement();

        final ArgumentCaptor<Object> modelCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(this.cache, Mockito.times(2)).getAccessor(modelCaptor.capture(),
                Mockito.eq(IElementDefinitionAccessor.class));
        assertEquals(2, modelCaptor.getAllValues().size());
        assertSame(first, modelCaptor.getAllValues().get(0));
        assertSame(second, modelCaptor.getAllValues().get(1));
    }

    @Test
    public void testGetElementShouldReflectElementsAddedAfterWrapping() {
        assertThat(this.accessor.getElement(), Matchers.empty());

        final ElementDefinition elementDefinition =
                createElementDefinition("Observation.value", "Observation.value[x]");
        this.differentialComponent.addElement(elementDefinition);
        final IElementDefinitionAccessor expected = stubAccessorFor(elementDefinition);

        assertThat(this.accessor.getElement(), Matchers.contains(expected));
    }

    @Test
    public void testGetElementShouldReturnStableResultOnRepeatedCalls() {
        final ElementDefinition elementDefinition =
                createElementDefinition("Group.member", "Group.member");
        this.differentialComponent.addElement(elementDefinition);
        final IElementDefinitionAccessor expected = stubAccessorFor(elementDefinition);

        final List<IElementDefinitionAccessor> firstCall = this.accessor.getElement();
        final List<IElementDefinitionAccessor> secondCall = this.accessor.getElement();

        assertEquals(firstCall, secondCall);
        assertThat(firstCall, Matchers.contains(expected));
    }

    @Test
    public void testGetElementShouldReturnImmutableList() {
        final ElementDefinition elementDefinition =
                createElementDefinition("Patient.id", "Patient.id");
        this.differentialComponent.addElement(elementDefinition);
        stubAccessorFor(elementDefinition);

        final List<IElementDefinitionAccessor> result = this.accessor.getElement();

        try {
            result.add(null);
            fail("Expected the returned list to be immutable.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testEqualsShouldBeReflexive() {
        assertEquals(this.accessor, this.accessor);
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
    }

    @Test
    public void testEqualsShouldReturnFalseForNull() {
        assertNotEquals(this.accessor, null);
    }

    @Test
    public void testEqualsShouldReturnFalseForDifferentType() {
        assertNotEquals(this.accessor, "not-an-accessor");
    }

    @Test
    public void testEqualsShouldReturnFalseForOtherComponent() {
        final StructureDefinitionDifferentialComponent otherComponent =
                new StructureDefinitionDifferentialComponent();
        otherComponent.addElement(createElementDefinition("Patient.active", "Patient.active"));

        final StructureDefinitionDifferentialComponentAccessorR4B otherAccessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(this.cache, otherComponent);

        assertNotEquals(this.accessor, otherAccessor);
        assertNotEquals(otherAccessor, this.accessor);
        assertEquals(otherAccessor, otherAccessor);
    }

    @Test
    public void testHashCodeShouldBeStable() {
        final int firstHash = this.accessor.hashCode();
        final int secondHash = this.accessor.hashCode();

        assertEquals(firstHash, secondHash);
    }
}
