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
package de.fhlintstone.fhir;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link FhirUtilities}.
 *
 * <p>{@code IConceptDefinitionComponentAccessor} is a library interface without any public
 * implementation or factory method in the visible API, so test doubles are created with
 * Mockito and only the four accessor methods of the interface signature are stubbed.</p>
 */
public class FhirUtilitiesTest {

    // ------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------

    /**
     * Builds a concept test double exposing the given code and the given child concepts.
     */
    private static IConceptDefinitionComponentAccessor concept(String code,
            IConceptDefinitionComponentAccessor... children) {
        final IConceptDefinitionComponentAccessor stub =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(stub.getCode()).thenReturn(Optional.of(code));
        Mockito.when(stub.getDisplay()).thenReturn(Optional.of(code + " Display"));
        Mockito.when(stub.getProperty())
                .thenReturn(ImmutableList.<IConceptPropertyComponentAccessor>of());
        Mockito.when(stub.getChildConcept())
                .thenReturn(ImmutableList.copyOf(Arrays.asList(children)));
        return stub;
    }

    private static List<IConceptDefinitionComponentAccessor> listOf(
            IConceptDefinitionComponentAccessor... concepts) {
        return Arrays.asList(concepts);
    }

    // ------------------------------------------------------------------------
    // flattenConceptHierarchy - typical use cases
    // ------------------------------------------------------------------------

    @Test
    public void flattenConceptHierarchyWithChildlessConceptReturnsSingletonList() {
        final IConceptDefinitionComponentAccessor leaf = concept("leaf");

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(listOf(leaf));

        assertThat(result, Matchers.hasSize(1));
        assertSame("The very same accessor instance must be returned", leaf, result.get(0));
        assertThat(result.get(0).getCode(), Matchers.equalTo(Optional.of("leaf")));
    }

    @Test
    public void flattenConceptHierarchyWithEmptyInputReturnsEmptyList() {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(Collections
                        <IConceptDefinitionComponentAccessor>emptyList());

        assertThat(result, Matchers.empty());
    }

    @Test
    public void flattenConceptHierarchyFlattensInBreadthFirstOrder() {
        // root -> [child1, child2], child1 -> [grandChild1], child2 -> [grandChild2]
        final IConceptDefinitionComponentAccessor grandChild1 = concept("grandChild1");
        final IConceptDefinitionComponentAccessor grandChild2 = concept("grandChild2");
        final IConceptDefinitionComponentAccessor child1 = concept("child1", grandChild1);
        final IConceptDefinitionComponentAccessor child2 = concept("child2", grandChild2);
        final IConceptDefinitionComponentAccessor root = concept("root", child1, child2);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(listOf(root));

        assertThat(result, Matchers.hasSize(5));
        assertThat(result.get(0).getCode(), Matchers.equalTo(Optional.of("root")));
        assertThat(result.get(1).getCode(), Matchers.equalTo(Optional.of("child1")));
        assertThat(result.get(2).getCode(), Matchers.equalTo(Optional.of("child2")));
        assertThat(result.get(3).getCode(), Matchers.equalTo(Optional.of("grandChild1")));
        assertThat(result.get(4).getCode(), Matchers.equalTo(Optional.of("grandChild2")));
    }

    @Test
    public void flattenConceptHierarchyProcessesEveryRootOfTheInputInOrder() {
        final IConceptDefinitionComponentAccessor firstChild = concept("firstChild");
        final IConceptDefinitionComponentAccessor thirdChild = concept("thirdChild");
        final IConceptDefinitionComponentAccessor first = concept("first", firstChild);
        final IConceptDefinitionComponentAccessor second = concept("second");
        final IConceptDefinitionComponentAccessor third = concept("third", thirdChild);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(listOf(first, second, third));

        assertThat(result, Matchers.hasSize(5));
        assertSame(first, result.get(0));
        assertSame(firstChild, result.get(1));
        assertSame(second, result.get(2));
        assertSame(third, result.get(3));
        assertSame(thirdChild, result.get(4));
    }

    @Test
    public void flattenConceptHierarchyKeepsDeclarationOrderForADeepChain() {
        IConceptDefinitionComponentAccessor node = concept("level4");
        for (int level = 3; level >= 0; level--) {
            node = concept("level" + level, node);
        }

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(listOf(node));

        assertThat(result, Matchers.hasSize(5));
        for (int level = 0; level < 5; level++) {
            assertThat(result.get(level).getCode(),
                    Matchers.equalTo(Optional.of("level" + level)));
        }
    }

    // ------------------------------------------------------------------------
    // flattenConceptHierarchy - edge cases
    // ------------------------------------------------------------------------

    @Test
    public void flattenConceptHierarchyKeepsDuplicateReferences() {
        final IConceptDefinitionComponentAccessor shared = concept("shared");
        final IConceptDefinitionComponentAccessor root = concept("root", shared, shared);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(listOf(root));

        // no de-duplication: the same accessor is emitted once per occurrence
        assertThat(result, Matchers.hasSize(3));
        assertSame(root, result.get(0));
        assertSame(shared, result.get(1));
        assertSame(shared, result.get(2));
    }

    @Test
    public void flattenConceptHierarchyDoesNotConsumeTheProvidedList() {
        final IConceptDefinitionComponentAccessor child = concept("child");
        final IConceptDefinitionComponentAccessor root = concept("root", child);
        final List<IConceptDefinitionComponentAccessor> input = new ArrayList<>();
        input.add(root);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(input);

        assertThat("The caller's list must stay untouched", input, Matchers.hasSize(1));
        assertSame(root, input.get(0));
        assertThat(result, Matchers.hasSize(2));
    }

    @Test
    public void flattenConceptHierarchyReturnsAnImmutableList() {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(listOf(concept("root")));

        try {
            result.add(concept("intruder"));
            fail("Expected an UnsupportedOperationException for the immutable result list");
        } catch (final UnsupportedOperationException expected) {
            // documented contract of ImmutableList
        }
    }

    // ------------------------------------------------------------------------
    // flattenConceptHierarchy - error scenarios
    // ------------------------------------------------------------------------

    @Test
    public void flattenConceptHierarchyWithNullConceptListThrowsNullPointerException() {
        try {
            FhirUtilities.flattenConceptHierarchy(null);
            fail("Expected a NullPointerException for a null concept list");
        } catch (final NullPointerException expected) {
            // ArrayDeque refuses a null backing collection
        }
    }

    @Test
    public void flattenConceptHierarchyWithNullChildConceptListThrowsNullPointerException() {
        final IConceptDefinitionComponentAccessor broken =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(broken.getChildConcept()).thenReturn(null);

        try {
            FhirUtilities.flattenConceptHierarchy(listOf(broken));
            fail("Expected a NullPointerException for a null child concept list");
        } catch (final NullPointerException expected) {
            // ArrayDeque.addAll(null)
        }
    }

    // NOTE: a cyclic hierarchy (a concept being its own descendant) makes the queue grow
    // without ever becoming empty, i.e. the method does not terminate. This is a documented
    // limitation of the implementation and is intentionally NOT executed here, because such
    // a test would hang the JVM instead of failing fast.

    // ------------------------------------------------------------------------
    // getParentId - typical use cases
    // ------------------------------------------------------------------------

    @Test
    public void getParentIdReturnsTextBeforeLastDot() {
        assertThat(FhirUtilities.getParentId("Patient.name.family"),
                Matchers.equalTo(Optional.of("Patient.name")));
    }

    @Test
    public void getParentIdReturnsTextBeforeLastColon() {
        assertThat(FhirUtilities.getParentId("Questionnaire.item:linkId"),
                Matchers.equalTo(Optional.of("Questionnaire")));
    }

    @Test
    public void getParentIdUsesWhicheverSeparatorOccursLatest() {
        assertThat(FhirUtilities.getParentId("Patient:name.given"),
                Matchers.equalTo(Optional.of("Patient:name")));
        assertThat(FhirUtilities.getParentId("Patient.name:family"),
                Matchers.equalTo(Optional.of("Patient.name")));
        assertThat(FhirUtilities.getParentId("CodeSystem:concept:property"),
                Matchers.equalTo(Optional.of("CodeSystem:concept")));
    }

    @Test
    public void getParentIdHandlesSingleCharacterSegments() {
        assertThat(FhirUtilities.getParentId("a.b"), Matchers.equalTo(Optional.of("a")));
        assertThat(FhirUtilities.getParentId("a:b"), Matchers.equalTo(Optional.of("a")));
    }

    @Test
    public void getParentIdCanBeAppliedRepeatedlyToWalkUpTheHierarchy() {
        final List<String> visited = new ArrayList<>();
        Optional<String> current = Optional.of("StructureMap.group.rule.source.product");
        while (current.isPresent()) {
            visited.add(current.get());
            current = FhirUtilities.getParentId(current.get());
        }

        assertThat(visited, Matchers.contains("StructureMap.group.rule.source.product",
                "StructureMap.group.rule.source", "StructureMap.group.rule",
                "StructureMap.group", "StructureMap"));
    }

    // ------------------------------------------------------------------------
    // getParentId - edge cases
    // ------------------------------------------------------------------------

    @Test
    public void getParentIdIsEmptyWhenNoSeparatorExists() {
        assertThat(FhirUtilities.getParentId("Observation"),
                Matchers.equalTo(Optional.empty()));
        assertThat(FhirUtilities.getParentId(""), Matchers.equalTo(Optional.empty()));
        assertThat(FhirUtilities.getParentId("   "), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void getParentIdIsEmptyWhenTheSeparatorIsTheFirstCharacter() {
        // guard "lastElementIndex <= 0" -> no parent can be built
        assertThat(FhirUtilities.getParentId(".given"), Matchers.equalTo(Optional.empty()));
        assertThat(FhirUtilities.getParentId(":code"), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void getParentIdReturnsTheResourcePartWhenTheSeparatorIsTheLastCharacter() {
        assertThat(FhirUtilities.getParentId("Patient."),
                Matchers.equalTo(Optional.of("Patient")));
        assertThat(FhirUtilities.getParentId("Observation:"),
                Matchers.equalTo(Optional.of("Observation")));
    }

    @Test
    public void getParentIdStripsOnlyASingleTrailingSegmentForRepeatedSeparators() {
        // documents the current behaviour: only the latest separator is used,
        // therefore leading/repeated separators survive inside the returned parent id
        assertThat(FhirUtilities.getParentId(".."), Matchers.equalTo(Optional.of(".")));
        assertThat(FhirUtilities.getParentId("a..b"), Matchers.equalTo(Optional.of("a.")));
        assertThat(FhirUtilities.getParentId("a:.b"), Matchers.equalTo(Optional.of("a:")));
    }

    // ------------------------------------------------------------------------
    // getParentId - error scenarios
    // ------------------------------------------------------------------------

    @Test
    public void getParentIdWithNullThrowsNullPointerException() {
        try {
            FhirUtilities.getParentId(null);
            fail("Expected a NullPointerException for a null element id");
        } catch (final NullPointerException expected) {
            // String.lastIndexOf on a null reference
        }
    }
}
