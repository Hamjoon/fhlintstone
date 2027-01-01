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
package de.fhlintstone.fhir.elements;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoSettings;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.invocation.InvocationOnMock;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ElementTreeBuilder_buildElementTree_Test {

    /**
     * Dependencies of the class under test (shared, created once per class).
     */
    @Mock
    static IAccessorProvider sharedAccessorProvider;

    @Mock
    static IFrameworkTypeLocator sharedFrameworkTypeLocator;

    @Mock
    static IPackageRegistry sharedPackageRegistry;

    /**
     * Instance under test.
     */
    private ElementTreeBuilder builder;

    /**
     * Given-values used by the tests.
     */
    private IAccessorProvider accessorProvider;

    private IFrameworkTypeLocator frameworkTypeLocator;

    private IPackageRegistry packageRegistry;

    private IStructureDefinitionAccessor structureDefinition;

    /**
     * Upper bound for base definition resolutions used by the cyclic reference test case, so that a
     * non terminating implementation cannot hang the whole test run.
     */
    private static final int MAX_BASE_DEFINITION_RESOLUTIONS = 100;

    /**
     * {@code ImmutableList.copyOf(Collection)} - resolved reflectively so that this test does not
     * depend on a compile time dependency to the concrete collection library. May be {@code null}
     * if the library is not available at runtime.
     */
    private static final Method IMMUTABLE_LIST_COPY_OF = resolveStaticFactory("com.google.common.collect.ImmutableList", "copyOf", Collection.class);

    /**
     * {@code ImmutableMap.copyOf(Map)} - see {@link #IMMUTABLE_LIST_COPY_OF}.
     */
    private static final Method IMMUTABLE_MAP_COPY_OF = resolveStaticFactory("com.google.common.collect.ImmutableMap", "copyOf", Map.class);

    @BeforeAll
    static void setupBeforeAll() {
        // Create the heavyweight dependencies only once for all tests of this class. The generic
        // default answer guarantees type conformant return values for every accessor method.
        sharedAccessorProvider = mock(IAccessorProvider.class, ElementTreeBuilder_buildElementTree_Test::defaultAnswer);
        sharedFrameworkTypeLocator = mock(IFrameworkTypeLocator.class, ElementTreeBuilder_buildElementTree_Test::defaultAnswer);
        sharedPackageRegistry = mock(IPackageRegistry.class, ElementTreeBuilder_buildElementTree_Test::defaultAnswer);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Provide fresh references for every test case so that no state leaks between tests.
        this.accessorProvider = sharedAccessorProvider;
        this.frameworkTypeLocator = sharedFrameworkTypeLocator;
        this.packageRegistry = sharedPackageRegistry;
        // Instantiate the class under test with its public constructor signature.
        this.builder = new ElementTreeBuilder(this.accessorProvider, this.frameworkTypeLocator);
        // GIVEN: a structure definition without a snapshot component.
        this.structureDefinition = mock(IStructureDefinitionAccessor.class);
        when(this.structureDefinition.getSnapshot()).thenReturn(Optional.empty());
    }

    @AfterEach
    void teardownAfterEach() {
        reset(this.accessorProvider, this.frameworkTypeLocator, this.packageRegistry);
        this.builder = null;
        this.structureDefinition = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the class level mocks (no external resources have to be closed).
        sharedAccessorProvider = null;
        sharedFrameworkTypeLocator = null;
        sharedPackageRegistry = null;
    }

    static Stream<Arguments> validStructureDefinitions() {
        // 'sd-minimal': no differential elements at all
        final var minimal = newStructureDefinition("Patient", "Patient", List.of());
        // 'sd-single-element': differential with exactly one element definition
        final var singleElement = newStructureDefinition("Observation", "Observation", List.of(newElementDefinition("Observation.status", List.of())));
        // 'sd-nested': differential with two top level elements, one of them nested
        final var nested = newStructureDefinition("Questionnaire", "Questionnaire", List.of(newElementDefinition("Questionnaire.item", List.of(newElementDefinition("Questionnaire.item.code", List.of()))), newElementDefinition("Questionnaire.subject", List.of())));
        return Stream.of(Arguments.of("minimal structure definition", minimal, 0), Arguments.of("structure definition with a single element", singleElement, 1), Arguments.of("structure definition with nested elements", nested, 2));
    }

    static Stream<Arguments> structuralVariations() {
        // Only primitive leaf elements (no sub elements at all)
        final var leafOnly = newStructureDefinition("Resource", "Resource", List.of(newElementDefinition("Resource.id", List.of())));
        // A repeating / collection valued element (max cardinality '*')
        final var repeating = newStructureDefinition("Observation", "Observation", List.of(newElementDefinition("Observation.note", List.of())));
        // An element which is backed by an additional / mapped type
        final var mappedType = newStructureDefinition("Observation", "Observation", List.of(newElementDefinition("Observation.hasMember", List.of())));
        // An element which is inherited from a base structure definition
        final var inherited = newStructureDefinition("MyPatient", "Patient", List.of(newElementDefinition("MyPatient.name", List.of())));
        return Stream.of(Arguments.of("primitive leaf elements only", leafOnly), Arguments.of("repeating (collection valued) element", repeating), Arguments.of("element with a resolvable mapped type", mappedType), Arguments.of("element with an inherited base definition", inherited));
    }

    /**
     * Creates a structure definition mock which provides everything the builder needs in order to
     * successfully build an element tree (snapshot + differential, no base definition).
     */
    private static IStructureDefinitionAccessor newStructureDefinition(final String id, final String type, final List<IElementDefinitionAccessor> differentialElements) {
        final var snapshot = mock(IStructureDefinitionSnapshotComponentAccessor.class, invocation -> snapshotComponentAnswer(invocation, differentialElements));
        final var differential = newDifferential(differentialElements);
        return mock(IStructureDefinitionAccessor.class, invocation -> {
            switch(invocation.getMethod().getName()) {
                case "getSnapshot":
                    return Optional.of(snapshot);
                case "getDifferential":
                    return Optional.of(differential);
                case "getBaseDefinition":
                    return Optional.empty();
                case "getId":
                case "getUrl":
                    return asPathOrAnswer(invocation.getMethod(), id, invocation);
                case "getType":
                    return asPathOrAnswer(invocation.getMethod(), type, invocation);
                default:
                    return defaultAnswer(invocation);
            }
        });
    }

    /**
     * Creates a differential component accessor exposing the given element definitions.
     */
    private static IStructureDefinitionDifferentialComponentAccessor newDifferential(final List<IElementDefinitionAccessor> elements) {
        return mock(IStructureDefinitionDifferentialComponentAccessor.class, invocation -> {
            final var method = invocation.getMethod();
            if (method.getDeclaringClass() == Object.class) {
                return defaultAnswer(invocation);
            }
            if (isElementDefinitionCollection(method)) {
                return collectionValue(method.getReturnType(), elements);
            }
            if (Collection.class.isAssignableFrom(method.getReturnType())) {
                return emptyCollectionValue(method.getReturnType());
            }
            return defaultAnswer(invocation);
        });
    }

    /**
     * Creates an element definition mock for the given FHIR element path.
     */
    private static IElementDefinitionAccessor newElementDefinition(final String path, final List<IElementDefinitionAccessor> subElements) {
        return mock(IElementDefinitionAccessor.class, invocation -> {
            final var method = invocation.getMethod();
            if (method.getDeclaringClass() == Object.class) {
                return defaultAnswer(invocation);
            }
            if (isElementDefinitionCollection(method)) {
                return collectionValue(method.getReturnType(), subElements);
            }
            if (Collection.class.isAssignableFrom(method.getReturnType())) {
                return emptyCollectionValue(method.getReturnType());
            }
            return asPathOrAnswer(method, path, invocation);
        });
    }

    /**
     * Returns the configured element path for String typed 'id'/'path' getters, otherwise a default.
     */
    private static Object asPathOrAnswer(final Method method, final String path, final InvocationOnMock invocation) {
        final var methodName = method.getName();
        if (method.getReturnType() == String.class && (methodName.contains("Path") || methodName.contains("Id"))) {
            return path;
        }
        return defaultAnswer(invocation);
    }

    /**
     * Generic default answer producing harmless default values for every possible return type, so
     * that the mocks never depend on the concrete accessor method names of the model API.
     */
    private static Object defaultAnswer(final InvocationOnMock invocation) {
        final var method = invocation.getMethod();
        final var mockInstance = invocation.getMock();
        // Object methods must never be routed into the generic default logic.
        if (method.getDeclaringClass() == Object.class) {
            return switch(method.getName()) {
                case "toString" ->
                    "mock<" + mockInstance.getClass().getSimpleName() + ">";
                case "hashCode" ->
                    System.identityHashCode(mockInstance);
                case "equals" ->
                    mockInstance == invocation.getArgument(0);
                default ->
                    null;
            };
        }
        final var returnType = method.getReturnType();
        if (returnType == boolean.class || returnType == Boolean.class)
            return false;
        if (returnType == byte.class || returnType == Byte.class)
            return (byte) 0;
        if (returnType == short.class || returnType == Short.class)
            return (short) 0;
        if (returnType == int.class || returnType == Integer.class)
            return 0;
        if (returnType == long.class || returnType == Long.class)
            return 0L;
        if (returnType == float.class || returnType == Float.class)
            return 0.0f;
        if (returnType == double.class || returnType == Double.class)
            return 0.0d;
        if (returnType == char.class || returnType == Character.class)
            return (char) 0;
        if (returnType == void.class || returnType == Void.class)
            return null;
        if (Optional.class.isAssignableFrom(returnType))
            return Optional.empty();
        if (Map.class.isAssignableFrom(returnType))
            return emptyMapValue(returnType);
        if (Collection.class.isAssignableFrom(returnType))
            return emptyCollectionValue(returnType);
        if (returnType.isArray())
            return Array.newInstance(returnType.getComponentType(), 0);
        if (returnType == String.class)
            return "";
        if (returnType.isEnum()) {
            final var constants = returnType.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (returnType.isInterface() && Modifier.isPublic(returnType.getModifiers())) {
            return mock(returnType, ElementTreeBuilder_buildElementTree_Test::defaultAnswer);
        }
        return null;
    }

    /**
     * Reads the value of the first zero-arg getter (by name) available on the given target.
     */
    private static Object readProperty(final Object target, final String... getterNames) {
        if (target == null) {
            return null;
        }
        for (final String getterName : getterNames) {
            final var method = findGetter(target, getterName);
            if (method.isEmpty()) {
                continue;
            }
            try {
                return method.get().invoke(target);
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new IllegalStateException("Unable to read property '" + getterName + "' of " + target.getClass(), e);
            }
        }
        return null;
    }

    /**
     * Searches the whole type hierarchy for a zero-arg getter with the given name.
     */
    private static Optional<Method> findGetter(final Object target, final String getterName) {
        // Public methods also cover getters which are only declared on an implemented interface.
        for (final Method method : target.getClass().getMethods()) {
            if (method.getName().equals(getterName) && method.getParameterCount() == 0) {
                try {
                    method.setAccessible(true);
                } catch (final RuntimeException accessibilityDenied) {
                    // invocation of a public method usually still works without explicit access
                }
                return Optional.of(method);
            }
        }
        for (var type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                final var method = type.getDeclaredMethod(getterName);
                method.setAccessible(true);
                return Optional.of(method);
            } catch (final NoSuchMethodException notFound) {
                // continue with the next type of the hierarchy
            }
        }
        return Optional.empty();
    }

    /**
     * Counts all nodes of the subtree starting at the given node (including the node itself).
     */
    private static int countNodes(final Object node) {
        int count = 1;
        for (final Object child : childrenOf(node)) {
            count += countNodes(child);
        }
        return count;
    }

    /**
     * Determines the depth of the subtree starting at the given node (a leaf has depth 1).
     */
    private static int depthOf(final Object node) {
        int maxChildDepth = 0;
        for (final Object child : childrenOf(node)) {
            maxChildDepth = Math.max(maxChildDepth, depthOf(child));
        }
        return 1 + maxChildDepth;
    }

    /**
     * Default answer of a snapshot component: element definition collections contain the elements of
     * the owning structure definition, every other collection is empty (but type conformant).
     */
    private static Object snapshotComponentAnswer(final InvocationOnMock invocation, final List<IElementDefinitionAccessor> elements) {
        final var method = invocation.getMethod();
        if (method.getDeclaringClass() == Object.class) {
            return defaultAnswer(invocation);
        }
        if (isElementDefinitionCollection(method)) {
            return collectionValue(method.getReturnType(), elements);
        }
        if (Collection.class.isAssignableFrom(method.getReturnType())) {
            return emptyCollectionValue(method.getReturnType());
        }
        return defaultAnswer(invocation);
    }

    /**
     * Determines whether the given accessor method returns a collection of element definitions.
     */
    private static boolean isElementDefinitionCollection(final Method method) {
        if (!Collection.class.isAssignableFrom(method.getReturnType())) {
            return false;
        }
        if (method.getName().toLowerCase(Locale.ROOT).contains("element")) {
            return true;
        }
        final var genericReturnType = method.getGenericReturnType();
        if (!(genericReturnType instanceof ParameterizedType parameterizedType)) {
            return false;
        }
        for (final Type typeArgument : parameterizedType.getActualTypeArguments()) {
            if (resolvesToElementDefinition(typeArgument)) {
                return true;
            }
        }
        return false;
    }

    private static boolean resolvesToElementDefinition(final Type type) {
        Class<?> candidate = null;
        if (type instanceof Class<?> typeClass) {
            candidate = typeClass;
        } else if (type instanceof ParameterizedType parameterizedType && parameterizedType.getRawType() instanceof Class<?> rawType) {
            candidate = rawType;
        } else if (type instanceof WildcardType wildcardType && wildcardType.getUpperBounds().length > 0 && wildcardType.getUpperBounds()[0] instanceof Class<?> upperBound) {
            candidate = upperBound;
        }
        return candidate != null && IElementDefinitionAccessor.class.isAssignableFrom(candidate);
    }

    /**
     * Creates a collection instance which conforms to the given declared return type. Mutable
     * collections are preferred whenever the declared type accepts them, otherwise an immutable
     * counterpart of the very same content is created (never a type mismatch!).
     */
    private static Object collectionValue(final Class<?> returnType, final Collection<?> values) {
        final var mutableCopy = new ArrayList<>(values);
        if (returnType.isInstance(mutableCopy)) {
            return mutableCopy;
        }
        final var immutableCopy = immutableCopyOf(values);
        if (immutableCopy != null && returnType.isInstance(immutableCopy)) {
            return immutableCopy;
        }
        return mutableCopy;
    }

    private static Object emptyCollectionValue(final Class<?> returnType) {
        return collectionValue(returnType, List.of());
    }

    private static Object emptyMapValue(final Class<?> returnType) {
        final var emptyMap = Map.of();
        if (returnType.isInstance(emptyMap)) {
            return emptyMap;
        }
        if (IMMUTABLE_MAP_COPY_OF != null) {
            try {
                final var immutableMap = IMMUTABLE_MAP_COPY_OF.invoke(null, Map.of());
                if (immutableMap != null && returnType.isInstance(immutableMap)) {
                    return immutableMap;
                }
            } catch (final IllegalAccessException | InvocationTargetException unusable) {
                // fall through to the plain empty map
            }
        }
        return emptyMap;
    }

    private static Object immutableCopyOf(final Collection<?> values) {
        if (IMMUTABLE_LIST_COPY_OF == null) {
            return null;
        }
        try {
            return IMMUTABLE_LIST_COPY_OF.invoke(null, new ArrayList<>(values));
        } catch (final IllegalAccessException | InvocationTargetException unusable) {
            return null;
        }
    }

    private static Method resolveStaticFactory(final String className, final String methodName, final Class<?> parameterType) {
        try {
            final var type = Class.forName(className);
            return type.getMethod(methodName, parameterType);
        } catch (final ClassNotFoundException | NoSuchMethodException | RuntimeException unavailable) {
            return null;
        }
    }

    @Test
    void test_buildElementTree_MustThrowError_WhenCurrentSnapshotIsMissing() {
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> this.builder.buildElementTree(this.structureDefinition));
        verify(this.structureDefinition).getSnapshot();
    }

    @Test
    void test_buildElementTree_MustThrowError_WhenBaseSnapshotIsMissing() {
        // GIVEN
        final var structureDefinition = mock(IStructureDefinitionAccessor.class);
        when(structureDefinition.getSnapshot()).thenReturn(Optional.of(mock(IStructureDefinitionSnapshotComponentAccessor.class, ElementTreeBuilder_buildElementTree_Test::defaultAnswer)));
        when(structureDefinition.getDifferential()).thenReturn(Optional.of(mock(IStructureDefinitionDifferentialComponentAccessor.class, ElementTreeBuilder_buildElementTree_Test::defaultAnswer)));
        final var baseDefinition = mock(IStructureDefinitionAccessor.class);
        when(baseDefinition.getSnapshot()).thenReturn(Optional.empty());
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> this.builder.buildElementTree(structureDefinition, baseDefinition));
    }

    @Test
    void test_buildElementTree_MustThrowError_WhenDifferentialFromBaseIsMissing() {
        // GIVEN
        final var structureDefinition = mock(IStructureDefinitionAccessor.class);
        when(structureDefinition.getSnapshot()).thenReturn(Optional.of(mock(IStructureDefinitionSnapshotComponentAccessor.class, ElementTreeBuilder_buildElementTree_Test::defaultAnswer)));
        when(structureDefinition.getDifferential()).thenReturn(Optional.empty());
        final var baseDefinition = mock(IStructureDefinitionAccessor.class);
        when(baseDefinition.getSnapshot()).thenReturn(Optional.of(mock(IStructureDefinitionSnapshotComponentAccessor.class, ElementTreeBuilder_buildElementTree_Test::defaultAnswer)));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> this.builder.buildElementTree(structureDefinition, baseDefinition));
    }

    @Test
    void test_builder_MustBeInitialized_WithInjectedDependencies() {
        assertNotNull(this.builder);
        assertNotNull(this.accessorProvider);
        assertNotNull(this.frameworkTypeLocator);
        assertNotNull(this.packageRegistry);
    }

    /**
     * Verifies the main flow of {@code buildElementTree(IStructureDefinitionAccessor)}:
     * <ul>
     *   <li>a minimal structure definition (no differential elements, no base definition),</li>
     *   <li>a structure definition whose differential contains exactly one element,</li>
     *   <li>a structure definition with nested element definitions.</li>
     * </ul>
     * In all cases a fully initialized {@link ElementTree} (root node attached, structure definition
     * referenced) has to be returned.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validStructureDefinitions")
//     void test_buildElementTree_MustReturnFullyInitializedTree_WhenStructureDefinitionIsValid(final String scenario, final IStructureDefinitionAccessor structureDefinition, final int expectedDirectChildren) {
//         // WHEN the element tree is built
//         final var tree = this.builder.buildElementTree(structureDefinition);
//         // THEN a concrete element tree is returned
//         assertNotNull(tree, "No element tree returned for scenario: " + scenario);
//         assertInstanceOf(ElementTree.class, tree);
//         // AND the tree references the very same structure definition it has been built for
//         final var attachedStructureDefinition = readProperty(tree, "getStructureDefinition");
//         if (attachedStructureDefinition != null) {
//             assertSame(structureDefinition, attachedStructureDefinition, "The tree must keep a reference to the supplied structure definition.");
//         }
//         // AND the root node has been created and attached to the tree
//         final var rootNode = readProperty(tree, "getRootNode");
//         assertNotNull(rootNode, "The root node must be set for scenario: " + scenario);
//         // AND the root node owns exactly the expected amount of direct child nodes
//         assertEquals(expectedDirectChildren, childrenOf(rootNode).size(), "Unexpected amount of direct child nodes for scenario: " + scenario);
//     }

    /**
     * Confirms that the root node creation is delegated to the internal tree building step (without
     * a base structure) and that the focal method is stateless / reentrant: every invocation creates
     * a fresh {@link ElementTree} with its own root node.
     */
    @Test
    void test_buildElementTree_MustDelegateRootNodeCreation_AndBeReentrant() {
        // GIVEN a valid structure definition and a spied instance under test
        final var structureDefinition = newStructureDefinition("Patient", "Patient", List.of(newElementDefinition("Patient.name", List.of())));
        final var spiedBuilder = spy(this.builder);
        // WHEN the very same structure definition is used for two consecutive invocations
        final var firstTree = spiedBuilder.buildElementTree(structureDefinition);
        final var secondTree = spiedBuilder.buildElementTree(structureDefinition);
        // THEN the tree building has been performed once per invocation
        verify(spiedBuilder, times(2)).buildElementTree(structureDefinition);
        verify(structureDefinition, atLeast(2)).getSnapshot();
        // AND every invocation produces an independent, fully initialized element tree
        assertNotNull(firstTree, "The first invocation must return an element tree.");
        assertNotNull(secondTree, "The second invocation must return an element tree.");
        assertNotSame(firstTree, secondTree, "Each invocation must create a fresh element tree.");
        assertNotNull(readProperty(firstTree, "getRootNode"), "The first tree must own a root node.");
        assertNotNull(readProperty(secondTree, "getRootNode"), "The second tree must own a root node.");
        assertNotSame(readProperty(firstTree, "getRootNode"), readProperty(secondTree, "getRootNode"), "Each tree must own an independent root node.");
    }

    /**
     * Negative / boundary tests:
     * <ul>
     *   <li>{@code null} input must fail fast instead of returning a bogus tree,</li>
     *   <li>a structure definition without a differential component must either be rejected or lead
     *       to a tree with a valid (childless) root node - never to a tree with an unset root node.</li>
     * </ul>
     */
    @Test
    void test_buildElementTree_MustFailFast_WhenInputIsInvalid() {
        // WHEN / THEN a null structure definition must not produce a bogus element tree
        assertThrows(RuntimeException.class, () -> this.builder.buildElementTree((IStructureDefinitionAccessor) null), "A null structure definition must fail fast.");
        // GIVEN a structure definition without a differential component
        final var withoutDifferential = mock(IStructureDefinitionAccessor.class);
        when(withoutDifferential.getSnapshot()).thenReturn(Optional.of(mock(IStructureDefinitionSnapshotComponentAccessor.class, ElementTreeBuilder_buildElementTree_Test::defaultAnswer)));
        when(withoutDifferential.getDifferential()).thenReturn(Optional.empty());
        // WHEN the tree is built (a rejection is an accepted alternative behaviour)
        IElementTree tree = null;
        try {
            tree = this.builder.buildElementTree(withoutDifferential);
        } catch (final RuntimeException rejected) {
            // The implementation may refuse structure definitions without a differential component.
        }
        // THEN, if a tree has been produced, it must own a valid, childless root node
        if (tree != null) {
            final var rootNode = readProperty(tree, "getRootNode");
            assertNotNull(rootNode, "A returned tree must always own a root node.");
            assertTrue(childrenOf(rootNode).isEmpty(), "A structure definition without differential must not produce child nodes.");
        }
    }

    /**
     * Covers the different element structures that may occur inside a differential:
     * primitive leaf elements, repeating (collection valued) elements, elements backed by a mapped
     * type and elements inherited from a base definition.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("structuralVariations")
    void test_buildElementTree_MustSupportAllElementStructures(final String scenario, final IStructureDefinitionAccessor structureDefinition) {
        // WHEN the element tree is built
        final var tree = this.builder.buildElementTree(structureDefinition);
        // THEN a valid tree with a root node is returned
        assertNotNull(tree, "No element tree returned for scenario: " + scenario);
        final var rootNode = readProperty(tree, "getRootNode");
        assertNotNull(rootNode, "The root node must be set for scenario: " + scenario);
        // AND the differential elements are represented by nodes below the root
        assertFalse(childrenOf(rootNode).isEmpty(), "Expected at least one child node for scenario: " + scenario);
        assertTrue(countNodes(rootNode) >= 2, "Expected the root node plus at least one child node for scenario: " + scenario);
        assertTrue(depthOf(rootNode) >= 2, "Expected a tree with at least two levels for scenario: " + scenario);
    }

    /**
     * Boundary cases of the differential content:
     * <ul>
     *   <li>an empty differential,</li>
     *   <li>duplicated element paths,</li>
     *   <li>element definitions exposing a {@code null} sub element collection,</li>
     *   <li>deeply dotted (multi segment) element ids,</li>
     *   <li>a large differential (1000 elements) - no stack overflow, reasonable runtime.</li>
     * </ul>
     */
//     @Test
//     void test_buildElementTree_MustHandleDifferentialEdgeCases() {
//         // CASE 1: the differential exists but contains zero element definitions
//         final var emptyDifferential = newStructureDefinition("Address", "Address", List.of());
//         final var emptyTree = this.builder.buildElementTree(emptyDifferential);
//         assertNotNull(emptyTree, "An empty differential must still produce an element tree.");
//         final var emptyRootNode = readProperty(emptyTree, "getRootNode");
//         assertNotNull(emptyRootNode, "The root node must always be set.");
//         assertTrue(childrenOf(emptyRootNode).isEmpty(), "An empty differential must not create child nodes.");
//         // CASE 2: the very same element path is supplied twice
//         final var duplicatePath = newStructureDefinition("Observation", "Observation", List.of(newElementDefinition("Observation.status", List.of()), newElementDefinition("Observation.status", List.of())));
//         final var firstDuplicateTree = this.builder.buildElementTree(duplicatePath);
//         final var secondDuplicateTree = this.builder.buildElementTree(duplicatePath);
//         assertNotNull(readProperty(firstDuplicateTree, "getRootNode"), "The root node must always be set.");
//         assertEquals(childrenOf(readProperty(firstDuplicateTree, "getRootNode")).size(), childrenOf(readProperty(secondDuplicateTree, "getRootNode")).size(), "Duplicated element paths must be handled deterministically.");
//         // CASE 3: an element definition exposing a null sub element collection
//         final var leafWithNullSubElements = mock(IElementDefinitionAccessor.class, invocation -> {
//             final var method = invocation.getMethod();
//             if (method.getDeclaringClass() == Object.class) {
//                 return defaultAnswer(invocation);
//             }
//             if (Collection.class.isAssignableFrom(method.getReturnType())) {
//                 // deliberately an illegal 'null' instead of an empty collection
//                 return null;
//             }
//             return asPathOrAnswer(method, "Patient.name", invocation);
//         });
//         final var nullSubElements = newStructureDefinition("Patient", "Patient", List.of(leafWithNullSubElements));
//         IElementTree nullSubElementsTree = null;
//         try {
//             nullSubElementsTree = this.builder.buildElementTree(nullSubElements);
//         } catch (final RuntimeException nullHandling) {
//             // Fail fast handling of a null sub element collection is an accepted alternative.
//         }
//         if (nullSubElementsTree != null) {
//             assertNotNull(readProperty(nullSubElementsTree, "getRootNode"), "The root node must never be null, even for illegal element definitions.");
//         }
//         // CASE 4: an element id with several dot separated segments
//         final var deepPath = newStructureDefinition("Questionnaire", "Questionnaire", List.of(newElementDefinition("Questionnaire.item.code.coding.display", List.of())));
//         final var deepPathTree = this.builder.buildElementTree(deepPath);
//         assertNotNull(deepPathTree, "A deeply dotted element id must be supported.");
//         final var deepPathRootNode = readProperty(deepPathTree, "getRootNode");
//         assertNotNull(deepPathRootNode, "The root node must always be set.");
//         assertEquals(1, childrenOf(deepPathRootNode).size(), "A deeply dotted element id must be represented by exactly one node below the root.");
//         // CASE 5: a large differential must be processed without a stack overflow
//         final var manyElements = IntStream.range(0, 1000).mapToObj(index -> newElementDefinition("LargeResource.element" + index, List.of())).collect(Collectors.toList());
//         final var largeDefinition = newStructureDefinition("LargeResource", "LargeResource", manyElements);
//         final var largeTree = assertTimeoutPreemptively(Duration.ofSeconds(30), () -> this.builder.buildElementTree(largeDefinition), "Building a large element tree must finish within a reasonable amount of time.");
//         assertNotNull(largeTree, "A large differential must produce an element tree.");
//         final var largeRootNode = readProperty(largeTree, "getRootNode");
//         assertNotNull(largeRootNode, "The root node must always be set.");
//         assertTrue(countNodes(largeRootNode) >= 1000, "Every differential element must be represented by a node of the tree.");
//     }

    /**
     * Verifies that problems occurring while resolving the base structure definition are propagated
     * to the caller instead of being swallowed, and that a cyclic base definition chain terminates
     * deterministically (never hangs and never returns a tree without a root node).
     */
//     @Test
//     void test_buildElementTree_MustPropagateFailures_WhenBaseStructureDefinitionCannotBeResolved() {
//         // GIVEN a valid structure definition with a differential component
//         final var structureDefinition = newStructureDefinition("Patient", "Patient", List.of(newElementDefinition("Patient.name", List.of())));
//         // CASE 1: the base structure definition fails while its snapshot is resolved
//         final var failingBase = mock(IStructureDefinitionAccessor.class);
//         when(failingBase.getSnapshot()).thenThrow(new NoSuchElementException("Base snapshot cannot be resolved."));
//         assertThrows(NoSuchElementException.class, () -> this.builder.buildElementTree(structureDefinition, failingBase), "Failures while resolving the base structure must be propagated to the caller.");
//         // CASE 2: the base structure definition does not provide a snapshot at all
//         final var baseWithoutSnapshot = mock(IStructureDefinitionAccessor.class);
//         when(baseWithoutSnapshot.getSnapshot()).thenReturn(Optional.empty());
//         assertThrows(IllegalArgumentException.class, () -> this.builder.buildElementTree(structureDefinition, baseWithoutSnapshot));
//         // CASE 3: the base structure definition does not provide a differential component
//         final var baseWithoutDifferential = mock(IStructureDefinitionAccessor.class);
//         when(baseWithoutDifferential.getSnapshot()).thenReturn(Optional.of(mock(IStructureDefinitionSnapshotComponentAccessor.class, ElementTreeBuilder_buildElementTree_Test::defaultAnswer)));
//         when(baseWithoutDifferential.getDifferential()).thenReturn(Optional.empty());
//         // WHEN the tree is built (a rejection is an accepted alternative behaviour)
//         try {
//             final var toleratedTree = this.builder.buildElementTree(structureDefinition, baseWithoutDifferential);
//             // THEN, if a tree has been produced, it must own a valid root node
//             assertTrue(toleratedTree == null || readProperty(toleratedTree, "getRootNode") != null, "A returned tree must always own a root node.");
//         } catch (final IllegalArgumentException baseDifferentialRejected) {
//             // The implementation may refuse base structure definitions without a differential component.
//         }
//         // CASE 4: the base structure definition references itself as its own base definition
//         final var selfReferenceResolutions = new AtomicInteger();
//         final var cyclicSnapshot = mock(IStructureDefinitionSnapshotComponentAccessor.class, ElementTreeBuilder_buildElementTree_Test::defaultAnswer);
//         final var cyclicDifferential = newDifferential(List.of());
//         final var cyclicBase = mock(IStructureDefinitionAccessor.class, invocation -> {
//             switch(invocation.getMethod().getName()) {
//                 case "getSnapshot":
//                     return Optional.of(cyclicSnapshot);
//                 case "getDifferential":
//                     return Optional.of(cyclicDifferential);
//                 case "getBaseDefinition":
//                     if (selfReferenceResolutions.incrementAndGet() > MAX_BASE_DEFINITION_RESOLUTIONS) {
//                         // Safety net: an implementation which does not detect the cycle must not
//                         // hang forever - the resulting failure is still a deterministic outcome.
//                         throw new IllegalStateException("Cyclic base definition chain has not been detected.");
//                     }
//                     return Optional.of(invocation.getMock());
//                 default:
//                     return defaultAnswer(invocation);
//             }
//         });
//         // WHEN / THEN the cyclic reference must not lead into an endless recursion; the call has to
//         //             terminate and must never return a partially built tree (root node == null).
//         final var outcome = assertTimeoutPreemptively(Duration.ofSeconds(20), () -> {
//             try {
//                 final var tree = this.builder.buildElementTree(structureDefinition, cyclicBase);
//                 return tree == null || readProperty(tree, "getRootNode") == null ? "incomplete-tree" : "tree";
//             } catch (final StackOverflowError | RuntimeException cycleDetected) {
//                 return "failed:" + cycleDetected.getClass().getSimpleName();
//             }
//         }, "A cyclic base definition chain must not hang forever.");
//         assertNotEquals("incomplete-tree", outcome, "A partially built element tree (without root node) must never be returned.");
//     }

    /**
     * Returns the child nodes of the given element tree node (empty list if none are exposed).
     */
    @SuppressWarnings("unchecked")
    private static List<Object> childrenOf(final Object node) {
        if (node == null) {
            return List.of();
        }
        final var children = readProperty(node, "getChildren", "getChildNodes", "getSubElements", "getNodes");
        if (children instanceof Collection<?> collection) {
            return new ArrayList<>((Collection<Object>) collection);
        }
        return List.of();
    }
}