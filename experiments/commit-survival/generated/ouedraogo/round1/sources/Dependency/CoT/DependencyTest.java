/*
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
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.Dependency;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;

import java.net.URI;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Tests for {@link Dependency}.
 */
public class DependencyTest {

    private static final String DEPENDENT_URI = "Questionnaire/1";
    private static final String DEPENDENCY_URI = "StructureMap/2";
    private static final String FALLBACK_URI = "ImplementationGuide/3";

    // -----------------------------------------------------------------------
    // helpers
    // -----------------------------------------------------------------------

    /**
     * Builds a dependency node carrying the given resource URI.
     */
    private static IDependencyNode node(final String resourceUri) {
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(resourceUri == null ? null : URI.create(resourceUri));
        return node;
    }

    /**
     * Convenience factory producing a fully specified {@link Dependency}.
     */
    private static Dependency newDependency(final IDependencyNode dependent,
                                            final IDependencyNode dependency,
                                            final IDependency.Origin origin,
                                            final Optional<IDependencyNode> fallback) {
        return Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(origin)
                .withFallback(fallback)
                .build();
    }

    /**
     * Resolves the first declared constant of {@link IDependency.Origin} reflectively, so that this
     * test does not depend on the concrete constant names of that type. Returns {@code null} when
     * the type does not provide any constant.
     */
    private static IDependency.Origin firstKnownOrigin() {
        final IDependency.Origin[] constants = IDependency.Origin.class.getEnumConstants();
        return constants == null || constants.length == 0 ? null : constants[0];
    }

    // -----------------------------------------------------------------------
    // basic functionality
    // -----------------------------------------------------------------------

    @Test
    public void testGettersReturnTheValuesProvidedToTheBuilder() {
        final IDependencyNode dependent = node(DEPENDENT_URI);
        final IDependencyNode dependency = node(DEPENDENCY_URI);
        final IDependencyNode fallback = node(FALLBACK_URI);
        final IDependency.Origin origin = firstKnownOrigin();

        final Dependency dependencyUnderTest = newDependency(dependent, dependency, origin, Optional.of(fallback));

        assertSame(dependent, dependencyUnderTest.getDependent());
        assertSame(dependency, dependencyUnderTest.getDependency());
        assertSame(origin, dependencyUnderTest.getOrigin());
        assertThat(dependencyUnderTest.getFallback(), Matchers.equalTo(Optional.of(fallback)));
        assertTrue(dependencyUnderTest.getFallback().isPresent());
        assertSame(fallback, dependencyUnderTest.getFallback().get());
    }

    @Test
    public void testAccessThroughTheIdependencyInterface() {
        final IDependencyNode dependent = node(DEPENDENT_URI);
        final IDependencyNode dependency = node(DEPENDENCY_URI);

        final IDependency idependency = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .build();

        assertTrue(idependency instanceof Dependency);
        assertSame(dependent, idependency.getDependent());
        assertSame(dependency, idependency.getDependency());
        assertThat(idependency.getOrigin(), Matchers.nullValue());
        assertThat(idependency.getFallback(), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testFallbackIsEmptyByDefault() {
        final Dependency dependencyUnderTest = Dependency.builder()
                .withDependent(node(DEPENDENT_URI))
                .withDependency(node(DEPENDENCY_URI))
                .build();

        final Optional<IDependencyNode> fallback = dependencyUnderTest.getFallback();

        assertNotNull(fallback);
        assertThat(fallback, Matchers.notNullValue());
        assertThat(fallback, Matchers.equalTo(Optional.empty()));
        assertFalse(fallback.isPresent());
    }

    @Test
    public void testBuilderSettersReturnTheSameBuilderInstance() {
        final Dependency.Builder builder = Dependency.builder();

        assertSame(builder, builder.withDependent(node(DEPENDENT_URI)));
        assertSame(builder, builder.withDependency(node(DEPENDENCY_URI)));
        assertSame(builder, builder.withOrigin(firstKnownOrigin()));
        assertSame(builder, builder.withFallback(Optional.<IDependencyNode>empty()));
    }

    @Test
    public void testToStringContainsDependentDependencyAndOrigin() {
        final Dependency dependencyUnderTest = Dependency.builder()
                .withDependent(node(DEPENDENT_URI))
                .withDependency(node(DEPENDENCY_URI))
                .build();

        final String result = dependencyUnderTest.toString();

        assertThat(result, Matchers.startsWith("Dependency [dependent="));
        assertThat(result, Matchers.endsWith("]"));
        assertThat(result, Matchers.containsString(DEPENDENT_URI));
        assertThat(result, Matchers.containsString(DEPENDENCY_URI));
        assertThat(result, Matchers.is("Dependency [dependent=Questionnaire/1, dependency=StructureMap/2, origin=null]"));
    }

    @Test
    public void testToStringDelegatesToTheOriginStringRepresentation() {
        final IDependency.Origin origin = firstKnownOrigin();

        final Dependency dependencyUnderTest = newDependency(node(DEPENDENT_URI),
                node(DEPENDENCY_URI),
                origin,
                Optional.<IDependencyNode>empty());

        final String expectedOriginPart = String.valueOf(origin);

        assertThat(dependencyUnderTest.toString(),
                Matchers.containsString(", origin=" + expectedOriginPart + "]"));
    }

    @Test
    public void testEqualsAndHashCodeForEquivalentInstances() {
        final IDependencyNode dependent = node(DEPENDENT_URI);
        final IDependencyNode dependency = node(DEPENDENCY_URI);
        final IDependencyNode fallback = node(FALLBACK_URI);

        final Dependency one = newDependency(dependent, dependency, null, Optional.of(fallback));
        final Dependency other = newDependency(dependent, dependency, null, Optional.of(fallback));

        assertEquals(one, other);
        assertEquals(other, one);
        assertEquals(one.hashCode(), other.hashCode());
        assertThat(one, Matchers.equalTo(other));
    }

    // -----------------------------------------------------------------------
    // edge cases and exception handling
    // -----------------------------------------------------------------------

    @Test
    public void testToStringThrowsNullPointerExceptionWhenDependentIsNull() {
        final Dependency dependencyUnderTest = Dependency.builder()
                .withDependency(node(DEPENDENCY_URI))
                .build();

        assertNull(dependencyUnderTest.getDependent());

        try {
            dependencyUnderTest.toString();
            fail("Expected a NullPointerException because the dependent node is missing.");
        } catch (final NullPointerException expected) {
            // expected behaviour: toString() dereferences the dependent node
        }
    }

    @Test
    public void testToStringThrowsNullPointerExceptionWhenDependencyIsNull() {
        final Dependency dependencyUnderTest = Dependency.builder()
                .withDependent(node(DEPENDENT_URI))
                .build();

        assertNull(dependencyUnderTest.getDependency());

        try {
            dependencyUnderTest.toString();
            fail("Expected a NullPointerException because the dependency node is missing.");
        } catch (final NullPointerException expected) {
            // expected behaviour: toString() dereferences the dependency node
        }
    }

    @Test
    public void testToStringRendersMissingResourceUriAsNull() {
        final IDependencyNode dependent = Mockito.mock(IDependencyNode.class);
        final IDependencyNode dependency = Mockito.mock(IDependencyNode.class);

        final Dependency dependencyUnderTest = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .build();

        assertThat(dependencyUnderTest.toString(),
                Matchers.is("Dependency [dependent=null, dependency=null, origin=null]"));
    }

    @Test
    public void testToStringIgnoresTheFallback() {
        final IDependencyNode dependent = node(DEPENDENT_URI);
        final IDependencyNode dependency = node(DEPENDENCY_URI);

        final String withoutFallback = newDependency(dependent, dependency, null, Optional.<IDependencyNode>empty()).toString();
        final String withFallback = newDependency(dependent, dependency, null, Optional.of(node(FALLBACK_URI))).toString();

        assertEquals(withoutFallback, withFallback);
        assertFalse(withFallback.contains(FALLBACK_URI));
    }

    @Test
    public void testEqualsContract() {
        final IDependencyNode dependent = node(DEPENDENT_URI);
        final IDependencyNode dependency = node(DEPENDENCY_URI);
        final Dependency dependencyUnderTest = newDependency(dependent, dependency, null, Optional.<IDependencyNode>empty());

        // reflexive
        assertEquals(dependencyUnderTest, dependencyUnderTest);

        // symmetric
        final Dependency same = newDependency(dependent, dependency, null, Optional.<IDependencyNode>empty());
        assertEquals(dependencyUnderTest, same);
        assertEquals(same, dependencyUnderTest);

        // null and foreign types
        assertFalse(dependencyUnderTest.equals(null));
        assertFalse(dependencyUnderTest.equals(new Object()));
        assertFalse(dependencyUnderTest.equals(DEPENDENT_URI));
        assertFalse(dependencyUnderTest.equals(dependent));
    }

    @Test
    public void testDependenciesDifferingInASingleFieldAreNotEqual() {
        final IDependencyNode dependent = node(DEPENDENT_URI);
        final IDependencyNode dependency = node(DEPENDENCY_URI);

        final Dependency reference = newDependency(dependent, dependency, null, Optional.<IDependencyNode>empty());
        final Dependency otherDependent = newDependency(node(DEPENDENT_URI), dependency, null, Optional.<IDependencyNode>empty());
        final Dependency otherDependency = newDependency(dependent, node(DEPENDENCY_URI), null, Optional.<IDependencyNode>empty());
        final Dependency otherFallback = newDependency(dependent, dependency, null, Optional.of(node(FALLBACK_URI)));

        assertFalse(reference.equals(otherDependent));
        assertFalse(otherDependent.equals(reference));
        assertFalse(reference.equals(otherDependency));
        assertFalse(otherDependency.equals(reference));
        assertFalse(reference.equals(otherFallback));
        assertFalse(otherFallback.equals(reference));
    }

    @Test
    public void testExplicitEmptyFallbackIsEqualToOneBuiltWithoutFallback() {
        final IDependencyNode dependent = node(DEPENDENT_URI);
        final IDependencyNode dependency = node(DEPENDENCY_URI);

        final Dependency implicit = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .build();
        final Dependency explicit = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withFallback(Optional.<IDependencyNode>empty())
                .build();

        assertEquals(implicit, explicit);
        assertEquals(implicit.hashCode(), explicit.hashCode());
        assertThat(explicit.getFallback(), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void testBuilderAllowsBuildingWithoutAnyValue() {
        final Dependency empty = Dependency.builder().build();

        assertNull(empty.getDependent());
        assertNull(empty.getDependency());
        assertNull(empty.getOrigin());
        assertThat(empty.getFallback(), Matchers.equalTo(Optional.empty()));

        assertEquals(empty, Dependency.builder().build());
        assertEquals(empty.hashCode(), Dependency.builder().build().hashCode());
    }

    @Test
    public void testBuildCapturesTheCurrentBuilderState() {
        final IDependencyNode dependent = node(DEPENDENT_URI);
        final IDependencyNode firstDependency = node(DEPENDENCY_URI);
        final IDependencyNode secondDependency = node(FALLBACK_URI);

        final Dependency.Builder builder = Dependency.builder()
                .withDependent(dependent)
                .withDependency(firstDependency);

        final Dependency before = builder.build();
        builder.withDependency(secondDependency);
        final Dependency after = builder.build();

        assertNotSame(before, after);
        assertSame(firstDependency, before.getDependency());
        assertSame(secondDependency, after.getDependency());
        assertSame(dependent, before.getDependent());
        assertSame(dependent, after.getDependent());
    }

    @Test
    public void testFallbackIsNotChangedByLaterBuilderModifications() {
        final IDependencyNode firstFallback = node(FALLBACK_URI);
        final IDependencyNode secondFallback = node(DEPENDENCY_URI);

        final Dependency.Builder builder = Dependency.builder()
                .withDependent(node(DEPENDENT_URI))
                .withDependency(node(DEPENDENCY_URI))
                .withFallback(Optional.of(firstFallback));

        final Dependency before = builder.build();
        builder.withFallback(Optional.of(secondFallback));
        final Dependency after = builder.build();

        assertSame(firstFallback, before.getFallback().get());
        assertSame(secondFallback, after.getFallback().get());
    }

    @Test
    public void testHashCodeIsStableForAnImmutableInstance() {
        final Dependency dependencyUnderTest = newDependency(node(DEPENDENT_URI),
                node(DEPENDENCY_URI),
                null,
                Optional.<IDependencyNode>empty());

        final int first = dependencyUnderTest.hashCode();
        final int second = dependencyUnderTest.hashCode();

        assertEquals(first, second);
    }

    @Test
    public void testGettersAlwaysReturnTheSameInstances() {
        final IDependencyNode fallback = node(FALLBACK_URI);
        final Dependency dependencyUnderTest = newDependency(node(DEPENDENT_URI),
                node(DEPENDENCY_URI),
                null,
                Optional.of(fallback));

        assertSame(dependencyUnderTest.getDependent(), dependencyUnderTest.getDependent());
        assertSame(dependencyUnderTest.getDependency(), dependencyUnderTest.getDependency());
        assertSame(dependencyUnderTest.getOrigin(), dependencyUnderTest.getOrigin());
        assertThat(dependencyUnderTest.getFallback(), Matchers.equalTo(dependencyUnderTest.getFallback()));
    }

    @Test
    public void testEquivalentDependenciesCollapseInsideASet() {
        final IDependencyNode dependent = node(DEPENDENT_URI);
        final IDependencyNode dependency = node(DEPENDENCY_URI);

        final Set<Dependency> dependencies = new HashSet<>();
        dependencies.add(newDependency(dependent, dependency, null, Optional.<IDependencyNode>empty()));
        dependencies.add(newDependency(dependent, dependency, null, Optional.<IDependencyNode>empty()));
        dependencies.add(newDependency(dependent, dependency, null, Optional.of(node(FALLBACK_URI))));

        assertEquals(2, dependencies.size());
        assertTrue(dependencies.contains(newDependency(dependent, dependency, null, Optional.<IDependencyNode>empty())));
        assertFalse(dependencies.contains(newDependency(dependent, dependency, null, Optional.of(node(DEPENDENCY_URI)))));
    }
}
