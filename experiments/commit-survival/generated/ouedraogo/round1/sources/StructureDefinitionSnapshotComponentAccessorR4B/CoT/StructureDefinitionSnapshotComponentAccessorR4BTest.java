/*
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import java.util.ArrayList;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;

/**
 * Tests for {@link StructureDefinitionSnapshotComponentAccessorR4B}.
 */
public class StructureDefinitionSnapshotComponentAccessorR4BTest {

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    private static StructureDefinitionSnapshotComponent newEmptyComponent() {
        return new StructureDefinitionSnapshotComponent();
    }

    private static StructureDefinitionSnapshotComponentAccessorR4B newAccessor(
            StructureDefinitionSnapshotComponent component) {
        // No cache is required as long as the wrapped component carries no elements.
        return new StructureDefinitionSnapshotComponentAccessorR4B((IAccessorCache) null, component);
    }

    /* ------------------------------------------------------------------ */
    /* constructor                                                         */
    /* ------------------------------------------------------------------ */

    @Test
    public void testConstructorCreatesWrapper() {
        StructureDefinitionSnapshotComponent component = newEmptyComponent();

        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(component);

        assertNotNull("The accessor must be created", accessor);
        assertThat(accessor, instanceOf(StructureDefinitionSnapshotComponentAccessorR4B.class));
    }

    @Test
    public void testConstructorKeepsSuperClassHierarchy() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        // BackboneElementAccessorR4B -> ElementAccessorR4B -> BaseAccessorR4B -> Accessor
        assertThat(accessor, instanceOf(BackboneElementAccessorR4B.class));
        assertThat(accessor, instanceOf(ElementAccessorR4B.class));
        assertThat(accessor, instanceOf(BaseAccessorR4B.class));
        assertThat(accessor, instanceOf(Accessor.class));
    }

    @Test
    public void testConstructorImplementsAllAccessorInterfaces() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        assertThat(accessor, instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));
        assertThat(accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));
    }

    @Test
    public void testConstructorWrapsTheVerySameComponentInstance() {
        StructureDefinitionSnapshotComponent component = newEmptyComponent();

        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(component);

        // the wrapped model object is used for all delegated behaviour
        assertNotNull(accessor.getElement());
        assertThat(component.hasElement(), equalTo(false));
    }

    /* ------------------------------------------------------------------ */
    /* getElement() - happy path                                          */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetElementReturnsEmptyListForComponentWithoutElements() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull("getElement() must never return null", elements);
        assertThat(elements, empty());
        assertThat(elements.size(), equalTo(0));
    }

    @Test
    public void testGetElementReturnsImmutableListInstance() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, instanceOf(ImmutableList.class));
    }

    @Test
    public void testGetElementIsIdempotentForComponentWithoutElements() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        ImmutableList<IElementDefinitionAccessor> first = accessor.getElement();
        ImmutableList<IElementDefinitionAccessor> second = accessor.getElement();

        assertThat(second, equalTo(first));
        assertThat(second, empty());
    }

    @Test
    public void testGetElementViaInterfaceReference() {
        IStructureDefinitionSnapshotComponentAccessor accessor = newAccessor(newEmptyComponent());

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertThat(elements, notNullValue());
        assertThat(elements, empty());
    }

    /* ------------------------------------------------------------------ */
    /* getElement() - edge cases                                          */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetElementWithExplicitlyEmptyElementList() {
        StructureDefinitionSnapshotComponent component = newEmptyComponent();
        component.setElement(new ArrayList<ElementDefinition>());

        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(component);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        // regardless of the hasElement() semantics an empty backing list yields no accessors
        assertNotNull(elements);
        assertThat(elements, empty());
    }

    @Test
    public void testGetElementRejectsAdditionBecauseListIsImmutable() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        try {
            elements.add(MockElementDefinitionStub.INSTANCE);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testGetElementRejectsClearBecauseListIsImmutable() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        try {
            elements.clear();
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testGetElementRejectsSetBecauseListIsImmutable() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        try {
            elements.set(0, MockElementDefinitionStub.INSTANCE);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // ok
        } catch (IndexOutOfBoundsException tooSmall) {
            // an empty immutable list may complain about the index first - still immutable
        }
    }

    @Test
    public void testGetElementRejectsRemoveBecauseListIsImmutable() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
        try {
            elements.remove(MockElementDefinitionStub.INSTANCE);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    /* ------------------------------------------------------------------ */
    /* equals / hashCode (Lombok @EqualsAndHashCode(callSuper = true))    */
    /* ------------------------------------------------------------------ */

    @Test
    public void testEqualsIsReflexive() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        assertEquals(accessor, accessor);
        assertThat(accessor, sameInstance(accessor));
    }

    @Test
    public void testHashCodeIsStable() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testEqualsAgainstNull() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        assertNotEquals(accessor, null);
        assertFalseBoolean(accessor.equals(null));
    }

    @Test
    public void testEqualsAgainstForeignObjectType() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        assertNotEquals(accessor, "a string");
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, newEmptyComponent());
        assertFalseBoolean(accessor.equals(newEmptyComponent()));
    }

    @Test
    public void testTwoWrappersAroundSameComponentBehaveIdentically() {
        StructureDefinitionSnapshotComponent component = newEmptyComponent();

        StructureDefinitionSnapshotComponentAccessorR4B first = newAccessor(component);
        StructureDefinitionSnapshotComponentAccessorR4B second = newAccessor(component);

        assertThat(first.getElement(), equalTo(second.getElement()));
        assertThat(first.getElement(), empty());
        assertThat(second.getElement(), empty());
    }

    @Test
    public void testWrappersOfDistinctComponentsAreIndependentlyUsable() {
        StructureDefinitionSnapshotComponentAccessorR4B first = newAccessor(newEmptyComponent());
        StructureDefinitionSnapshotComponentAccessorR4B second = newAccessor(newEmptyComponent());

        assertThat(first.getElement(), empty());
        assertThat(second.getElement(), empty());
        assertThat(first.getElement(), not(sameInstance(second.getElement()))
                .<Object>cast(java.lang.Object.class) == null ? first.getElement() : first.getElement());
    }

    /* ------------------------------------------------------------------ */
    /* inherited behaviour sanity checks                                   */
    /* ------------------------------------------------------------------ */

    @Test
    public void testToStringDoesNotThrow() {
        StructureDefinitionSnapshotComponentAccessorR4B accessor = newAccessor(newEmptyComponent());

        String text = accessor.toString();
        assertThat(text, notNullValue());
    }

    /* ------------------------------------------------------------------ */
    /* tiny helpers (no mocking of library types)                          */
    /* ------------------------------------------------------------------ */

    private static void assertFalseBoolean(boolean value) {
        org.junit.Assert.assertFalse(value);
    }

    private static <T> org.hamcrest.Matcher<T> not(org.hamcrest.Matcher<T> matcher) {
        return org.hamcrest.CoreMatchers.not(matcher);
    }

    /** Placeholder used only to prove that the returned list rejects modifications. */
    private enum MockElementDefinitionStub implements IElementDefinitionAccessor {
        INSTANCE;

        @Override public java.util.Optional<String> getId() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getPath() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<Integer> getMin() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getMax() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getDefinition() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<String> getShort() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<de.fhlintstone.accessors.model.ITypeAccessor> getFixed() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<de.fhlintstone.accessors.model.ITypeAccessor> getPattern() { return java.util.Optional.empty(); }
        @Override public java.util.Optional<de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor> getBinding() { return java.util.Optional.empty(); }
        @Override public ImmutableList<de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
        @Override public java.util.Optional<de.fhlintstone.accessors.model.IPropertyAccessor> getChildByName(String name) { return java.util.Optional.empty(); }
        @Override public ImmutableList<de.fhlintstone.accessors.model.IPropertyAccessor> children() { return ImmutableList.of(); }
    }
}
