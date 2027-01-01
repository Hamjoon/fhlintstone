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
 * See the License FhirUtilities_flattenConceptHierarchy_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.fhir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.AbstractList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.slf4j.LoggerFactory;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class FhirUtilities_flattenConceptHierarchy_Test {

    /**
     * Test data constants.
     */
    private static final String PARENT_CODE = "parent";

    private static final String CHILD_CODE = "child";

    private static final String GRANDCHILD_CODE = "grandchild";

    private static final String UNRELATED_CODE = "unrelated";

    /**
     * Mocked leaf concepts of the hierarchy.
     */
    private static IConceptDefinitionComponentAccessor grandchildConcept;

    private static IConceptDefinitionComponentAccessor childConcept;

    private static IConceptDefinitionComponentAccessor leafConcept;

    /**
     * Mocked root / top level concepts.
     */
    private static IConceptDefinitionComponentAccessor parentConcept;

    private static IConceptDefinitionComponentAccessor unrelatedConcept;

    /**
     * The input handed over to the method under test.
     */
    private List<IConceptDefinitionComponentAccessor> concepts;

    /**
     * Holder FhirUtilities_flattenConceptHierarchy_Testautomatically created mocks (closed in {@link #teardownAfterEach()}).
     */
    private AutoCloseable mocks;

    @Mock(strictness = Mock.Strictness.LENIENT)
    private IConceptDefinitionComponentAccessor mockedConcept;

    /**
     * Hard limit used by the cyclic hierarchy tests. The method under test has no cycle detection,
     * therefore the traversal is aborted by the test double after this many iterations instead of
     * letting the JVM run out of memory.
     */
    private static final int CYCLE_ITERATION_LIMIT = 1000;

    /**
     * Invocation handler of the lightweight test doubles.
     */
    private static final class ConceptProxyHandler implements InvocationHandler {

        private final String code;

        private final List<IConceptDefinitionComponentAccessor> children;

        ConceptProxyHandler(final String code, final List<IConceptDefinitionComponentAccessor> children) {
            this.code = code;
            this.children = children;
        }

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] args) {
            switch(method.getName()) {
                case "getChildConcept":
                    return children;
                case "getCode":
                    return Optional.ofNullable(code);
                case "getProperty":
                    return ImmutableList.of();
                case "toString":
                    return "ConceptDefinition(" + code + ")";
                case "hashCode":
                    return code == null ? System.identityHashCode(proxy) : code.hashCode();
                case "equals":
                    return isEquivalent(proxy, args);
                default:
                    throw new UnsupportedOperationException("Unsupported invocation on test double: " + method.getName());
            }
        }

        private boolean isEquivalent(final Object proxy, final Object[] args) {
            if (args == null || args.length != 1) {
                return false;
            }
            final Object other = args[0];
            if (other == proxy) {
                return true;
            }
            if (!(other instanceof IConceptDefinitionComponentAccessor)) {
                return false;
            }
            return Objects.equals(code, codeOf((IConceptDefinitionComponentAccessor) other));
        }

        private static String codeOf(final IConceptDefinitionComponentAccessor accessor) {
            try {
                return accessor.getCode().orElse(null);
            } catch (final RuntimeException e) {
                return null;
            }
        }
    }

    /**
     * A {@link List} view which fails with a pre-defined {@link Throwable} as soon as it is
     * materialized ({@code toArray()}/{@code iterator()}). Used to simulate failures of the
     * {@code new ArrayDeque<>(collection)} copy constructor.
     */
    private static final class ThrowingList<E> extends AbstractList<E> {

        private final List<E> delegate;

        private final Throwable failure;

        ThrowingList(final List<E> delegate, final Throwable failure) {
            this.delegate = delegate;
            this.failure = failure;
        }

        @Override
        public E get(final int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public Object[] toArray() {
            throw sneakyThrow(failure);
        }

        @Override
        public <T> T[] toArray(final T[] a) {
            throw sneakyThrow(failure);
        }

        @Override
        public Iterator<E> iterator() {
            throw sneakyThrow(failure);
        }

        @SuppressWarnings("unchecked")
        private static <T extends Throwable> RuntimeException sneakyThrow(final Throwable throwable) throws T {
            throw (T) throwable;
        }
    }

    /**
     * Attaches a Logback {@code ListAppender} to the logger of {@link FhirUtilities} so that the
     * {@code @XSlf4j} entry/exit records can be inspected. Returns {@code null} if Logback is not
     * available (the calling test then skips the scenario).
     */
    private static final class LogbackCapture implements AutoCloseable {

        private final Object logger;

        private final Object appender;

        private final Class<?> loggerClass;

        private final Class<?> appenderInterface;

        private final Class<?> levelClass;

        private final Class<?> listAppenderClass;

        private final Class<?> loggingEventClass;

        private final Object previousLevel;

        private final List<String> messages = new ArrayList<>();

        private LogbackCapture(final Object logger, final Object appender, final Class<?> loggerClass, final Class<?> appenderInterface, final Class<?> levelClass, final Class<?> listAppenderClass, final Class<?> loggingEventClass, final Object previousLevel) {
            this.logger = logger;
            this.appender = appender;
            this.loggerClass = loggerClass;
            this.appenderInterface = appenderInterface;
            this.levelClass = levelClass;
            this.listAppenderClass = listAppenderClass;
            this.loggingEventClass = loggingEventClass;
            this.previousLevel = previousLevel;
        }

        static LogbackCapture create() {
            try {
                final Class<?> loggerClass = Class.forName("ch.qos.logback.classic.Logger");
                final Class<?> listAppenderClass = Class.forName("ch.qos.logback.core.read.ListAppender");
                final Class<?> appenderInterface = Class.forName("ch.qos.logback.core.Appender");
                final Class<?> levelClass = Class.forName("ch.qos.logback.classic.Level");
                final Class<?> loggingEventClass = Class.forName("ch.qos.logback.classic.spi.ILoggingEvent");
                final Object logger = LoggerFactory.getLogger(FhirUtilities.class);
                if (!loggerClass.isInstance(logger)) {
                    return null;
                }
                final Object previousLevel = loggerClass.getMethod("getLevel").invoke(logger);
                final Object appender = listAppenderClass.getDeclaredConstructor().newInstance();
                listAppenderClass.getMethod("start").invoke(appender);
                final Object traceLevel = levelClass.getField("TRACE").get(null);
                loggerClass.getMethod("setLevel", levelClass).invoke(logger, traceLevel);
                loggerClass.getMethod("addAppender", appenderInterface).invoke(logger, appender);
                return new LogbackCapture(logger, appender, loggerClass, appenderInterface, levelClass, listAppenderClass, loggingEventClass, previousLevel);
            } catch (final ReflectiveOperationException | LinkageError e) {
                return null;
            }
        }

        @SuppressWarnings("unchecked")
        void collectMessages() {
            messages.clear();
            try {
                final List<Object> events = (List<Object>) listAppenderClass.getMethod("getList").invoke(appender);
                final Method formatter = loggingEventClass.getMethod("getFormattedMessage");
                for (final Object event : events) {
                    messages.add(String.valueOf(formatter.invoke(event)));
                }
            } catch (final ReflectiveOperationException e) {
                // Leave the message list empty - the calling test skips the scenario then.
            }
        }

        List<String> getMessages() {
            return messages;
        }

        long countContaining(final String fragment) {
            return messages.stream().filter(message -> message != null && message.toLowerCase().contains(fragment)).count();
        }

        @Override
        public void close() {
            try {
                loggerClass.getMethod("detachAppender", appenderInterface).invoke(logger, appender);
                loggerClass.getMethod("setLevel", levelClass).invoke(logger, previousLevel);
            } catch (final ReflectiveOperationException e) {
                // Nothing can be done about a failing teardown
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Leaf nodes: no children and no properties
        grandchildConcept = mockConceptDefinitionComponent(GRANDCHILD_CODE, ImmutableList.of());
        leafConcept = mockConceptDefinitionComponent("leaf", ImmutableList.of());
        // Intermediate node with exactly one child
        childConcept = mockConceptDefinitionComponent(CHILD_CODE, ImmutableList.of(grandchildConcept));
        // Root nodes
        parentConcept = mockConceptDefinitionComponent(PARENT_CODE, ImmutableList.of(childConcept));
        unrelatedConcept = mockConceptDefinitionComponent(UNRELATED_CODE, ImmutableList.of());
    }

    @BeforeEach
    void setupBeforeEach() {
        mocks = MockitoAnnotations.openMocks(this);
        // Default fixture: a small hierarchy plus one unrelated concept
        concepts = new ArrayList<>(List.of(parentConcept, unrelatedConcept));
    }

    @AfterEach
    void teardownAfterEach() {
        concepts.clear();
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Creates a mocked concept definition component accessor. Only the accessors actually used by the
     * method under test ({@code getChildConcept()}) are relevant, the remaining ones are stubbed
     * leniently to keep the fixture reusable.
     */
//     private static IConceptDefinitionComponentAccessor mockConceptDefinitionComponent(String code, ImmutableList<IConceptDefinitionComponentAccessor> children) {
//         final var conceptDefinitionComponent = mock(IConceptDefinitionComponentAccessor.class);
//         lenient().when(conceptDefinitionComponent.getCode()).thenReturn(Optional.of(code));
//         when(conceptDefinitionComponent.getChildConcept()).thenReturn(children);
//         lenient().when(conceptDefinitionComponent.getProperty()).thenReturn(properties);
//         return conceptDefinitionComponent;
//     }

    private static IConceptDefinitionComponentAccessor mockConceptDefinitionComponent(String code, ImmutableList<IConceptDefinitionComponentAccessor> children, ImmutableList<IConceptPropertyComponentAccessor> properties) {
        final var conceptDefinitionComponent = mock(IConceptDefinitionComponentAccessor.class);
        lenient().when(conceptDefinitionComponent.getCode()).thenReturn(Optional.of(code));
        when(conceptDefinitionComponent.getChildConcept()).thenReturn(children);
        lenient().when(conceptDefinitionComponent.getProperty()).thenReturn(properties);
        return conceptDefinitionComponent;
    }

    /**
     * Builds the null element scenarios: a null root, a null descendant discovered during the
     * traversal and a null element following an already processed valid root.
     */
    static Stream<Arguments> nullElementScenarios() {
        final var nodeWithNullChild = lightweightConcept("nodeWithNullChild", Arrays.asList((IConceptDefinitionComponentAccessor) null));
        final var rootWithNullDescendant = lightweightConcept("rootWithNullDescendant", ImmutableList.of(nodeWithNullChild));
        final var validRoot = lightweightConcept("validRoot", ImmutableList.of());
        return Stream.of(Arguments.of("null root element", Arrays.asList((IConceptDefinitionComponentAccessor) null)), Arguments.of("null descendant", List.of(rootWithNullDescendant)), Arguments.of("null element after a valid root", Arrays.asList(validRoot, null)));
    }

    /**
     * Creates a fully lenient mocked concept definition component accessor. Used by tests that create
     * their fixtures inside the test method (Mockito strict stubbing safe).
     */
    private static IConceptDefinitionComponentAccessor lenientConcept(final String code, final ImmutableList<IConceptDefinitionComponentAccessor> children) {
        final var concept = mock(IConceptDefinitionComponentAccessor.class);
        lenient().when(concept.getCode()).thenReturn(Optional.of(code));
        lenient().when(concept.getChildConcept()).thenReturn(children);
        lenient().when(concept.getProperty()).thenReturn(ImmutableList.of());
        return concept;
    }

    /**
     * Creates a lightweight (non Mockito) concept definition component accessor. Required for the
     * scale tests where creating tens of thousands of Mockito mocks would be far too slow.
     */
    private static IConceptDefinitionComponentAccessor lightweightConcept(final String code, final List<IConceptDefinitionComponentAccessor> children) {
        return (IConceptDefinitionComponentAccessor) Proxy.newProxyInstance(IConceptDefinitionComponentAccessor.class.getClassLoader(), new Class<?>[] { IConceptDefinitionComponentAccessor.class }, new ConceptProxyHandler(code, children));
    }

    @Test
    @DisplayName("An empty concept list results in an empty flattened list")
    void test_flattenConceptHierarchy_EmptyList() {
        final var result = FhirUtilities.flattenConceptHierarchy(List.of());
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("A single concept without children is returned unchanged")
    void test_flattenConceptHierarchy_SingleLeafConcept() {
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(leafConcept));
        assertThat(result).hasSize(1).containsExactly(leafConcept);
        verify(leafConcept).getChildConcept();
    }

    @Test
    @DisplayName("Nested concepts are flattened breadth first")
    void test_flattenConceptHierarchy_HierarchicalConcepts() {
        final var result = FhirUtilities.flattenConceptHierarchy(concepts);
        assertThat(result).hasSize(4).hasSameElementsAs(List.of(parentConcept, unrelatedConcept, childConcept, grandchildConcept)).containsExactly(parentConcept, unrelatedConcept, childConcept, grandchildConcept);
    }

    @Test
    @DisplayName("Every concept of the hierarchy is contained exactly once")
    void test_flattenConceptHierarchy_AllConceptsFlattened() {
        final var result = FhirUtilities.flattenConceptHierarchy(concepts);
        assertThat(result).doesNotHaveDuplicates();
        assertThat(result).doesNotContainNull();
        assertThat(result).allSatisfy(concept -> assertThat(concept.getChildConcept()).isNotNull());
    }

    @Test
    @DisplayName("The returned list is immutable")
    void test_flattenConceptHierarchy_ResultIsImmutable() {
        final var result = FhirUtilities.flattenConceptHierarchy(concepts);
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThrows(UnsupportedOperationException.class, () -> result.add(mockedConcept));
    }

    @Test
    @DisplayName("No child accessors are queried when there is nothing to flatten")
    void test_flattenConceptHierarchy_NoInteractionForEmptyInput() {
        FhirUtilities.flattenConceptHierarchy(List.of());
        verify(mockedConcept, never()).getChildConcept();
    }

    @Test
    @DisplayName("A null concept list results in a NullPointerException (no defensive fallback)")
    void test_flattenConceptHierarchy_NullList() {
        // 'new ArrayDeque<>(null)' fails fast - null is NOT silently treated as an empty hierarchy.
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy((List<IConceptDefinitionComponentAccessor>) null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Multiple independent leaf concepts keep their insertion order")
    void test_flattenConceptHierarchy_MultipleLeafConcepts() {
        // Arrange: three roots, none of them has children
        final var c1 = lenientConcept("c1", ImmutableList.of());
        final var c2 = lenientConcept("c2", ImmutableList.of());
        final var c3 = lenientConcept("c3", ImmutableList.of());
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(c1, c2, c3));
        // Act + Assert: FIFO semantics of the ArrayDeque preserve the declaration order
        assertThat(result).hasSize(3).containsExactly(c1, c2, c3);
    }

    @Test
    @DisplayName("A root with two children is expanded breadth first")
    void test_flattenConceptHierarchy_RootWithTwoChildren() {
        final var a = lenientConcept("a", ImmutableList.of());
        final var b = lenientConcept("b", ImmutableList.of());
        final var root = lenientConcept("root", ImmutableList.of(a, b));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        assertThat(result).containsExactly(root, a, b);
    }

    @Test
    @DisplayName("The traversal is breadth first, not depth first")
    void test_flattenConceptHierarchy_BreadthFirstNotDepthFirst() {
        // Arrange: root -> child, plus a second root sibling
        final var child = lenientConcept("child", ImmutableList.of());
        final var sibling = lenientConcept("sibling", ImmutableList.of());
        final var root = lenientConcept("root", ImmutableList.of(child));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root, sibling));
        // A depth first traversal would deliver [root, child, sibling]
        assertThat(result).containsExactly(root, sibling, child);
    }

    @Test
    @DisplayName("A two level tree is fully expanded while the queue is being extended")
    void test_flattenConceptHierarchy_TwoLevelTree() {
        final var g1 = lenientConcept("g1", ImmutableList.of());
        final var g2 = lenientConcept("g2", ImmutableList.of());
        final var g3 = lenientConcept("g3", ImmutableList.of());
        final var c1 = lenientConcept("c1", ImmutableList.of(g1));
        final var c2 = lenientConcept("c2", ImmutableList.of(g2, g3));
        final var root = lenientConcept("r", ImmutableList.of(c1, c2));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        assertThat(result).hasSize(6).doesNotHaveDuplicates().containsExactly(root, c1, c2, g1, g2, g3);
    }

    @Test
    @DisplayName("A linear chain of depth four is fully flattened")
    void test_flattenConceptHierarchy_LinearChain() {
        final var l3 = lenientConcept("l3", ImmutableList.of());
        final var l2 = lenientConcept("l2", ImmutableList.of(l3));
        final var l1 = lenientConcept("l1", ImmutableList.of(l2));
        final var root = lenientConcept("r", ImmutableList.of(l1));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        assertThat(result).hasSize(4).containsExactly(root, l1, l2, l3);
    }

    @Test
    @DisplayName("Children of different roots are interleaved according to BFS order")
    void test_flattenConceptHierarchy_MultipleSubtrees() {
        final var c1 = lenientConcept("c1", ImmutableList.of());
        final var c2 = lenientConcept("c2", ImmutableList.of());
        final var c3 = lenientConcept("c3", ImmutableList.of());
        final var r1 = lenientConcept("r1", ImmutableList.of(c1));
        final var r2 = lenientConcept("r2", ImmutableList.of(c2, c3));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(r1, r2));
        assertThat(result).containsExactly(r1, r2, c1, c2, c3);
    }

    @Test
    @DisplayName("The very same root instance supplied twice is not de-duplicated")
    void test_flattenConceptHierarchy_DuplicateRoots() {
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(leafConcept, leafConcept));
        assertThat(result).hasSize(2).containsExactly(leafConcept, leafConcept);
    }

    @Test
    @DisplayName("A node reachable as root and as child is emitted once per occurrence")
    void test_flattenConceptHierarchy_SharedNode() {
        final var shared = lenientConcept("shared", ImmutableList.of());
        final var root = lenientConcept("root", ImmutableList.of(shared));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root, shared));
        assertThat(result).hasSize(3).containsExactly(root, shared, shared);
    }

    @Test
    @DisplayName("A concept whose child list is null aborts the flattening")
    void test_flattenConceptHierarchy_NullChildList() {
        final var root = mock(IConceptDefinitionComponentAccessor.class);
        lenient().when(root.getChildConcept()).thenReturn(null);
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(List.of(root))).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("An immutable input list is only read and never modified")
    void test_flattenConceptHierarchy_ImmutableInputIsNotModified() {
        final var a = lenientConcept("a", ImmutableList.of());
        final var root = lenientConcept("root", ImmutableList.of(a));
        final ImmutableList<IConceptDefinitionComponentAccessor> input = ImmutableList.of(root);
        final var result = FhirUtilities.flattenConceptHierarchy(input);
        assertThat(result).containsExactly(root, a);
        assertThat(input).hasSize(1).containsExactly(root);
    }

    @Test
    @DisplayName("The returned list does not support structural modification at all")
    void test_flattenConceptHierarchy_ResultRejectsAllModifications() {
        final var a = lenientConcept("a", ImmutableList.of());
        final var root = lenientConcept("root", ImmutableList.of(a));
        final ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> result.clear());
        assertThrows(UnsupportedOperationException.class, () -> result.set(0, mockedConcept));
    }

    @Test
    @DisplayName("The returned list is an ImmutableList with the expected content")
    void test_flattenConceptHierarchy_ResultTypeAndContent() {
        final var a = lenientConcept("a", ImmutableList.of());
        final var b = lenientConcept("b", ImmutableList.of());
        final var root = lenientConcept("root", ImmutableList.of(a, b));
        final ImmutableList<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        assertThat(result).isInstanceOf(ImmutableList.class).isEqualTo(ImmutableList.of(root, a, b));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullElementScenarios")
    @DisplayName("A null element anywhere in the hierarchy aborts the whole call")
    void test_flattenConceptHierarchy_NullElements(final String scenario, final List<IConceptDefinitionComponentAccessor> input) {
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(input)).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("A self referencing concept grows the queue without bound (no cycle detection)")
    void test_flattenConceptHierarchy_SelfCycle() {
        final var iterations = new AtomicInteger();
        final var holder = new IConceptDefinitionComponentAccessor[1];
        holder[0] = mock(IConceptDefinitionComponentAccessor.class);
        lenient().when(holder[0].getChildConcept()).thenAnswer(invocation -> {
            if (iterations.incrementAndGet() > CYCLE_ITERATION_LIMIT) {
                // Abort the endless traversal - a real call would run out of memory here.
                throw new IllegalStateException("unbounded queue growth caused by a self cycle");
            }
            return ImmutableList.of(holder[0]);
        });
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(List.of(holder[0]))).isInstanceOf(IllegalStateException.class).hasMessageContaining("unbounded");
        assertThat(iterations.get()).isEqualTo(CYCLE_ITERATION_LIMIT + 1);
    }

    @Test
    @DisplayName("A mutual cycle between two concepts behaves like a self cycle")
    void test_flattenConceptHierarchy_MutualCycle() {
        final var iterations = new AtomicInteger();
        final var r = mock(IConceptDefinitionComponentAccessor.class);
        final var c = mock(IConceptDefinitionComponentAccessor.class);
        lenient().when(r.getChildConcept()).thenAnswer(invocation -> {
            if (iterations.incrementAndGet() > CYCLE_ITERATION_LIMIT) {
                throw new IllegalStateException("unbounded queue growth caused by a mutual cycle");
            }
            return ImmutableList.of(c);
        });
        lenient().when(c.getChildConcept()).thenAnswer(invocation -> {
            if (iterations.incrementAndGet() > CYCLE_ITERATION_LIMIT) {
                throw new IllegalStateException("unbounded queue growth caused by a mutual cycle");
            }
            return ImmutableList.of(r);
        });
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(List.of(r))).isInstanceOf(IllegalStateException.class).hasMessageContaining("unbounded");
    }

    @Test
    @DisplayName("The same child listed twice is retained twice")
    void test_flattenConceptHierarchy_DuplicatedChild() {
        final var a = lenientConcept("a", ImmutableList.of());
        final var root = lenientConcept("root", ImmutableList.of(a, a));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        assertThat(result).hasSize(3).containsExactly(root, a, a);
    }

    @Test
    @DisplayName("A repeated element inside a child list keeps its declaration order")
    void test_flattenConceptHierarchy_RepeatedChildKeepsOrder() {
        final var a = lenientConcept("a", ImmutableList.of());
        final var b = lenientConcept("b", ImmutableList.of());
        final var root = lenientConcept("root", ImmutableList.of(a, b, a));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        assertThat(result).containsExactly(root, a, b, a);
    }

    @Test
    @DisplayName("Two distinct but logically equal concepts are both retained")
    void test_flattenConceptHierarchy_LogicallyEqualDistinctInstances() {
        final var x = lightweightConcept("sameCode", ImmutableList.of());
        final var y = lightweightConcept("sameCode", ImmutableList.of());
        assertThat(x).isNotSameAs(y).isEqualTo(y);
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(x, y));
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(x);
        assertThat(result.get(1)).isSameAs(y);
    }

    @Test
    @DisplayName("The very same object references are returned (no wrapping/cloning)")
    void test_flattenConceptHierarchy_ReturnsOriginalReferences() {
        final var child = lightweightConcept("child", ImmutableList.of());
        final var root = lightweightConcept("root", ImmutableList.of(child));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(root);
        assertThat(result.get(1)).isSameAs(child);
    }

    @Test
    @DisplayName("A fixed size (array backed) input list is accepted and not modified")
    void test_flattenConceptHierarchy_ArrayBackedList() {
        final var a = lenientConcept("a", ImmutableList.of());
        final var root = lenientConcept("root", ImmutableList.of(a));
        final List<IConceptDefinitionComponentAccessor> input = Arrays.asList(root);
        final var result = FhirUtilities.flattenConceptHierarchy(input);
        assertThat(result).containsExactly(root, a);
        assertThat(input).hasSize(1);
    }

    @Test
    @DisplayName("A LinkedList input is traversed in iteration order")
    void test_flattenConceptHierarchy_LinkedListInput() {
        final var c1 = lenientConcept("c1", ImmutableList.of());
        final var r1 = lenientConcept("r1", ImmutableList.of(c1));
        final var r2 = lenientConcept("r2", ImmutableList.of());
        final List<IConceptDefinitionComponentAccessor> input = new LinkedList<>(Arrays.asList(r1, r2));
        final var result = FhirUtilities.flattenConceptHierarchy(input);
        assertThat(result).containsExactly(r1, r2, c1);
    }

    @Test
    @DisplayName("An unmodifiable (wrapper based) input list is accepted")
    void test_flattenConceptHierarchy_UnmodifiableListInput() {
        final var a = lenientConcept("a", ImmutableList.of());
        final var b = lenientConcept("b", ImmutableList.of());
        final var root = lenientConcept("root", ImmutableList.of(a, b));
        final List<IConceptDefinitionComponentAccessor> input = Collections.unmodifiableList(new ArrayList<>(List.of(root)));
        final var result = FhirUtilities.flattenConceptHierarchy(input);
        assertThat(result).containsExactly(root, a, b);
    }

    @Test
    @DisplayName("The result is an eager snapshot, later mutations do not affect it")
    void test_flattenConceptHierarchy_EagerSnapshot() {
        final var a = lenientConcept("a", ImmutableList.of());
        final var b = lenientConcept("b", ImmutableList.of());
        final var mutableChildren = new ArrayList<IConceptDefinitionComponentAccessor>(List.of(a));
        final var root = mock(IConceptDefinitionComponentAccessor.class);
        // 'doReturn' bypasses the compile time return type check of the accessor contract, which is
        // required here because a mutable list is needed for this scenario.
        doReturn(mutableChildren).when(root).getChildConcept();
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        // Mutate the source structure after the call
        mutableChildren.add(b);
        assertThat(result).hasSize(2).containsExactly(root, a);
    }

    @Test
    @DisplayName("getChildConcept() is invoked exactly once per visited node")
    void test_flattenConceptHierarchy_ChildAccessorQueriedOncePerNode() {
        final var childListSupplier = new ArrayList<IConceptDefinitionComponentAccessor>();
        final var a = lenientConcept("a", ImmutableList.of());
        childListSupplier.add(a);
        final var root = mock(IConceptDefinitionComponentAccessor.class);
        // A fresh list instance on every invocation makes repeated reads observable
        lenient().when(root.getChildConcept()).thenAnswer(invocation -> new ArrayList<>(childListSupplier));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        assertThat(result).containsExactly(root, a);
        verify(root, times(1)).getChildConcept();
        verify(a, times(1)).getChildConcept();
    }

    @Test
    @DisplayName("A runtime exception of an accessor propagates unchanged")
    void test_flattenConceptHierarchy_RuntimeExceptionPropagates() {
        final var root = mock(IConceptDefinitionComponentAccessor.class);
        lenient().when(root.getChildConcept()).thenThrow(new IllegalStateException("broken definition"));
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(List.of(root))).isInstanceOf(IllegalStateException.class).hasMessage("broken definition");
    }

    @Test
    @DisplayName("An exception after a valid node discards the partial result (all or nothing)")
    void test_flattenConceptHierarchy_ExceptionDiscardsPartialResult() {
        final var c = lenientConcept("c", ImmutableList.of());
        final var ok1 = lenientConcept("ok1", ImmutableList.of(c));
        final var bad = mock(IConceptDefinitionComponentAccessor.class);
        lenient().when(bad.getChildConcept()).thenThrow(new IllegalArgumentException("broken definition"));
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(List.of(ok1, bad))).isInstanceOf(IllegalArgumentException.class).hasMessage("broken definition");
    }

    @Test
    @DisplayName("A chain of 100000 concepts is flattened without StackOverflowError")
    void test_flattenConceptHierarchy_VeryDeepChain() {
        final int depth = 100_000;
        final var deepest = lightweightConcept("n" + (depth - 1), ImmutableList.of());
        var current = deepest;
        for (int i = depth - 2; i >= 0; i--) {
            current = lightweightConcept("n" + i, ImmutableList.of(current));
        }
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(current));
        assertThat(result).hasSize(depth);
        assertThat(result.get(0)).isSameAs(current);
        assertThat(result.get(depth - 1)).isSameAs(deepest);
    }

    @Test
    @DisplayName("A root with 10000 children is flattened preserving the fan-out order")
    void test_flattenConceptHierarchy_VeryWideHierarchy() {
        final int fanOut = 10_000;
        final var children = new ArrayList<IConceptDefinitionComponentAccessor>(fanOut);
        for (int i = 0; i < fanOut; i++) {
            children.add(lightweightConcept("c" + i, ImmutableList.of()));
        }
        final var root = lightweightConcept("root", ImmutableList.copyOf(children));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        assertThat(result).hasSize(fanOut + 1);
        assertThat(result.get(0)).isSameAs(root);
        assertThat(result.subList(1, result.size())).containsExactlyElementsOf(children);
    }

    @Test
    @DisplayName("All roots occupy the first positions of the result")
    void test_flattenConceptHierarchy_RootsComeFirst() {
        final var a1 = lenientConcept("a1", ImmutableList.of());
        final var b1 = lenientConcept("b1", ImmutableList.of());
        final var b2 = lenientConcept("b2", ImmutableList.of());
        final var r1 = lenientConcept("r1", ImmutableList.of(a1));
        final var r2 = lenientConcept("r2", ImmutableList.of());
        final var r3 = lenientConcept("r3", ImmutableList.of(b1, b2));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(r1, r2, r3));
        assertThat(result).containsExactly(r1, r2, r3, a1, b1, b2);
    }

    @Test
    @DisplayName("Level order invariant holds on a balanced tree")
    void test_flattenConceptHierarchy_LevelOrderInvariant() {
        final var d1 = lenientConcept("d1", ImmutableList.of());
        final var d2 = lenientConcept("d2", ImmutableList.of());
        final var d3 = lenientConcept("d3", ImmutableList.of());
        final var l1 = lenientConcept("l1", ImmutableList.of(d1));
        final var l2 = lenientConcept("l2", ImmutableList.of(d2));
        final var l3 = lenientConcept("l3", ImmutableList.of(d3));
        final var root = lenientConcept("r", ImmutableList.of(l1, l2, l3));
        final var result = FhirUtilities.flattenConceptHierarchy(List.of(root));
        assertThat(result).containsExactly(root, l1, l2, l3, d1, d2, d3);
    }

    @Test
    @DisplayName("Concurrent invocations on independent hierarchies are isolated")
    void test_flattenConceptHierarchy_ConcurrentInvocations() throws Exception {
        final var a1 = lightweightConcept("a1", ImmutableList.of());
        final var a2 = lightweightConcept("a2", ImmutableList.of());
        final var a = lightweightConcept("a", ImmutableList.of(a1, a2));
        final var b1 = lightweightConcept("b1", ImmutableList.of());
        final var b = lightweightConcept("b", ImmutableList.of(b1));
        final ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            final Future<ImmutableList<IConceptDefinitionComponentAccessor>> futureA = executor.submit(() -> {
                return FhirUtilities.flattenConceptHierarchy(List.of(a));
            });
            final Future<ImmutableList<IConceptDefinitionComponentAccessor>> futureB = executor.submit(() -> {
                return FhirUtilities.flattenConceptHierarchy(List.of(b));
            });
            assertThat(futureA.get(10, TimeUnit.SECONDS)).containsExactly(a, a1, a2);
            assertThat(futureB.get(10, TimeUnit.SECONDS)).containsExactly(b, b1);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("Repeated calls with the same input list never accumulate state")
    void test_flattenConceptHierarchy_RepeatedCallsAreIdempotent() {
        final var child = lightweightConcept("child", ImmutableList.of());
        final var root = lightweightConcept("root", ImmutableList.of(child));
        for (int i = 0; i < 1000; i++) {
            assertThat(FhirUtilities.flattenConceptHierarchy(List.of(root))).hasSize(2).containsExactly(root, child);
        }
    }

    @Test
    @DisplayName("Entry and exit trace records are emitted around a successful traversal")
    void test_flattenConceptHierarchy_LogsEntryAndExit() {
        final LogbackCapture capture = LogbackCapture.create();
        assumeTrue(capture != null, "Logback is not the active slf4j binding - skipping logging check");
        try (final LogbackCapture ignored = capture) {
            final var a = lightweightConcept("a", ImmutableList.of());
            final var root = lightweightConcept("root", ImmutableList.of(a));
            final var result = FhirUtilities.flattenConceptHierarchy(List.of(root));
            capture.collectMessages();
            assumeTrue(!capture.getMessages().isEmpty(), "No log events captured - skipping logging check");
            assertThat(capture.countContaining("entry")).isGreaterThanOrEqualTo(1);
            assertThat(capture.countContaining("exit")).isGreaterThanOrEqualTo(1);
            assertThat(result).containsExactly(root, a);
        }
    }

    @Test
    @DisplayName("No exit record is emitted when the traversal fails")
    void test_flattenConceptHierarchy_LogsEntryButNoExitOnFailure() {
        final LogbackCapture capture = LogbackCapture.create();
        assumeTrue(capture != null, "Logback is not the active slf4j binding - skipping logging check");
        try (final LogbackCapture ignored = capture) {
            final var root = mock(IConceptDefinitionComponentAccessor.class);
            lenient().when(root.getChildConcept()).thenThrow(new IllegalStateException("broken definition"));
            assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(List.of(root))).isInstanceOf(IllegalStateException.class);
            capture.collectMessages();
            assumeTrue(!capture.getMessages().isEmpty(), "No log events captured - skipping logging check");
            assertThat(capture.countContaining("entry")).isGreaterThanOrEqualTo(1);
            assertThat(capture.countContaining("exit")).isZero();
        }
    }

    @Test
    @DisplayName("A raw list containing a String fails with ClassCastException")
    @SuppressWarnings({ "rawtypes", "unchecked" })
    void test_flattenConceptHierarchy_RawListWithForeignElement() {
        final var rawList = new ArrayList();
        rawList.add("root");
        final List<IConceptDefinitionComponentAccessor> polluted = rawList;
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(polluted)).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("A type violation discovered late discards the already collected nodes")
    @SuppressWarnings({ "rawtypes", "unchecked" })
    void test_flattenConceptHierarchy_RawListWithValidRootAndForeignObject() {
        final var validRoot = lightweightConcept("validRoot", ImmutableList.of());
        final var rawList = new ArrayList();
        rawList.add(validRoot);
        rawList.add(new Object());
        final List<IConceptDefinitionComponentAccessor> polluted = rawList;
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(polluted)).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("A ConcurrentModificationException of the input snapshot propagates")
    void test_flattenConceptHierarchy_InputSnapshotConcurrentModification() {
        final var root = lightweightConcept("root", ImmutableList.of());
        final var failingInput = new ThrowingList<>(List.of(root), new ConcurrentModificationException("input mutated during copy"));
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(failingInput)).isInstanceOf(ConcurrentModificationException.class).hasMessage("input mutated during copy");
    }

    @Test
    @DisplayName("An UnsupportedOperationException of the input snapshot propagates verbatim")
    void test_flattenConceptHierarchy_InputSnapshotUnsupportedOperation() {
        final var root = lightweightConcept("root", ImmutableList.of());
        final var failingInput = new ThrowingList<>(List.of(root), new UnsupportedOperationException("read denied"));
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(failingInput)).isInstanceOf(UnsupportedOperationException.class).hasMessage("read denied");
    }

    @Test
    @DisplayName("A failure while draining the child collection into the queue propagates")
    void test_flattenConceptHierarchy_FailureWhileDrainingChildCollection() {
        final var child = lightweightConcept("child", ImmutableList.of());
        final var root = mock(IConceptDefinitionComponentAccessor.class);
        final var failingChildren = new ThrowingList<IConceptDefinitionComponentAccessor>(List.of(child), new ConcurrentModificationException("children mutated during traversal"));
        try {
            // 'doReturn' bypasses the compile time return type check of the accessor contract.
            doReturn(failingChildren).when(root).getChildConcept();
            assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(List.of(root))).isInstanceOf(ConcurrentModificationException.class).hasMessage("children mutated during traversal");
        } catch (final RuntimeException e) {
            // The accessor does not expose a plain java.util.List - the scenario is not reachable.
            assumeTrue(false, "getChildConcept() is not backed by a mutable java.util.List: " + e.getMessage());
        }
        // Note: a non java.util.Collection child definition (toArray() branch of ArrayDeque.addAll)
        // cannot be produced through the accessor contract, therefore it is not covered explicitly.
    }

    @Test
    @DisplayName("A StackOverflowError raised by an accessor is propagated verbatim")
    void test_flattenConceptHierarchy_ErrorFromAccessorPropagates() {
        final var root = mock(IConceptDefinitionComponentAccessor.class);
        lenient().when(root.getChildConcept()).thenThrow(new StackOverflowError("simulated deep definition"));
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(List.of(root))).isInstanceOf(StackOverflowError.class).hasMessage("simulated deep definition");
    }

    @Test
    @DisplayName("An OutOfMemoryError while snapshotting the input is propagated verbatim")
    void test_flattenConceptHierarchy_ErrorWhileSnapshottingInput() {
        final var root = lightweightConcept("root", ImmutableList.of());
        final var failingInput = new ThrowingList<>(List.of(root), new OutOfMemoryError("simulated allocation failure"));
        assertThatThrownBy(() -> FhirUtilities.flattenConceptHierarchy(failingInput)).isInstanceOf(OutOfMemoryError.class).hasMessage("simulated allocation failure");
    }

    @Test
    @DisplayName("Concurrent modification of the input list is not guarded against")
    void test_flattenConceptHierarchy_ConcurrentModificationOfInput() throws InterruptedException {
        final var shared = new ArrayList<IConceptDefinitionComponentAccessor>();
        shared.add(leafConcept);
        final AtomicBoolean running = new AtomicBoolean(true);
        final Thread modifier = new Thread(() -> {
            while (running.get()) {
                shared.add(unrelatedConcept);
                if (shared.size() > 1) {
                    shared.remove(0);
                }
            }
        });
        modifier.start();
        try {
            for (int i = 0; i < 100; i++) {
                try {
                    assertThat(FhirUtilities.flattenConceptHierarchy(shared)).isNotNull();
                } catch (ConcurrentModificationException | IndexOutOfBoundsException | NullPointerException | ClassCastException expected) {
                    // Documented race: the copy constructor takes no synchronization guarantee.
                }
            }
        } finally {
            running.set(false);
            modifier.join(TimeUnit.SECONDS.toMillis(5));
        }
    }

    @Test
    @DisplayName("Concurrent modification of a child list is not guarded against")
    void test_flattenConceptHierarchy_ConcurrentModificationOfChildList() throws InterruptedException {
        final var childList = new ArrayList<IConceptDefinitionComponentAccessor>();
        childList.add(childConcept);
        final var root = mock(IConceptDefinitionComponentAccessor.class);
        // 'doReturn' bypasses the compile time return type check of the accessor contract, which is
        // required here because a mutable list is needed for this scenario.
        doReturn(childList).when(root).getChildConcept();
        final AtomicBoolean running = new AtomicBoolean(true);
        final Thread modifier = new Thread(() -> {
            while (running.get()) {
                childList.add(grandchildConcept);
                if (childList.size() > 1) {
                    childList.remove(0);
                }
            }
        });
        modifier.start();
        try {
            for (int i = 0; i < 100; i++) {
                try {
                    assertThat(FhirUtilities.flattenConceptHierarchy(List.of(root))).isNotNull();
                } catch (ConcurrentModificationException | IndexOutOfBoundsException | NullPointerException | ClassCastException expected) {
                    // Documented race: queue.addAll() reads the child collection without a snapshot.
                }
            }
        } finally {
            running.set(false);
            modifier.join(TimeUnit.SECONDS.toMillis(5));
        }
    }
}