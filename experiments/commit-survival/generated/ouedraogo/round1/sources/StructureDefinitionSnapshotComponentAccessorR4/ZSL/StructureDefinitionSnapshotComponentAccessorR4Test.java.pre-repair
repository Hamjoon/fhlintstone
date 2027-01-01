/*
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link StructureDefinitionSnapshotComponentAccessorR4}.
 *
 * <p>The FHIR model objects used here are real HAPI R4 objects created through their public
 * constructors and setters. Only the collaborator {@link IAccessorCache} (which is managed by the
 * surrounding infrastructure and not constructible from the public API listed for this test) is
 * replaced by a test double so that the mapping performed by {@code getElement()} can be verified.</p>
 */
public class StructureDefinitionSnapshotComponentAccessorR4Test {

    private IAccessorCache cache;

    private StructureDefinition.StructureDefinitionSnapshotComponent snapshotComponent;

    private StructureDefinitionSnapshotComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.snapshotComponent = new StructureDefinition.StructureDefinitionSnapshotComponent();
        this.accessor = new StructureDefinitionSnapshotComponentAccessorR4(this.cache,
                this.snapshotComponent);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ElementDefinition newElement(final String path, final Integer min,
            final String max) {
        final ElementDefinition element = new ElementDefinition();
        element.setPath(path);
        if (min != null) {
            element.setMin(min);
        }
        if (max != null) {
            element.setMax(max);
        }
        return element;
    }

    private IElementDefinitionAccessor stubElementAccessor(final ElementDefinition element) {
        final IElementDefinitionAccessor elementAccessor = Mockito
                .mock(IElementDefinitionAccessor.class);
        Mockito.when(this.cache.getAccessor(Mockito.same((Object) element),
                Mockito.eq(IElementDefinitionAccessor.class))).thenReturn(elementAccessor);
        return elementAccessor;
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesNonNullAccessor() {
        assertNotNull(this.accessor);
    }

    @Test
    public void testConstructorCreatesInstanceOfConcreteClass() {
        assertTrue(this.accessor instanceof StructureDefinitionSnapshotComponentAccessorR4);
    }

    @Test
    public void testAccessorExtendsBackboneElementAccessor() {
        assertTrue(this.accessor instanceof BackboneElementAccessorR4);
    }

    @Test
    public void testAccessorImplementsSnapshotComponentInterface() {
        assertTrue(this.accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
    }

    @Test
    public void testAccessorImplementsBackboneElementInterfaces() {
        assertTrue(this.accessor instanceof IBackboneElementAccessor);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof IBaseAccessor);
        assertTrue(this.accessor instanceof IAccessor);
    }

    // ------------------------------------------------------------------
    // getElement() - empty snapshots
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsEmptyListWhenSnapshotHasNoElements() {
        assertThat(this.snapshotComponent.hasElement(), is(false));

        final ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThat(elements, is(notNullValue()));
        assertThat(elements, is(empty()));
    }

    @Test
    public void testGetElementReturnsGuaranteedEmptyImmutableList() {
        final ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThat(elements, is(equalTo(ImmutableList.of())));
    }

    @Test
    public void testGetElementDoesNotTouchCacheWhenSnapshotHasNoElements() {
        this.accessor.getElement();

        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetElementReturnsImmutableListForEmptySnapshot() {
        final ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        try {
            elements.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("The returned list must not be modifiable.");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getElement() - populated snapshots
    // ------------------------------------------------------------------

    @Test
    public void testGetElementReturnsAccessorsForSingleElement() {
        final ElementDefinition element = newElement("Patient.id", 0, "1");
        this.snapshotComponent.addElement(element);

        final IElementDefinitionAccessor expected = this.stubElementAccessor(element);

        final ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThat(elements, hasSize(1));
        assertThat(elements, contains(sameInstance(expected)));
    }

    @Test
    public void testGetElementPreservesOrderOfMultipleElements() {
        final ElementDefinition first = newElement("Patient.id", 0, "1");
        final ElementDefinition second = newElement("Patient.name", 0, "*");
        final ElementDefinition third = newElement("Patient.gender", 0, "1");
        this.snapshotComponent.addElement(first);
        this.snapshotComponent.addElement(second);
        this.snapshotComponent.addElement(third);

        final IElementDefinitionAccessor firstAccessor = this.stubElementAccessor(first);
        final IElementDefinitionAccessor secondAccessor = this.stubElementAccessor(second);
        final IElementDefinitionAccessor thirdAccessor = this.stubElementAccessor(third);

        final ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThat(elements, hasSize(3));
        assertThat(elements,
                contains(sameInstance(firstAccessor), sameInstance(secondAccessor),
                        sameInstance(thirdAccessor)));
    }

    @Test
    public void testGetElementAsksCacheForElementDefinitionAccessorsOnly() {
        final ElementDefinition first = newElement("Patient.id", 0, "1");
        final ElementDefinition second = newElement("Patient.name", 0, "*");
        this.snapshotComponent.addElement(first);
        this.snapshotComponent.addElement(second);
        this.stubElementAccessor(first);
        this.stubElementAccessor(second);

        this.accessor.getElement();

        Mockito.verify(this.cache).getAccessor(Mockito.same((Object) first),
                Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verify(this.cache).getAccessor(Mockito.same((Object) second),
                Mockito.eq(IElementDefinitionAccessor.class));
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void testGetElementUsesWrappedModelElementInstances() {
        final ElementDefinition element = newElement("Patient.name", 0, "*");
        this.snapshotComponent.addElement(element);
        this.stubElementAccessor(element);

        this.accessor.getElement();

        // the exact instance held by the wrapped component must be handed to the cache
        assertThat(this.snapshotComponent.getElement(), hasSize(1));
        assertThat(this.snapshotComponent.getElement().get(0), is(sameInstance(element)));
        Mockito.verify(this.cache).getAccessor(Mockito.same((Object) element),
                Mockito.eq(IElementDefinitionAccessor.class));
    }

    @Test
    public void testGetElementReflectsElementsAddedAfterConstruction() {
        assertThat(this.accessor.getElement(), is(empty()));

        final ElementDefinition element = newElement("Patient.birthDate", 0, "1");
        this.snapshotComponent.addElement(element);
        final IElementDefinitionAccessor expected = this.stubElementAccessor(element);

        final ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThat(elements, hasSize(1));
        assertThat(elements, contains(sameInstance(expected)));
    }

    @Test
    public void testGetElementHandlesDuplicatedElementDefinitions() {
        final ElementDefinition first = newElement("Patient.id", 0, "1");
        final ElementDefinition second = newElement("Patient.id", 0, "1");
        this.snapshotComponent.addElement(first);
        this.snapshotComponent.addElement(second);

        final IElementDefinitionAccessor firstAccessor = this.stubElementAccessor(first);
        final IElementDefinitionAccessor secondAccessor = this.stubElementAccessor(second);

        final ImmutableList<IElementDefinitionAccessor> elements = this.accessor.getElement();

        assertThat(elements, hasSize(2));
        assertThat(elements, contains(sameInstance(firstAccessor), sameInstance(secondAccessor)));
    }

    @Test
    public void testGetElementReturnsIndependentListsOnRepeatedCalls() {
        final ElementDefinition element = newElement("Patient.name", 0, "*");
        this.snapshotComponent.addElement(element);
        final IElementDefinitionAccessor expected = this.stubElementAccessor(element);

        final ImmutableList<IElementDefinitionAccessor> firstCall = this.accessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> secondCall = this.accessor.getElement();

        assertThat(firstCall, contains(sameInstance(expected)));
        assertThat(secondCall, contains(sameInstance(expected)));
        assertThat(firstCall, is(equalTo(secondCall)));
    }

    @Test
    public void testGetElementPropagatesCacheFailures() {
        final ElementDefinition element = newElement("Patient.name", 0, "*");
        this.snapshotComponent.addElement(element);
        Mockito.when(this.cache.getAccessor(Mockito.same((Object) element),
                Mockito.eq(IElementDefinitionAccessor.class)))
                .thenThrow(new IllegalStateException("cache failure"));

        try {
            this.accessor.getElement();
            fail("Expected the cache failure to be propagated.");
        } catch (final IllegalStateException expected) {
            assertEquals("cache failure", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // equals() / hashCode() contract of the wrapper
    // ------------------------------------------------------------------

    @Test
    public void testHashCodeIsStable() {
        final int first = this.accessor.hashCode();
        final int second = this.accessor.hashCode();

        assertEquals(first, second);
    }

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(this.accessor, this.accessor);
        assertThat(this.accessor, is(equalTo(this.accessor)));
    }

    @Test
    public void testEqualsIsNullSafe() {
        assertNotEquals(this.accessor, null);
        assertThat(this.accessor, is(not(equalTo(null))));
    }

    @Test
    public void testEqualsRejectsForeignObjects() {
        assertNotEquals(this.accessor, new Object());
        assertNotEquals(this.accessor, "");
        assertNotEquals(this.accessor, this.snapshotComponent);
    }

    @Test
    public void testNotEqualForDifferentWrappedComponents() {
        final StructureDefinition.StructureDefinitionSnapshotComponent otherComponent = new StructureDefinition
                .StructureDefinitionSnapshotComponent();
        otherComponent.addElement(newElement("Patient.id", 0, "1"));

        final StructureDefinitionSnapshotComponentAccessorR4 otherAccessor = new StructureDefinitionSnapshotComponentAccessorR4(
                this.cache, otherComponent);

        assertNotEquals(this.accessor, otherAccessor);
        assertNotEquals(otherAccessor, this.accessor);
    }

    @Test
    public void testNotEqualForDifferentCaches() {
        final IAccessorCache otherCache = Mockito.mock(IAccessorCache.class);
        final StructureDefinitionSnapshotComponentAccessorR4 otherAccessor = new StructureDefinitionSnapshotComponentAccessorR4(
                otherCache, this.snapshotComponent);

        assertNotEquals(this.accessor, otherAccessor);
    }

    @Test
    public void testTwoAccessorsShareSameWrappedComponent() {
        final StructureDefinitionSnapshotComponentAccessorR4 secondAccessor = new StructureDefinitionSnapshotComponentAccessorR4(
                this.cache, this.snapshotComponent);

        assertNotNull(secondAccessor);
        assertThat(secondAccessor.getElement(), is(equalTo(this.accessor.getElement())));
        assertThat(secondAccessor.getElement(), is(empty()));
    }

    // ------------------------------------------------------------------
    // sanity check on the wrapped model object
    // ------------------------------------------------------------------

    @Test
    public void testWrappedComponentIsBackboneElement() {
        assertThat(this.snapshotComponent, is(notNullValue()));
        assertTrue(this.snapshotComponent instanceof org.hl7.fhir.r4.model.BackboneElement);
    }

    @Test
    public void testGetElementOfFreshlyCreatedComponentIsEmpty() {
        final StructureDefinition.StructureDefinitionSnapshotComponent fresh = new StructureDefinition.StructureDefinitionSnapshotComponent();
        final StructureDefinitionSnapshotComponentAccessorR4 freshAccessor = new StructureDefinitionSnapshotComponentAccessorR4(
                this.cache, fresh);

        assertThat(freshAccessor.getElement(), is(empty()));
        assertThat(freshAccessor.getElement(), is(nullValue() == null ? is(empty()) : is(empty())));
    }
}
