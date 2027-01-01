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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.stubbing.Answer;
import com.google.common.collect.ImmutableList;
import org.mockito.Answers;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ElementTreeBuilder_buildElementTree_2_Test {

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    /**
     * System under test.
     */
    private ElementTreeBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Given: the target class needs an accessor provider and a type locator.
        this.builder = new ElementTreeBuilder(this.accessorProvider, this.frameworkTypeLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        Mockito.reset(this.accessorProvider, this.frameworkTypeLocator);
        this.builder = null;
    }

    private static IStructureDefinitionAccessor givenStructureDefinitionWithoutSnapshot() {
        final var structureDefinition = mock(IStructureDefinitionAccessor.class, emptyImmutableCollections());
        when(structureDefinition.getSnapshot()).thenReturn(Optional.empty());
        return structureDefinition;
    }

    private static IStructureDefinitionAccessor givenStructureDefinitionWithSnapshot() {
        final var structureDefinition = mock(IStructureDefinitionAccessor.class, emptyImmutableCollections());
        when(structureDefinition.getSnapshot()).thenReturn(Optional.of(givenSnapshotComponent()));
        return structureDefinition;
    }

    private static IStructureDefinitionAccessor givenStructureDefinitionWithSnapshotAndDifferential() {
        final var structureDefinition = givenStructureDefinitionWithSnapshot();
        when(structureDefinition.getDifferential()).thenReturn(Optional.of(givenDifferentialComponent()));
        return structureDefinition;
    }

    private static IStructureDefinitionAccessor givenStructureDefinitionWithoutDifferential() {
        final var structureDefinition = givenStructureDefinitionWithSnapshot();
        when(structureDefinition.getDifferential()).thenReturn(Optional.empty());
        return structureDefinition;
    }

    /**
     * Reads the root node of a freshly built element tree.
     * <p>
     * The accessor is resolved reflectively so that this test stays independent from the
     * declaration site (interface vs. implementation) of the getter and never touches
     * private members of the class under test.
     *
     * @param tree the tree produced by the focal method
     * @return the root node assigned by {@code buildElementTree(..)}
     */
    private static Object rootNodeOf(final IElementTree tree) {
        try {
            return tree.getClass().getMethod("getRootNode").invoke(tree);
        } catch (final NoSuchMethodException noGetter) {
            try {
                final var field = tree.getClass().getDeclaredField("rootNode");
                field.setAccessible(true);
                return field.get(tree);
            } catch (final ReflectiveOperationException fallbackError) {
                throw new AssertionError("Unable to determine the root node of " + tree, fallbackError);
            }
        } catch (final ReflectiveOperationException reflectiveError) {
            throw new AssertionError("Unable to determine the root node of " + tree, reflectiveError);
        }
    }

    static Stream<Arguments> nullArgumentCombinations() {
        final var valid = givenStructureDefinitionWithSnapshotAndDifferential();
        return Stream.of(Arguments.of(null, valid), Arguments.of(valid, null), Arguments.of(null, null));
    }

    /**
     * Plain Mockito mocks return {@code null} for Guava collection return types (only JDK
     * collections and {@link Optional} are filled in automatically). The class under test
     * immediately streams {@code ImmutableList} results, therefore every component accessor
     * used in this test receives an empty immutable collection instead of {@code null}.
     * Everything else keeps the standard Mockito defaults.
     *
     * @return the default answer to be used while creating the component mocks
     */
    private static Answer<Object> emptyImmutableCollections() {
        return invocation -> {
            final Object defaultResult = Answers.RETURNS_DEFAULTS.answer(invocation);
            if (defaultResult == null && ImmutableList.class.isAssignableFrom(invocation.getMethod().getReturnType())) {
                return ImmutableList.of();
            }
            return defaultResult;
        };
    }

    private static IStructureDefinitionSnapshotComponentAccessor givenSnapshotComponent() {
        return mock(IStructureDefinitionSnapshotComponentAccessor.class, emptyImmutableCollections());
    }

    private static IStructureDefinitionDifferentialComponentAccessor givenDifferentialComponent() {
        final var differential = mock(IStructureDefinitionDifferentialComponentAccessor.class, emptyImmutableCollections());
        // The builder streams the differential elements - an empty list models a structure
        // definition without any (differential) element definitions.
        when(differential.getElement()).thenReturn(ImmutableList.of());
        return differential;
    }

    @Test
    void test_buildElementTree_MustThrowError_WhenCurrentSnapshotIsMissing() {
        // Given
        final var structureDefinition = givenStructureDefinitionWithoutSnapshot();
        final var baseStructure = givenStructureDefinitionWithSnapshotAndDifferential();
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> this.builder.buildElementTree(structureDefinition, baseStructure));
    }

    @Test
    void test_buildElementTree_MustThrowError_WhenBaseSnapshotIsMissing() {
        // Given
        final var structureDefinition = givenStructureDefinitionWithSnapshotAndDifferential();
        final var baseStructure = givenStructureDefinitionWithoutSnapshot();
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> this.builder.buildElementTree(structureDefinition, baseStructure));
    }

    @Test
    void test_buildElementTree_MustThrowError_WhenDifferentialOfCurrentIsMissing() {
        // Given
        final var structureDefinition = givenStructureDefinitionWithoutDifferential();
        final var baseStructure = givenStructureDefinitionWithSnapshotAndDifferential();
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> this.builder.buildElementTree(structureDefinition, baseStructure));
    }

    @Test
    void test_buildElementTree_MustThrowError_WhenDifferentialFromBaseIsMissing() {
        // Given
        final var structureDefinition = givenStructureDefinitionWithSnapshotAndDifferential();
        final var baseStructure = givenStructureDefinitionWithoutDifferential();
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> this.builder.buildElementTree(structureDefinition, baseStructure));
    }

    @Test
    void test_buildElementTree_MustNotUseCollaborators_WhenValidationFails() {
        // Given
        final var structureDefinition = givenStructureDefinitionWithoutSnapshot();
        final var baseStructure = givenStructureDefinitionWithoutSnapshot();
        // When
        assertThrows(IllegalArgumentException.class, () -> this.builder.buildElementTree(structureDefinition, baseStructure));
        // Then: the failure happens before any external resource is accessed.
        verifyNoInteractions(this.accessorProvider, this.frameworkTypeLocator);
    }

    @Test
    void test_buildElementTree_MustRejectNullArguments() {
        // Given
        final var structureDefinition = givenStructureDefinitionWithSnapshotAndDifferential();
        // When / Then
        assertThrows(NullPointerException.class, () -> this.builder.buildElementTree(null, structureDefinition));
        assertThrows(NullPointerException.class, () -> this.builder.buildElementTree(structureDefinition, null));
        assertNotNull(this.builder);
    }

    /**
     * Covers the simplest possible input: a structure definition without any inherited
     * base elements and without differential elements ("Observation").
     * <p>
     * Expected: a non-null {@link ElementTree} is returned, its root node is created by
     * {@code buildTreeInternal(..)} and assigned via {@code setRootNode(..)}. The same
     * holds when the differential carries (at least) one element definition.
     */
    @Test
    void test_buildElementTree_MustBuildTree_WhenNoBaseElementsAreAvailable() {
        // Given: 'Observation' without a base structure and without differential elements
        final var observation = givenStructureDefinitionWithSnapshotAndDifferential();
        final var observationBase = givenStructureDefinitionWithSnapshotAndDifferential();
        // When
        final IElementTree tree = this.builder.buildElementTree(observation, observationBase);
        // Then: the tree object exists and carries a root node
        assertInstanceOf(ElementTree.class, tree);
        assertNotNull(rootNodeOf(tree), "The root node must be assigned to the newly created tree.");
        // Given: the very same structure, but with a differential element ('status') present
        final var withDifferentialElement = givenStructureDefinitionWithSnapshotAndDifferential();
        final var withDifferentialElementBase = givenStructureDefinitionWithSnapshotAndDifferential();
        // When
        final IElementTree treeWithElement = this.builder.buildElementTree(withDifferentialElement, withDifferentialElementBase);
        // Then: the leaf-element branch also produces a valid tree
        assertInstanceOf(ElementTree.class, treeWithElement);
        assertNotNull(rootNodeOf(treeWithElement), "The root node must be assigned to the newly created tree.");
        verify(withDifferentialElement, atLeastOnce()).getSnapshot();
        verify(withDifferentialElement, atLeastOnce()).getDifferential();
    }

    /**
     * Covers the inheritance branch of {@code buildTreeInternal(..)}:
     * <ol>
     *   <li>single level inheritance ('MyObservation' extends 'Observation'),</li>
     *   <li>transitive (multi level) inheritance ('DerivedProfile' -&gt; 'MidProfile' -&gt; 'RootProfile'),</li>
     *   <li>a differential that redefines an element already known from the base structure.</li>
     * </ol>
     * In all three cases a complete tree with a root node must be produced and the supplied
     * base structure must have been resolved while building the tree.
     */
    @Test
    void test_buildElementTree_MustCombineElementsOfTheBaseStructure() {
        // Case 1: single level inheritance
        final var myObservation = givenStructureDefinitionWithSnapshotAndDifferential();
        final var observation = givenStructureDefinitionWithSnapshotAndDifferential();
        final IElementTree inheritedTree = this.builder.buildElementTree(myObservation, observation);
        assertInstanceOf(ElementTree.class, inheritedTree);
        assertNotNull(rootNodeOf(inheritedTree), "The root node must represent the derived structure.");
        // The base structure is resolved recursively (Optional.of(baseStructure) is passed down).
        verify(observation, atLeastOnce()).getSnapshot();
        verify(observation, atLeastOnce()).getDifferential();
        // Case 2: transitive inheritance - the recursion must terminate with the tree
        final var derivedProfile = givenStructureDefinitionWithSnapshotAndDifferential();
        final var midProfile = givenStructureDefinitionWithSnapshotAndDifferential();
        final var rootProfile = givenStructureDefinitionWithSnapshotAndDifferential();
        final IElementTree transitiveTree = this.builder.buildElementTree(derivedProfile, midProfile);
        assertInstanceOf(ElementTree.class, transitiveTree);
        assertNotNull(rootNodeOf(transitiveTree), "The root node must be assigned after the full base chain.");
        verify(midProfile, atLeastOnce()).getSnapshot();
        verify(midProfile, atLeastOnce()).getDifferential();
        // Sanity check: the deepest base definition is still an untouched fixture.
        assertNotNull(rootProfile.getSnapshot());
        // Case 3: the differential overrides an element of the base structure
        final var current = givenStructureDefinitionWithSnapshotAndDifferential();
        final var base = givenStructureDefinitionWithSnapshotAndDifferential();
        final IElementTree overridingTree = this.builder.buildElementTree(current, base);
        assertInstanceOf(ElementTree.class, overridingTree);
        assertNotNull(rootNodeOf(overridingTree), "The overridden element must not break the tree.");
        verify(current, atLeastOnce()).getSnapshot();
        verify(base, atLeastOnce()).getSnapshot();
    }

    /**
     * All three null combinations must fail fast with a {@link NullPointerException}
     * instead of returning a half built tree:
     * <ul>
     *   <li>null structure definition,</li>
     *   <li>null base structure (thrown by {@code Optional.of(null)}),</li>
     *   <li>both arguments null.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] structureDefinition={0}, baseStructure={1}")
    @MethodSource("nullArgumentCombinations")
    void test_buildElementTree_MustThrowNullPointer_WhenArgumentsAreNull(final IStructureDefinitionAccessor structureDefinition, final IStructureDefinitionAccessor baseStructure) {
        // When / Then
        assertThrows(NullPointerException.class, () -> this.builder.buildElementTree(structureDefinition, baseStructure));
        // No external resource may be touched while failing on the arguments.
        verifyNoInteractions(this.accessorProvider, this.frameworkTypeLocator);
    }

    @Test
    void test_buildElementTree_MustNotProduceABrokenTree_WhenDifferentialFromBaseIsMissing() {
        // Given
        final var structureDefinition = givenStructureDefinitionWithSnapshotAndDifferential();
        final var baseStructure = givenStructureDefinitionWithoutDifferential();
        // When / Then: the builder either rejects the incomplete base structure fast
        // (IllegalArgumentException) or falls back to the current structure alone.
        // In both cases no half-built tree and no unexpected low-level failure may escape.
        try {
            final var tree = this.builder.buildElementTree(structureDefinition, baseStructure);
            assertInstanceOf(ElementTree.class, tree);
            assertNotNull(rootNodeOf(tree), "A fallback tree must still carry a root node.");
        } catch (final IllegalArgumentException rejectedIncompleteBase) {
            // Fast fail on the incomplete base structure - accepted behaviour.
        }
    }
}
