package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class TypeFixedValue_getComponentValues_Test {

    /**
     * System under test.
     */
    private TypeFixedValue typeFixedValue;

    /**
     * Independent component values injected through the public API.
     */
    @Mock
    private ITypeFixedValue firstComponentValue;

    @Mock
    private ITypeFixedValue secondComponentValue;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a freshly created instance holding an empty component value list
        List<ITypeFixedValue> componentValueList = new ArrayList<>();
        typeFixedValue = TypeFixedValue.builder().build();
//         typeFixedValue.addComponentValueList(componentValueList);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(firstComponentValue, secondComponentValue);
        typeFixedValue = null;
    }

    /**
     * Adds a component value through the public API and reports whether it was accepted.
     *
     * <p>Depending on the implementation {@code null} component values may be rejected, therefore the
     * outcome cannot be assumed by the caller.
     *
     * @param value the component value to add (may be {@code null})
     * @return {@code true} if the value was accepted, {@code false} if it was rejected
     */
    private boolean tryAddComponentValue(ITypeFixedValue value) {
        try {
            typeFixedValue.addComponentValue(value);
            return true;
        } catch (NullPointerException | UnsupportedOperationException rejected) {
            return false;
        }
    }

    /**
     * Reads the component values and returns {@code null} instead of propagating a
     * {@link NullPointerException}.
     *
     * <p>Guava's {@code ImmutableList.copyOf(..)} rejects {@code null} elements, so a null entry inside
     * the backing list may surface as an exception during the copy. The callers of this helper decide
     * which of the two (legitimate) outcomes is verified.
     *
     * @return the component values or {@code null} if the copy operation refused a {@code null} element
     */
    private ImmutableList<ITypeFixedValue> readComponentValuesSafely() {
        try {
            return typeFixedValue.getComponentValues();
        } catch (NullPointerException nullElementRejected) {
            return null;
        }
    }

    @Test
    @DisplayName("getComponentValues() returns an empty list when no component values were added")
    void testGetComponentValues_EmptyByDefault() {
        // GIVEN
        // (setup performed in setupBeforeEach())
        // WHEN
        ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        // THEN
        assertNotNull(componentValues, "getComponentValues() must never return null");
        assertTrue(componentValues.isEmpty(), "A new instance must not contain any component values");
        assertEquals(0, componentValues.size());
    }

    @Test
    @DisplayName("getComponentValues() returns exactly the added component values in insertion order")
    void testGetComponentValues_ReturnsAddedValuesInInsertionOrder() {
        // GIVEN
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        // WHEN
        ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        // THEN
        assertEquals(2, componentValues.size());
        assertSame(firstComponentValue, componentValues.get(0));
        assertSame(secondComponentValue, componentValues.get(1));
        assertEquals(ImmutableList.of(firstComponentValue, secondComponentValue), componentValues);
    }

    @Test
    @DisplayName("getComponentValues() keeps every added component value, including duplicates")
    void testGetComponentValues_KeepsDuplicatesAndSize() {
        // GIVEN
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        // WHEN
        ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        // THEN
        assertEquals(3, componentValues.size());
        assertEquals(firstComponentValue, componentValues.get(0));
        assertEquals(firstComponentValue, componentValues.get(1));
        assertEquals(secondComponentValue, componentValues.get(2));
    }

    @Test
    @DisplayName("getComponentValues() returns a defensive, unmodifiable copy")
    void testGetComponentValues_ReturnsUnmodifiableCopy() {
        // GIVEN
        typeFixedValue.addComponentValue(firstComponentValue);
        ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        // WHEN / THEN - the returned view must reject any modification attempt
        assertThrows(UnsupportedOperationException.class, () -> componentValues.add(secondComponentValue));
        assertThrows(UnsupportedOperationException.class, () -> componentValues.set(0, secondComponentValue));
        assertThrows(UnsupportedOperationException.class, () -> componentValues.remove(firstComponentValue));
        assertThrows(UnsupportedOperationException.class, () -> componentValues.clear());
        // the untouched state is still intact
        assertEquals(1, componentValues.size());
        assertSame(firstComponentValue, componentValues.get(0));
    }

    @Test
    @DisplayName("getComponentValues() hands out a snapshot that is not affected by later additions")
    void testGetComponentValues_SnapshotIsIndependentFromLaterChanges() {
        // GIVEN
        ImmutableList<ITypeFixedValue> snapshotTakenBeforeAddition = typeFixedValue.getComponentValues();
        // WHEN
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        // THEN
        assertTrue(snapshotTakenBeforeAddition.isEmpty(), "Previously returned list must be a detached copy");
        assertEquals(2, typeFixedValue.getComponentValues().size());
    }

    @Test
    @DisplayName("repeated invocations of getComponentValues() deliver consistent results")
    void testGetComponentValues_IsConsistentAcrossInvocations() {
        // GIVEN
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        // WHEN
        ImmutableList<ITypeFixedValue> firstInvocation = typeFixedValue.getComponentValues();
        ImmutableList<ITypeFixedValue> secondInvocation = typeFixedValue.getComponentValues();
        // THEN
        assertEquals(firstInvocation, secondInvocation);
        assertEquals(firstInvocation, typeFixedValue.getComponentValues());
        assertEquals(ImmutableList.of(firstComponentValue, secondComponentValue), firstInvocation);
    }

    @Test
    @DisplayName("getComponentValues() stays usable when plain mocks act as component values")
    void testGetComponentValues_WorksWithMockedComponentValues() {
        // GIVEN
        ITypeFixedValue additionalComponentValue = mock(ITypeFixedValue.class);
        typeFixedValue.addComponentValue(additionalComponentValue);
        // WHEN
        ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        // THEN
        assertEquals(1, componentValues.size());
        assertSame(additionalComponentValue, componentValues.get(0));
    }

    @Test
    @DisplayName("getComponentValues() exposes a single added component value preserving object identity")
    void testGetComponentValues_SingleComponentValue() {
        // GIVEN
        typeFixedValue.addComponentValue(firstComponentValue);
        // WHEN
        ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        // THEN
        assertEquals(1, componentValues.size(), "Exactly one component value must be exposed");
        assertSame(firstComponentValue, componentValues.get(0), "The very same instance must be returned");
        assertEquals(ImmutableList.of(firstComponentValue), componentValues);
    }

    @Test
    @DisplayName("getComponentValues() returns an immutable list even for the empty result")
    void testGetComponentValues_EmptyResultIsAlsoUnmodifiable() {
        // GIVEN - no component value was added at all
        ImmutableList<ITypeFixedValue> emptySnapshot = typeFixedValue.getComponentValues();
        // WHEN / THEN - the empty result is an ImmutableList as well, not a mutable ArrayList
        assertTrue(emptySnapshot.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> emptySnapshot.add(firstComponentValue));
        assertThrows(UnsupportedOperationException.class, () -> emptySnapshot.addAll(Arrays.asList(firstComponentValue, secondComponentValue)));
        assertThrows(UnsupportedOperationException.class, () -> emptySnapshot.clear());
        assertThrows(UnsupportedOperationException.class, () -> emptySnapshot.sort(Comparator.comparing(String::valueOf)));
    }

    @Test
    @DisplayName("getComponentValues() creates a new list instance on every invocation")
    void testGetComponentValues_ReturnsFreshInstanceOnEveryInvocation() {
        // GIVEN
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        // WHEN
        ImmutableList<ITypeFixedValue> firstInvocation = typeFixedValue.getComponentValues();
        ImmutableList<ITypeFixedValue> secondInvocation = typeFixedValue.getComponentValues();
        // THEN - two distinct (but content equal) list objects are handed out
        assertNotSame(firstInvocation, secondInvocation, "The internal list must never be exposed directly");
        assertEquals(firstInvocation, secondInvocation, "Both snapshots must carry the same content");
    }

    @Test
    @DisplayName("getComponentValues() content equals the expected ImmutableList of the added components")
    void testGetComponentValues_ContentMatchesExpectedImmutableList() {
        // GIVEN
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        // WHEN
        ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        // THEN
        assertEquals(ImmutableList.of(firstComponentValue, secondComponentValue), componentValues);
        assertEquals(Collections.unmodifiableList(Arrays.asList(firstComponentValue, secondComponentValue)), componentValues);
    }

    @Test
    @DisplayName("getComponentValues() is consistent with isComplex() and toString()")
    void testGetComponentValues_ConsistentWithIsComplexAndToString() {
        // GIVEN - a freshly built instance without any component value
        ImmutableList<ITypeFixedValue> emptyComponents = typeFixedValue.getComponentValues();
        // THEN - the empty component state is reported consistently
        assertTrue(emptyComponents.isEmpty());
        assertFalse(typeFixedValue.isComplex(), "An instance without component values must not be reported as complex");
        String emptyRepresentation = assertDoesNotThrow(typeFixedValue::toString);
        assertNotNull(emptyRepresentation, "toString() must never return null");
        // WHEN - components are added through the public API
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        // THEN - the reported complexity matches the number of returned component values
        ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        assertTrue(typeFixedValue.isComplex(), "An instance holding component values must be reported as complex");
        assertEquals(componentValues.isEmpty(), !typeFixedValue.isComplex(), "isComplex() must always agree with the presence of component values");
        assertEquals(2, componentValues.size());
        // AND - toString() stays stable and does not throw
        String populatedRepresentation = assertDoesNotThrow(typeFixedValue::toString);
        assertNotNull(populatedRepresentation);
        assertEquals(populatedRepresentation, typeFixedValue.toString(), "toString() must be stable for an unchanged instance");
    }

    @Test
    @DisplayName("getComponentValues() handles a null component value in a consistent way")
    void testGetComponentValues_NullComponentValue() {
        // GIVEN - a null reference is handed to the public API
        boolean nullWasAccepted = tryAddComponentValue(null);
        // WHEN
        ImmutableList<ITypeFixedValue> componentValues = readComponentValuesSafely();
        // THEN - the observable behaviour must be consistent:
        //        either the null is rejected by the API / by ImmutableList.copyOf(..) (NullPointerException)
        //        or it is retained as the single element of the returned list.
        if (!nullWasAccepted) {
            assertNotNull(componentValues);
            assertTrue(componentValues.isEmpty(), "A rejected null component value must not appear in the component list");
            return;
        }
        if (componentValues == null) {
            // Guava's ImmutableList.copyOf(..) refuses null elements
            assertThrows(NullPointerException.class, typeFixedValue::getComponentValues);
            return;
        }
        assertEquals(1, componentValues.size());
        assertNull(componentValues.get(0), "The null component value must be the only entry");
    }

    @Test
    @DisplayName("getComponentValues() keeps the positional integrity of neighbours around a null entry")
    void testGetComponentValues_NullComponentValueBetweenValidValues() {
        // GIVEN
        boolean firstAccepted = tryAddComponentValue(firstComponentValue);
        boolean nullAccepted = tryAddComponentValue(null);
        boolean secondAccepted = tryAddComponentValue(secondComponentValue);
        // WHEN
        ImmutableList<ITypeFixedValue> componentValues = readComponentValuesSafely();
        // THEN
        if (!nullAccepted) {
            // nulls are rejected - only the two valid neighbours survive, in insertion order
            assertNotNull(componentValues);
            assertEquals(2, componentValues.size());
            assertSame(firstComponentValue, componentValues.get(0));
            assertSame(secondComponentValue, componentValues.get(1));
            return;
        }
        if (componentValues == null) {
            assertThrows(NullPointerException.class, typeFixedValue::getComponentValues);
            return;
        }
        assertEquals(3, componentValues.size(), "A null entry must neither shift nor drop its neighbours");
        assertSame(firstComponentValue, componentValues.get(0));
        assertNull(componentValues.get(1));
        assertSame(secondComponentValue, componentValues.get(2));
        assertTrue(firstAccepted && secondAccepted, "Both valid component values must have been accepted");
    }

    @Test
    @DisplayName("getComponentValues(): clear() on a populated snapshot is rejected and leaves the source untouched")
    void testGetComponentValues_ClearOnPopulatedSnapshotIsRejected() {
        // GIVEN
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        ImmutableList<ITypeFixedValue> snapshot = typeFixedValue.getComponentValues();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        // the snapshot as well as the source instance are untouched
        assertEquals(2, snapshot.size());
        assertEquals(2, typeFixedValue.getComponentValues().size(), "A failed mutation must not affect the internal state");
    }

    @Test
    @DisplayName("getComponentValues(): sort(..) on the returned snapshot is rejected")
    void testGetComponentValues_SortIsRejected() {
        // GIVEN
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        ImmutableList<ITypeFixedValue> snapshot = typeFixedValue.getComponentValues();
        Comparator<ITypeFixedValue> comparator = (left, right) -> Integer.compare(System.identityHashCode(left), System.identityHashCode(right));
        // WHEN / THEN - sorting is a structural mutation and must be refused
        assertThrows(UnsupportedOperationException.class, () -> snapshot.sort(comparator));
        // no reordering took place
        assertSame(firstComponentValue, snapshot.get(0));
        assertSame(secondComponentValue, snapshot.get(1));
    }

    @Test
    @DisplayName("getComponentValues(): removeIf(..) and replaceAll(..) on the returned snapshot are rejected")
    void testGetComponentValues_BulkFunctionalMutationsAreRejected() {
        // GIVEN
        ITypeFixedValue thirdComponentValue = mock(ITypeFixedValue.class);
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        typeFixedValue.addComponentValue(thirdComponentValue);
        ImmutableList<ITypeFixedValue> snapshot = typeFixedValue.getComponentValues();
        // WHEN / THEN - bulk functional mutations must not partially modify the snapshot
        assertThrows(UnsupportedOperationException.class, () -> snapshot.removeIf(component -> true));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.replaceAll(component -> secondComponentValue));
        // nothing changed
        assertEquals(3, snapshot.size());
        assertSame(firstComponentValue, snapshot.get(0));
        assertSame(secondComponentValue, snapshot.get(1));
        assertSame(thirdComponentValue, snapshot.get(2));
    }

    @Test
    @DisplayName("getComponentValues(): addAll(..) on the returned snapshot is rejected")
    void testGetComponentValues_AddAllIsRejected() {
        // GIVEN
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        ImmutableList<ITypeFixedValue> snapshot = typeFixedValue.getComponentValues();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> snapshot.addAll(Arrays.asList(firstComponentValue, secondComponentValue)));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.addAll(Collections.singletonList(secondComponentValue)));
        assertEquals(2, snapshot.size(), "Bulk insertion must not change the snapshot");
    }

    @Test
    @DisplayName("getComponentValues(): the iterator of the returned snapshot is read-only")
    void testGetComponentValues_IteratorRemoveIsRejected() {
        // GIVEN
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        ImmutableList<ITypeFixedValue> snapshot = typeFixedValue.getComponentValues();
        // WHEN
        Iterator<ITypeFixedValue> iterator = snapshot.iterator();
        // THEN - reading works ...
        assertTrue(iterator.hasNext());
        assertSame(firstComponentValue, iterator.next());
        assertTrue(iterator.hasNext());
        assertSame(secondComponentValue, iterator.next());
        assertFalse(iterator.hasNext());
        // ... but removal through the iterator is impossible
        assertThrows(UnsupportedOperationException.class, iterator::remove);
        assertEquals(2, snapshot.size());
    }

    @Test
    @DisplayName("getComponentValues(): subList views inherit the immutability of the snapshot")
    void testGetComponentValues_SubListIsImmutable() {
        // GIVEN
        ITypeFixedValue thirdComponentValue = mock(ITypeFixedValue.class);
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);
        typeFixedValue.addComponentValue(thirdComponentValue);
        // WHEN
        List<ITypeFixedValue> subList = typeFixedValue.getComponentValues().subList(1, 3);
        // THEN - the view is readable ...
        assertEquals(2, subList.size());
        assertSame(secondComponentValue, subList.get(0));
        assertSame(thirdComponentValue, subList.get(1));
        // ... but no mutable window into the copied list exists
        assertThrows(UnsupportedOperationException.class, () -> subList.add(secondComponentValue));
        assertThrows(UnsupportedOperationException.class, () -> subList.set(0, secondComponentValue));
        assertThrows(UnsupportedOperationException.class, subList::clear);
        // the source instance is untouched
        assertEquals(3, typeFixedValue.getComponentValues().size());
    }
}