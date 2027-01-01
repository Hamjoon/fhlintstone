package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class ClassData_getAttributes_Test {

    /**
     * Mocked collaborators: {@code getAttributes()} only hands out references, it never touches them.
     */
    @Mock
    private IClassAttribute attributeOne;

    @Mock
    private IClassAttribute attributeTwo;

    /**
     * Instance under test.
     */
    private ClassData classDataUnderTest;

    @Mock
    private IClassAttribute attributeThree;

    /**
     * Used to prove that the fixed value rule state is isolated from the attribute snapshot.
     */
    @Mock
    private IFixedValueRule fixedValueRule;

    /**
     * Minimal concrete implementation of the abstract class {@link ClassData}.
     *
     * <p>{@code addAttribute(..)} / {@code getAttributes()} are provided by {@code ClassData} itself
     * (the attribute list is maintained inside the base class), therefore only the remaining
     * abstract contract has to be fulfilled here.</p>
     *
     * <p>{@code ClassData} is created through Lombok's {@code @SuperBuilder}; consequently the only
     * available constructor demands the generated builder and the subclass has to forward it.</p>
     */
    private static class TestClassData extends ClassData {

        TestClassData(ClassData.ClassDataBuilder<?, ?> builder) {
            super(builder);
        }

        @Override
        public ImmutableList<IFixedValueRule> getFixedValueRules() {
            return ImmutableList.of();
        }
    }

    /**
     * Backing collection stub whose read operations explode with a predefined failure.
     */
    private static final class ThrowingAttributeList extends AbstractList<IClassAttribute> {

        private final RuntimeException failure;

        ThrowingAttributeList(RuntimeException failure) {
            this.failure = failure;
        }

        @Override
        public IClassAttribute get(int index) {
            throw failure;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public Iterator<IClassAttribute> iterator() {
            throw failure;
        }
    }

    /**
     * Subclass that reads the attributes while a mutation is in progress.
     */
    private static class ReentrantClassData extends ClassData {

        ImmutableList<IClassAttribute> snapshotTakenDuringAddition;

        ReentrantClassData(ClassData.ClassDataBuilder<?, ?> builder) {
            super(builder);
        }

        @Override
        public void addAttribute(IClassAttribute attribute) {
            this.snapshotTakenDuringAddition = getAttributes();
            super.addAttribute(attribute);
        }

        @Override
        public ImmutableList<IFixedValueRule> getFixedValueRules() {
            return ImmutableList.of();
        }
    }

    /**
     * Subclass that validates its input before delegating to the base implementation.
     */
    private static class ValidatingClassData extends ClassData {

        private IClassAttribute invalidAttribute;

        ValidatingClassData(ClassData.ClassDataBuilder<?, ?> builder) {
            super(builder);
        }

        void reject(IClassAttribute attribute) {
            this.invalidAttribute = attribute;
        }

        @Override
        public void addAttribute(IClassAttribute attribute) {
            if (attribute == null || attribute == invalidAttribute) {
                throw new IllegalArgumentException("invalid attribute");
            }
            super.addAttribute(attribute);
        }

        @Override
        public ImmutableList<IFixedValueRule> getFixedValueRules() {
            return ImmutableList.of();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh instance of the class under test for every single test case
        classDataUnderTest = newClassData(TestClassData::new, TestClassData.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference so that no state leaks between test cases
        classDataUnderTest = null;
    }

    static Stream<Arguments> attributeCounts() {
        return Stream.of(Arguments.of(1), Arguments.of(2), Arguments.of(3), Arguments.of(10));
    }

    static Stream<Arguments> backingCollectionFailures() {
        return Stream.of(Arguments.of("IllegalStateException('collection closed')", new IllegalStateException("collection closed")), Arguments.of("ConcurrentModificationException", new ConcurrentModificationException()), Arguments.of("RuntimeException('boom-from-source')", new RuntimeException("boom-from-source")));
    }

    /**
     * Breaks the class invariant by replacing the private final backing field through reflection.
     * Writing a non-static {@code final} field is only permitted after {@code setAccessible(true)}.
     */
    private static void installBackingList(ClassData target, List<IClassAttribute> backingList) throws Exception {
        Field field = ClassData.class.getDeclaredField("attributeList");
        field.setAccessible(true);
        field.set(target, backingList);
    }

    /**
     * Creates an {@link IClassAttribute} stand-in whose {@code methodName} blows up with the given
     * failure. A dynamic proxy is used instead of a Mockito mock because {@code hashCode()},
     * {@code equals()} and {@code toString()} are managed by Mockito itself.
     */
    private static IClassAttribute attributeFailingOn(String methodName, RuntimeException failure) {
        return (IClassAttribute) Proxy.newProxyInstance(ClassData_getAttributes_Test.class.getClassLoader(), new Class<?>[] { IClassAttribute.class }, (proxy, method, args) -> {
            if (methodName.equals(method.getName())) {
                throw failure;
            }
            return defaultValueOf(method.getReturnType());
        });
    }

    /**
     * Creates an {@link IClassAttribute} stand-in whose observable state ({@code toString()}) is
     * driven by the supplied holder - used to document the shallow-copy contract of the getter.
     */
    private static IClassAttribute attributeWithMutableState(StringBuilder state) {
        return (IClassAttribute) Proxy.newProxyInstance(ClassData_getAttributes_Test.class.getClassLoader(), new Class<?>[] { IClassAttribute.class }, (proxy, method, args) -> {
            if ("toString".equals(method.getName())) {
                return state.toString();
            }
            return defaultValueOf(method.getReturnType());
        });
    }

    private static Object defaultValueOf(Class<?> returnType) {
        if (!returnType.isPrimitive() || returnType == void.class) {
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == char.class) {
            return (char) 0;
        }
        if (returnType == byte.class) {
            return (byte) 0;
        }
        if (returnType == short.class) {
            return (short) 0;
        }
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == float.class) {
            return 0f;
        }
        return 0d;
    }

    private static void recordRaceOutcome(Throwable throwable, ConcurrentLinkedQueue<Throwable> unexpected) {
        boolean tolerated = throwable instanceof ConcurrentModificationException || throwable instanceof ArrayIndexOutOfBoundsException || throwable instanceof IndexOutOfBoundsException || throwable instanceof NoSuchElementException || throwable instanceof NullPointerException || throwable instanceof IllegalStateException;
        if (!tolerated) {
            unexpected.add(throwable);
        }
    }

    private static Method findPublicStaticMethod(Class<?> type, String name, Class<?>... parameterTypes) {
        try {
            return type.getMethod(name, parameterTypes);
        } catch (NoSuchMethodException notPresent) {
            return null;
        }
    }

    private static Method findPublicMethod(Object target, String name, Class<?>... parameterTypes) {
        try {
            return target.getClass().getMethod(name, parameterTypes);
        } catch (NoSuchMethodException notPresent) {
            return null;
        }
    }

    /**
     * Looks up the (Lombok generated) static {@code builder()} factory of {@link ClassData}.
     *
     * @return the builder instance or {@code null} when the class does not expose such a factory
     */
    private static ClassData.ClassDataBuilder<?, ?> findBuilder() {
        try {
            Method builderFactory = ClassData.class.getMethod("builder");
            return (ClassData.ClassDataBuilder<?, ?>) builderFactory.invoke(null);
        } catch (ReflectiveOperationException | ClassCastException builderUnavailable) {
            return null;
        }
    }

    /**
     * Allocates an instance without invoking the (builder only) constructor.
     */
    private static <T extends ClassData> T allocateWithoutConstructor(Class<T> type) {
        try {
            Class<?> unsafeType = Class.forName("sun.misc.Unsafe");
            Field unsafeHandle = unsafeType.getDeclaredField("theUnsafe");
            unsafeHandle.setAccessible(true);
            Object unsafe = unsafeHandle.get(null);
            return type.cast(unsafeType.getMethod("allocateInstance", Class.class).invoke(unsafe, type));
        } catch (ReflectiveOperationException allocationFailure) {
            throw new IllegalStateException("Unable to create an instance of " + type.getName(), allocationFailure);
        }
    }

    /**
     * Restores the state a freshly constructed {@link ClassData} would carry: every collection field
     * of the hierarchy receives an empty, modifiable collection.
     */
    private static <T extends ClassData> T initialiseCollectionState(T instance) {
        try {
            for (Class<?> current = ClassData.class; current != null && current != Object.class; current = current.getSuperclass()) {
                for (Field field : current.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) {
                        continue;
                    }
                    Class<?> fieldType = field.getType();
                    if (!List.class.isAssignableFrom(fieldType) && !Set.class.isAssignableFrom(fieldType) && !Map.class.isAssignableFrom(fieldType)) {
                        continue;
                    }
                    field.setAccessible(true);
                    if (field.get(instance) == null) {
                        field.set(instance, emptyCollectionOf(fieldType));
                    }
                }
            }
        } catch (ReflectiveOperationException restorationFailure) {
            throw new IllegalStateException("Unable to restore the state of " + instance, restorationFailure);
        }
        return instance;
    }

    private static Object emptyCollectionOf(Class<?> fieldType) {
        if (Map.class.isAssignableFrom(fieldType)) {
            return new HashMap<Object, Object>();
        }
        if (Set.class.isAssignableFrom(fieldType)) {
            return new HashSet<Object>();
        }
        return new ArrayList<Object>();
    }

    /**
     * Creates a fresh, fully initialised subject of the requested {@link ClassData} flavour.
     *
     * @param builderBased factory that builds the subject through the generated builder
     * @param type         the concrete flavour to instantiate
     */
    private static <T extends ClassData> T newClassData(Function<ClassData.ClassDataBuilder<?, ?>, T> builderBased, Class<T> type) {
        ClassData.ClassDataBuilder<?, ?> builder = findBuilder();
        T instance = (builder != null) ? builderBased.apply(builder) : allocateWithoutConstructor(type);
        return initialiseCollectionState(instance);
    }

    @Test
    @DisplayName("getAttributes() returns an empty list when no attribute was added")
    void getAttributesReturnsEmptyListWhenNothingWasAdded() {
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN
        assertNotNull(attributes, "getAttributes() must never return null");
        assertTrue(attributes.isEmpty(), "A newly created ClassData must not contain any attribute");
        assertEquals(0, attributes.size());
    }

    @Test
    @DisplayName("getAttributes() returns all added attributes in insertion order")
    void getAttributesReturnsAllAddedAttributesInInsertionOrder() {
        // GIVEN
        classDataUnderTest.addAttribute(attributeOne);
        classDataUnderTest.addAttribute(attributeTwo);
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN
        assertEquals(2, attributes.size(), "Both added attributes must be returned");
        assertEquals(List.of(attributeOne, attributeTwo), attributes, "Attributes must keep insertion order");
        assertTrue(attributes.contains(attributeOne));
        assertTrue(attributes.contains(attributeTwo));
    }

    @Test
    @DisplayName("getAttributes() returns an unmodifiable list")
    void getAttributesReturnsUnmodifiableList() {
        // GIVEN
        classDataUnderTest.addAttribute(attributeOne);
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN - the caller must not be able to change the internal state
        @SuppressWarnings("unchecked")
        final List<IClassAttribute> mutableView = (List<IClassAttribute>) attributes;
        assertThrows(UnsupportedOperationException.class, () -> mutableView.add(attributeTwo));
        assertThrows(UnsupportedOperationException.class, () -> mutableView.remove(attributeOne));
        assertThrows(UnsupportedOperationException.class, () -> mutableView.set(0, attributeTwo));
        assertEquals(1, attributes.size(), "Failed modification attempts must not change the content");
    }

    @Test
    @DisplayName("getAttributes() returns a defensive copy of the internal attribute list")
    void getAttributesReturnsDefensiveCopy() {
        // GIVEN
        classDataUnderTest.addAttribute(attributeOne);
        ImmutableList<IClassAttribute> snapshot = classDataUnderTest.getAttributes();
        // WHEN the source object is changed afterwards
        classDataUnderTest.addAttribute(attributeTwo);
        // THEN the already handed out list stays untouched
        assertEquals(1, snapshot.size(), "A previously returned list must not be modified afterwards");
        assertSame(attributeOne, snapshot.get(0));
        assertEquals(2, classDataUnderTest.getAttributes().size(), "The new attribute must be visible");
    }

    @Test
    @DisplayName("repeated calls return equal but independent list instances")
    void repeatedCallsReturnEqualButIndependentInstances() {
        // GIVEN
        classDataUnderTest.addAttribute(attributeOne);
        // WHEN
        ImmutableList<IClassAttribute> firstCall = classDataUnderTest.getAttributes();
        ImmutableList<IClassAttribute> secondCall = classDataUnderTest.getAttributes();
        // THEN
        assertEquals(firstCall, secondCall, "The content must be stable over multiple calls");
        assertNotSame(firstCall, secondCall, "ImmutableList.copyOf(..) creates a new list on every call");
    }

    @Test
    @DisplayName("empty state: the result is a Guava ImmutableList, not a plain ArrayList")
    void getAttributesReturnsImmutableListTypeEvenWhenEmpty() {
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN - type contract: callers can never mutate the internal state
        assertTrue(attributes instanceof ImmutableList, "The result must be an ImmutableList but was " + attributes.getClass().getName());
        assertFalse(ArrayList.class.isInstance(attributes), "The internal ArrayList must never be handed out directly");
        assertTrue(attributes.isEmpty());
    }

    @ParameterizedTest(name = "[{index}] {0} attribute(s) registered")
    @MethodSource("attributeCounts")
    @DisplayName("populated state: exactly the registered attributes are returned in insertion order")
    void populatedStateReturnsExactlyTheAddedAttributesInOrder(int count) {
        // GIVEN
        List<IClassAttribute> added = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            IClassAttribute attribute = mock(IClassAttribute.class);
            added.add(attribute);
            classDataUnderTest.addAttribute(attribute);
        }
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN
        assertEquals(count, attributes.size(), "All registered attributes must be returned");
        assertEquals(added, attributes, "Attributes must keep insertion order");
        for (int i = 0; i < count; i++) {
            assertSame(added.get(i), attributes.get(i), "Element " + i + " must be the registered instance");
        }
    }

    @Test
    @DisplayName("populated state: three attributes are returned completely and in order")
    void threeAttributesAreReturnedCompletely() {
        // GIVEN
        classDataUnderTest.addAttribute(attributeOne);
        classDataUnderTest.addAttribute(attributeTwo);
        classDataUnderTest.addAttribute(attributeThree);
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN
        assertEquals(3, attributes.size());
        assertEquals(List.of(attributeOne, attributeTwo, attributeThree), attributes);
        assertTrue(attributes.contains(attributeOne));
        assertTrue(attributes.contains(attributeTwo));
        assertTrue(attributes.contains(attributeThree));
    }

    @Test
    @DisplayName("populated state: duplicate registrations are retained (no de-duplication)")
    void duplicateAttributesAreRetained() {
        // GIVEN - the very same instance is registered twice
        classDataUnderTest.addAttribute(attributeOne);
        classDataUnderTest.addAttribute(attributeOne);
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN
        assertEquals(2, attributes.size(), "getAttributes() mirrors the backing list 1:1");
        assertSame(attributeOne, attributes.get(0));
        assertSame(attributeOne, attributes.get(1));
    }

    @Test
    @DisplayName("populated state: a null attribute is faithfully returned as a null element")
    void nullAttributeIsReturnedAsNullElement() {
        // GIVEN - Guava's ImmutableList permits null elements, so no data loss may occur
        classDataUnderTest.addAttribute(null);
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN - deterministic behaviour: size 1 with a null element, no exception
        assertEquals(1, attributes.size());
        assertNull(attributes.get(0));
        assertTrue(attributes.contains(null));
        assertEquals(0, attributes.indexOf(null));
    }

    @ParameterizedTest(name = "[{index}] snapshot containing {0} attribute(s)")
    @ValueSource(ints = { 0, 1, 3 })
    @DisplayName("every mutating operation on the returned view fails fast")
    void returnedViewRejectsEveryMutationAttempt(int numberOfAttributes) {
        // GIVEN
        for (int i = 0; i < numberOfAttributes; i++) {
            classDataUnderTest.addAttribute(mock(IClassAttribute.class));
        }
        final IClassAttribute marker = mock(IClassAttribute.class);
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        @SuppressWarnings("unchecked")
        final List<IClassAttribute> mutableView = (List<IClassAttribute>) attributes;
        // THEN - external mutation attempts must fail instead of corrupting the internal list
        assertThrows(UnsupportedOperationException.class, () -> mutableView.add(marker));
        assertThrows(UnsupportedOperationException.class, () -> mutableView.remove(marker));
        assertThrows(UnsupportedOperationException.class, mutableView::clear);
        assertThrows(UnsupportedOperationException.class, () -> mutableView.removeIf(Objects::nonNull));
        if (numberOfAttributes > 0) {
            assertThrows(UnsupportedOperationException.class, () -> mutableView.set(0, marker));
        }
        assertEquals(numberOfAttributes, attributes.size(), "Failed mutations must not change the content");
    }

    @Test
    @DisplayName("state isolation: fixed value rules never leak into the attribute snapshot")
    void fixedValueRulesAreIsolatedFromAttributes() {
        // GIVEN
        classDataUnderTest.addFixedValueRule(fixedValueRule);
        classDataUnderTest.addAttribute(attributeOne);
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN
        assertEquals(1, attributes.size(), "Only the attribute may show up in the snapshot");
        assertSame(attributeOne, attributes.get(0));
    }

    @Test
    @DisplayName("state isolation: the attribute list is per instance, not shared static state")
    void attributeListIsPerInstance() {
        // GIVEN two independent instances
        ClassData otherInstance = newClassData(TestClassData::new, TestClassData.class);
        classDataUnderTest.addAttribute(attributeOne);
        otherInstance.addAttribute(attributeTwo);
        // WHEN / THEN
        assertEquals(List.of(attributeOne), classDataUnderTest.getAttributes());
        assertEquals(List.of(attributeTwo), otherInstance.getAttributes());
        assertNotSame(classDataUnderTest.getAttributes(), otherInstance.getAttributes());
    }

    @Test
    @DisplayName("identity: the snapshot contains the very same element references (container copy only)")
    void returnedElementsAreTheVerySameReferences() {
        // GIVEN
        classDataUnderTest.addAttribute(attributeOne);
        classDataUnderTest.addAttribute(attributeTwo);
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN - no cloning/wrapping happens, callers may safely downcast the elements
        assertSame(attributeOne, attributes.get(0));
        assertSame(attributeTwo, attributes.get(1));
        assertSame(attributeOne, attributes.get(0), "Reference identity must hold for repeated lookups");
    }

    @Test
    @DisplayName("shallow copy: the container is detached, but the elements are shared")
    void snapshotIsADetachedButShallowCopy() {
        // GIVEN an element whose observable state can be changed after registration
        StringBuilder elementState = new StringBuilder("initial");
        IClassAttribute mutableAttribute = attributeWithMutableState(elementState);
        classDataUnderTest.addAttribute(mutableAttribute);
        // WHEN a snapshot is taken and the element object itself is mutated afterwards
        ImmutableList<IClassAttribute> snapshot = classDataUnderTest.getAttributes();
        elementState.setLength(0);
        elementState.append("mutated");
        // THEN the snapshot exposes the mutated state - the copy is shallow
        assertEquals("mutated", snapshot.get(0).toString());
        assertSame(mutableAttribute, snapshot.get(0));
        // WHILE the container is detached: further registrations do not change the snapshot
        classDataUnderTest.addAttribute(attributeOne);
        assertEquals(1, snapshot.size(), "The container of the snapshot is a detached copy");
        assertEquals(2, classDataUnderTest.getAttributes().size());
    }

    @Test
    @DisplayName("read-only APIs: membership, positional lookup, iteration and streams work correctly")
    void snapshotSupportsStandardReadOnlyCollectionApis() {
        // GIVEN
        classDataUnderTest.addAttribute(attributeOne);
        classDataUnderTest.addAttribute(attributeTwo);
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN
        assertTrue(attributes.contains(attributeTwo));
        assertEquals(0, attributes.indexOf(attributeOne));
        assertEquals(1, attributes.indexOf(attributeTwo));
        List<IClassAttribute> visited = new ArrayList<>();
        Iterator<IClassAttribute> iterator = attributes.iterator();
        while (iterator.hasNext()) {
            visited.add(iterator.next());
        }
        assertEquals(2, visited.size(), "Iteration must visit exactly the registered elements");
        assertEquals(attributes, visited);
        assertEquals(2L, attributes.stream().count());
        assertEquals(2L, attributes.stream().filter(Objects::nonNull).count());
    }

    @Test
    @DisplayName("null backing list: getAttributes() fails fast with a NullPointerException")
    void nullBackingListThrowsNullPointerException() throws Exception {
        // GIVEN the invariant is broken deliberately: the field is final and inline initialised,
        // therefore no public API call can ever produce this state.
        installBackingList(classDataUnderTest, (List<IClassAttribute>) null);
        // WHEN / THEN ImmutableList.copyOf(..) performs checkNotNull -> NullPointerException
        NullPointerException failure = assertThrows(NullPointerException.class, classDataUnderTest::getAttributes);
        assertNotNull(failure, "The failure must be a NullPointerException, not a null/empty result");
    }

    @Test
    @DisplayName("null backing list: the serialization route cannot occur for this class")
    void serializationRouteIsNotApplicable() {
        // Documents the second theoretical route to a null backing list (Java serialization skips
        // field initialisers). It is only reachable for Serializable types, so the reflection based
        // test above is the only reproducible path for ClassData.
        boolean serializable = Arrays.stream(ClassData.class.getInterfaces()).anyMatch(java.io.Serializable.class::isAssignableFrom);
        assertFalse(serializable, "If ClassData becomes Serializable, a dedicated deserialization test is required");
    }

    @Test
    @DisplayName("builder pipeline: a null attribute collection never produces a null return value")
    void builderPipelineHandlesANullAttributeCollection() throws Exception {
        // GIVEN the (Lombok generated) SuperBuilder pipeline of ClassData
        Method builderFactory = findPublicStaticMethod(ClassData.class, "builder");
        assumeTrue(builderFactory != null, "ClassData exposes no static builder() factory - case not applicable");
        Object builder = builderFactory.invoke(null);
        Method attributeListSetter = findPublicMethod(builder, "withAttributeList", List.class);
        assumeTrue(attributeListSetter != null, "The SuperBuilder does not expose the inline initialised attributeList field - not applicable");
        Method buildMethod = findPublicMethod(builder, "build");
        assumeTrue(buildMethod != null, "The builder exposes no build() method - not applicable");
        // WHEN a null collection is fed into the builder pipeline
        attributeListSetter.invoke(builder, (Object) null);
        ClassData builtInstance = (ClassData) buildMethod.invoke(builder);
        // THEN the getter contract holds: either a non-null list or a NullPointerException
        Throwable failure = null;
        ImmutableList<IClassAttribute> result = null;
        try {
            result = builtInstance.getAttributes();
        } catch (Throwable throwable) {
            failure = throwable;
        }
        if (failure != null) {
            assertTrue(failure instanceof NullPointerException, "Only a NullPointerException is an acceptable failure mode, but got: " + failure);
        } else {
            assertNotNull(result, "getAttributes() must never return null");
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("backingCollectionFailures")
    @DisplayName("runtime exceptions of the backing collection are propagated verbatim")
    void exceptionsOfTheBackingCollectionArePropagated(String description, RuntimeException failure) throws Exception {
        // GIVEN a backing collection that explodes while being read
        installBackingList(classDataUnderTest, new ThrowingAttributeList(failure));
        // WHEN / THEN no wrapping, no swallowing, no fallback to an empty list
        RuntimeException thrown = assertThrows(RuntimeException.class, classDataUnderTest::getAttributes);
        assertSame(failure, thrown, "The very same exception instance must reach the caller");
        assertEquals(failure.getMessage(), thrown.getMessage(), "The message must stay unchanged");
    }

    @Test
    @DisplayName("concurrency: only the documented race outcomes may escape")
    void concurrentAccessAgainstTheUnsynchronizedBackingList() throws Exception {
        final int writerCount = 4;
        final int writesPerWriter = 250;
        final int readIterations = 2_000;
        // GIVEN a subject that is mutated and read simultaneously (attributeList is a plain ArrayList)
        ClassData concurrentSubject = newClassData(TestClassData::new, TestClassData.class);
        IClassAttribute[] markers = new IClassAttribute[16];
        for (int i = 0; i < markers.length; i++) {
            markers[i] = mock(IClassAttribute.class);
        }
        ConcurrentLinkedQueue<Throwable> unexpectedFailures = new ConcurrentLinkedQueue<>();
        ConcurrentLinkedQueue<Integer> observedSizes = new ConcurrentLinkedQueue<>();
        ExecutorService writerPool = Executors.newFixedThreadPool(writerCount);
        CountDownLatch startSignal = new CountDownLatch(1);
        List<Future<?>> writerFutures = new ArrayList<>();
        for (int writer = 0; writer < writerCount; writer++) {
            final int offset = writer * 1000;
            writerFutures.add(writerPool.submit(() -> {
                startSignal.await();
                for (int i = 0; i < writesPerWriter; i++) {
                    try {
                        concurrentSubject.addAttribute(markers[(offset + i) % markers.length]);
                    } catch (Throwable throwable) {
                        recordRaceOutcome(throwable, unexpectedFailures);
                    }
                }
                return null;
            }));
        }
        // WHEN the main thread hammers the getter while the writers are active
        startSignal.countDown();
        for (int i = 0; i < readIterations; i++) {
            try {
                ImmutableList<IClassAttribute> snapshot = concurrentSubject.getAttributes();
                observedSizes.add(snapshot.size());
                for (IClassAttribute element : snapshot) {
                    if (element == null) {
                        unexpectedFailures.add(new AssertionError("A torn read produced a null hole"));
                    }
                }
            } catch (Throwable throwable) {
                recordRaceOutcome(throwable, unexpectedFailures);
            }
        }
        // THEN all writers terminated and only tolerated race signals occurred
        for (Future<?> future : writerFutures) {
            future.get(30, TimeUnit.SECONDS);
        }
        writerPool.shutdownNow();
        assertTrue(unexpectedFailures.isEmpty(), () -> "Unexpected failures: " + unexpectedFailures);
        assertFalse(observedSizes.isEmpty(), "The reader loop must have observed at least one snapshot");
    }

    @Test
    @DisplayName("re-entrancy: reading the attributes while a mutation is in progress is safe")
    void reentrantReadDuringAdditionIsSafe() {
        // GIVEN a subclass that reads the attributes before delegating the mutation
        ReentrantClassData subject = newClassData(ReentrantClassData::new, ReentrantClassData.class);
        // WHEN
        subject.addAttribute(attributeOne);
        // THEN the re-entrant read returned the previous snapshot without any exception
        assertNotNull(subject.snapshotTakenDuringAddition, "The re-entrant read must not fail");
        assertTrue(subject.snapshotTakenDuringAddition.isEmpty(), "The attribute currently being added must not be observable yet");
        assertEquals(1, subject.getAttributes().size(), "The mutation must have been applied afterwards");
    }

    @Test
    @DisplayName("null tolerance: a null element inside the backing list is preserved")
    void nullElementInsideBackingListIsPreserved() throws Exception {
        // GIVEN a backing list holding a single null element
        installBackingList(classDataUnderTest, new ArrayList<>(Arrays.asList((IClassAttribute) null)));
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN the copy step is null tolerant at element level
        assertEquals(1, attributes.size());
        assertNull(attributes.get(0));
    }

    @Test
    @DisplayName("null tolerance: mixed null/populated backing lists keep their positions")
    void mixedNullAndNonNullElementsKeepTheirPositions() throws Exception {
        // GIVEN
        installBackingList(classDataUnderTest, new ArrayList<>(Arrays.asList(attributeOne, null, attributeTwo)));
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN
        assertEquals(3, attributes.size());
        assertSame(attributeOne, attributes.get(0));
        assertNull(attributes.get(1), "A null in the middle must neither abort nor shift the copy");
        assertSame(attributeTwo, attributes.get(2));
        assertTrue(attributes.contains(attributeOne));
        assertTrue(attributes.contains(attributeTwo));
    }

    @Test
    @DisplayName("null tolerance: read-only APIs behave predictably on snapshots containing nulls")
    void readOnlyApisBehavePredictablyOnSnapshotsContainingNulls() throws Exception {
        // GIVEN
        installBackingList(classDataUnderTest, new ArrayList<>(Arrays.asList(attributeOne, null, attributeTwo)));
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN
        assertTrue(attributes.contains(null));
        assertEquals(1, attributes.indexOf(null));
        assertEquals(1L, attributes.stream().filter(Objects::isNull).count());
    }

    @Test
    @DisplayName("lazy contract: a broken element hashCode() only explodes when hashing is requested")
    void brokenElementHashCodeContractIsSurfacedLazily() {
        // GIVEN
        IClassAttribute broken = attributeFailingOn("hashCode", new IllegalStateException("hash exploded"));
        classDataUnderTest.addAttribute(broken);
        // WHEN - the getter performs no eager hashing/validation
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        assertEquals(1, attributes.size());
        // THEN hashing the content surfaces the defect
        assertThrows(IllegalStateException.class, () -> new HashSet<>(attributes).size());
    }

    @Test
    @DisplayName("lazy contract: a broken element equals() only explodes when snapshots are compared")
    void brokenElementEqualsContractIsSurfacedLazily() {
        // GIVEN two independent subjects, each holding an attribute with a broken equals()
        ClassData left = newClassData(TestClassData::new, TestClassData.class);
        ClassData right = newClassData(TestClassData::new, TestClassData.class);
        left.addAttribute(attributeFailingOn("equals", new IllegalStateException("equals exploded")));
        right.addAttribute(attributeFailingOn("equals", new IllegalStateException("equals exploded")));
        // WHEN
        ImmutableList<IClassAttribute> leftSnapshot = left.getAttributes();
        ImmutableList<IClassAttribute> rightSnapshot = right.getAttributes();
        // THEN the getter succeeded, but the comparison triggers the defect
        assertEquals(1, leftSnapshot.size());
        assertEquals(1, rightSnapshot.size());
        assertThrows(IllegalStateException.class, () -> leftSnapshot.equals(rightSnapshot));
    }

    @Test
    @DisplayName("lazy contract: a broken element toString() only affects rendering, not the accessor")
    void brokenElementToStringContractIsSurfacedLazily() {
        // GIVEN
        IClassAttribute broken = attributeFailingOn("toString", new RuntimeException("toString failed"));
        classDataUnderTest.addAttribute(broken);
        // WHEN
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        // THEN
        assertEquals(1, attributes.size(), "The accessor must be unaffected by a defective element");
        RuntimeException thrown = assertThrows(RuntimeException.class, attributes::toString);
        assertEquals("toString failed", thrown.getMessage());
    }

    @Test
    @DisplayName("rejected additions never corrupt the snapshot")
    void rejectedAdditionsLeaveTheSnapshotIntact() {
        // GIVEN a subclass that validates its input
        IClassAttribute invalidAttribute = mock(IClassAttribute.class);
        ValidatingClassData subject = newClassData(ValidatingClassData::new, ValidatingClassData.class);
        subject.reject(invalidAttribute);
        subject.addAttribute(attributeOne);
        // WHEN both a semantically invalid and a null attribute are rejected
        assertThrows(IllegalArgumentException.class, () -> subject.addAttribute(invalidAttribute));
        assertThrows(IllegalArgumentException.class, () -> subject.addAttribute(null));
        // THEN the snapshot is intact and the getter stays exception free
        ImmutableList<IClassAttribute> attributes = subject.getAttributes();
        assertEquals(1, attributes.size(), "No partial/null entry may be appended by a rejected addition");
        assertSame(attributeOne, attributes.get(0));
        assertFalse(attributes.contains(null));
    }

    @Test
    @DisplayName("scale: one million attributes are copied within a bounded time budget")
    void largeAttributeCountIsCopiedInLinearTime() {
        final int size = 1_000_000;
        // A small pool of marker instances is reused: creating a million distinct mocks would
        // dominate runtime and heap far more than the code under test itself.
        IClassAttribute[] markers = new IClassAttribute[64];
        for (int i = 0; i < markers.length; i++) {
            markers[i] = mock(IClassAttribute.class);
        }
        long startNanos = System.nanoTime();
        for (int i = 0; i < size; i++) {
            classDataUnderTest.addAttribute(markers[i % markers.length]);
        }
        ImmutableList<IClassAttribute> attributes = classDataUnderTest.getAttributes();
        long elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000L;
        assertEquals(size, attributes.size(), "The copy must be complete");
        assertSame(markers[0], attributes.get(0));
        assertSame(markers[(size - 1) % markers.length], attributes.get(size - 1));
        assertTrue(elapsedMillis < 30_000L, "Copying 1M attributes took " + elapsedMillis + " ms");
    }

    @Test
    @DisplayName("resources: repeated invocations allocate fresh containers without caching views")
    void repeatedInvocationsAllocateFreshContainersWithoutCaching() {
        // GIVEN
        classDataUnderTest.addAttribute(attributeOne);
        classDataUnderTest.addAttribute(attributeTwo);
        ImmutableList<IClassAttribute> reference = null;
        for (int i = 0; i < 100_000; i++) {
            ImmutableList<IClassAttribute> snapshot = classDataUnderTest.getAttributes();
            assertEquals(2, snapshot.size(), "Every invocation must return the stable content");
            if (reference == null) {
                reference = snapshot;
            } else {
                assertNotSame(reference, snapshot, "No view may be cached between invocations");
            }
        }
        assertEquals(reference, classDataUnderTest.getAttributes());
    }

    @Test
    @DisplayName("populated state: a null attribute makes the immutable snapshot construction fail fast")
    void nullAttributeIsRejectedByTheImmutableSnapshot() {
        // GIVEN - the backing ArrayList tolerates a null element, so registration succeeds
        classDataUnderTest.addAttribute(null);
        // WHEN / THEN - Guava's ImmutableList.copyOf(..) forbids null elements (checkElementNotNull),
        // therefore the accessor fails fast instead of handing out a list containing a null hole
        NullPointerException failure = assertThrows(NullPointerException.class, classDataUnderTest::getAttributes);
        assertNotNull(failure, "Guava's immutable collections reject null elements");
    }

    @Test
    @DisplayName("null tolerance: a null element inside the backing list aborts the immutable copy")
    void nullElementInsideBackingListAbortsTheImmutableCopy() throws Exception {
        // GIVEN a backing list holding a single null element
        installBackingList(classDataUnderTest, new ArrayList<>(Arrays.asList((IClassAttribute) null)));
        // WHEN / THEN ImmutableList.copyOf(..) rejects null elements (ObjectArrays.checkElementNotNull)
        NullPointerException failure = assertThrows(NullPointerException.class, classDataUnderTest::getAttributes);
        assertNotNull(failure, "A null element must not silently disappear from the snapshot");
    }

    @Test
    @DisplayName("null tolerance: mixed null/populated backing lists abort the immutable copy")
    void mixedNullAndNonNullElementsAbortTheImmutableCopy() throws Exception {
        // GIVEN
        installBackingList(classDataUnderTest, new ArrayList<>(Arrays.asList(attributeOne, null, attributeTwo)));
        // WHEN / THEN the copy step is not null tolerant: the whole snapshot construction fails
        NullPointerException failure = assertThrows(NullPointerException.class, classDataUnderTest::getAttributes);
        assertNotNull(failure, "A null in the middle must abort the copy instead of shifting the elements");
    }

    @Test
    @DisplayName("null tolerance: read-only APIs are unreachable for snapshots containing nulls")
    void readOnlyApisAreUnreachableForSnapshotsContainingNulls() throws Exception {
        // GIVEN
        installBackingList(classDataUnderTest, new ArrayList<>(Arrays.asList(attributeOne, null, attributeTwo)));
        // WHEN / THEN no read-only API can even be exercised, because the accessor fails first
        NullPointerException failure = assertThrows(NullPointerException.class, classDataUnderTest::getAttributes);
        assertNotNull(failure, "contains/indexOf/stream are never reached when the copy rejects nulls");
    }
}
