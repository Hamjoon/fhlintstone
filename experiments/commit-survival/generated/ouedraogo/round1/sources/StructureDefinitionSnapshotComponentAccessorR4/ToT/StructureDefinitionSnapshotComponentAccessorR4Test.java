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
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link StructureDefinitionSnapshotComponentAccessorR4}.
 *
 * <p>The class under test exposes exactly two members: the constructor and
 * {@link StructureDefinitionSnapshotComponentAccessorR4#getElement()}. Every
 * model object used here is created through its real public constructor; no
 * interface of this library is mocked or reimplemented.</p>
 */
public class StructureDefinitionSnapshotComponentAccessorR4Test {

    /**
     * Typical use case for the constructor: the wrapper must expose the whole
     * accessor hierarchy it advertises, so callers can rely on the
     * {@code I...Accessor} contracts of every level.
     */
    @Test
    public void constructorExposesFullAccessorContract() {
        StructureDefinition.StructureDefinitionSnapshotComponent snapshotComponent =
                new StructureDefinition.StructureDefinitionSnapshotComponent();

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(null, snapshotComponent);

        assertNotNull(accessor);
        assertThat(accessor, instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));
        assertThat(accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));

        // inheritance chain declared by the class under test
        assertThat(accessor, instanceOf(BackboneElementAccessorR4.class));
        assertThat(accessor, instanceOf(ElementAccessorR4.class));
        assertThat(accessor, instanceOf(BaseAccessorR4.class));
        assertThat(accessor, instanceOf(Accessor.class));
    }

    /**
     * Edge case of {@code getElement()}: the snapshot component carries no
     * elements, therefore the guarded branch must yield an empty list instead
     * of touching the accessor cache at all.
     */
    @Test
    public void getElementReturnsEmptyListWhenSnapshotComponentHasNoElements() {
        StructureDefinition.StructureDefinitionSnapshotComponent snapshotComponent =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        assertFalse("precondition: component must not carry elements",
                snapshotComponent.hasElement());

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(null, snapshotComponent);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertNotNull(elements);
        assertTrue(elements.isEmpty());
        assertEquals(0, elements.size());
    }

    /**
     * Contract details of {@code getElement()} on the empty branch: repeated
     * invocations are idempotent and the handed-out list is really immutable
     * (Guava's {@code ImmutableList}).
     */
    @Test
    public void getElementReturnsImmutableListAndIsIdempotent() {
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(
                        null, new StructureDefinition.StructureDefinitionSnapshotComponent());

        List<IElementDefinitionAccessor> first = accessor.getElement();
        List<IElementDefinitionAccessor> second = accessor.getElement();

        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first, second);
        assertTrue(first.isEmpty());
        assertTrue(second.isEmpty());

        try {
            first.add(null);
            fail("Expected the returned list to be immutable");
        } catch (UnsupportedOperationException expected) {
            assertNotNull(expected);
        }
    }

    /**
     * {@code getElement()} is a read-only projection: reading it must not
     * change the wrapped snapshot component.
     */
    @Test
    public void getElementLeavesWrappedComponentUnchanged() {
        StructureDefinition.StructureDefinitionSnapshotComponent snapshotComponent =
                new StructureDefinition.StructureDefinitionSnapshotComponent();

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(null, snapshotComponent);

        ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();

        assertTrue(elements.isEmpty());
        assertFalse("reading the accessor must not populate the component",
                snapshotComponent.hasElement());
        assertTrue(snapshotComponent.getElement().isEmpty());
    }

    /**
     * Behavioural sanity across instances: every freshly created wrapper of an
     * element-less component reports the same empty result.
     */
    @Test
    public void getElementIsEmptyForEveryFreshlyCreatedWrapper() {
        StructureDefinitionSnapshotComponentAccessorR4 first =
                new StructureDefinitionSnapshotComponentAccessorR4(
                        null, new StructureDefinition.StructureDefinitionSnapshotComponent());
        StructureDefinitionSnapshotComponentAccessorR4 second =
                new StructureDefinitionSnapshotComponentAccessorR4(
                        null, new StructureDefinition.StructureDefinitionSnapshotComponent());

        assertThat(first.getElement(), instanceOf(ImmutableList.class));
        assertThat(second.getElement(), instanceOf(ImmutableList.class));
        assertTrue(first.getElement().isEmpty());
        assertTrue(second.getElement().isEmpty());
        assertEquals(first.getElement(), second.getElement());
    }

    /**
     * Error scenario: once the snapshot component really carries elements,
     * {@code getElement()} has to resolve each element through the accessor
     * cache. Without a usable cache this failure must surface as a
     * {@link NullPointerException} - either while storing the wrapper or while
     * resolving the elements - and must never be silently swallowed.
     */
    @Test
    public void getElementPropagatesFailureWhenNoCacheCanResolveAccessors() {
        StructureDefinition.StructureDefinitionSnapshotComponent snapshotComponent =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        snapshotComponent.addElement(new ElementDefinition());
        assertTrue("precondition: component must carry elements",
                snapshotComponent.hasElement());

        try {
            StructureDefinitionSnapshotComponentAccessorR4 accessor =
                    new StructureDefinitionSnapshotComponentAccessorR4(null, snapshotComponent);
            ImmutableList<IElementDefinitionAccessor> elements = accessor.getElement();
            fail("Expected a NullPointerException because no cache can resolve element "
                    + "accessors, but received: " + elements);
        } catch (NullPointerException expected) {
            assertNotNull(expected);
        }
    }
}
