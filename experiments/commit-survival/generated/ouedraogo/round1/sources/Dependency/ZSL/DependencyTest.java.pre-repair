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
package de.fhlintstone.fhir.dependencies;

import java.util.Optional;

import de.fhlintstone.fhir.dependencies.Dependency;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Unit tests for the default {@link IDependency} implementation {@link Dependency}.
 * <p>
 * The class under test is a value object created exclusively through the Lombok generated
 * builder ({@code Dependency.builder()} with {@code setterPrefix = "with"}). All behaviour is
 * therefore covered by exercising the builder, the generated getters, {@code equals}/{@code hashCode}
 * and {@code toString}.
 * </p>
 */
public class DependencyTest {

    /**
     * Creates a collaborator node. Only the identity of the node matters for the tests below,
     * hence the default (null) answers of the stubs are sufficient.
     */
    private static IDependencyNode newNode() {
        return Mockito.mock(IDependencyNode.class);
    }

    private static Dependency.Builder baseBuilder() {
        return Dependency.builder();
    }

    private static Dependency dependencyWith(final IDependencyNode dependent,
                                             final IDependencyNode dependency) {
        return Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .build();
    }

    // ------------------------------------------------------------------
    // Type contract
    // ------------------------------------------------------------------

    @Test
    public void testDependencyIsAnIDependency() {
        Dependency dependency = dependencyWith(newNode(), newNode());
        assertThat(dependency, Matchers.instanceOf(IDependency.class));
    }

    // ------------------------------------------------------------------
    // Builder / getters
    // ------------------------------------------------------------------

    @Test
    public void testBuilderReturnsAllConfiguredValues() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();
        IDependencyNode fallback = newNode();

        Dependency dependencyUnderTest = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withFallback(Optional.of(fallback))
                .build();

        assertSame(dependent, dependencyUnderTest.getDependent());
        assertSame(dependency, dependencyUnderTest.getDependency());
        assertSame(fallback, dependencyUnderTest.getFallback().orElse(null));
        assertTrue(dependencyUnderTest.getFallback().isPresent());
        assertNull("No origin has been configured", dependencyUnderTest.getOrigin());
    }

    @Test
    public void testFallbackDefaultsToEmptyOptional() {
        Dependency dependencyUnderTest = dependencyWith(newNode(), newNode());

        Optional<IDependencyNode> fallback = dependencyUnderTest.getFallback();

        assertNotNull("The fallback must never be null", fallback);
        assertEquals(Optional.empty(), fallback);
        assertFalse(fallback.isPresent());
        assertThat(fallback, Matchers.sameInstance(Optional.empty()));
    }

    @Test
    public void testBuilderFallbackCanBeExplicitlySetToEmpty() {
        Dependency dependencyUnderTest = Dependency.builder()
                .withDependent(newNode())
                .withDependency(newNode())
                .withFallback(Optional.<IDependencyNode>empty())
                .build();

        assertFalse(dependencyUnderTest.getFallback().isPresent());
    }

    @Test
    public void testBuilderAllowsNullValues() {
        Dependency dependencyUnderTest = baseBuilder().build();

        assertNull(dependencyUnderTest.getDependent());
        assertNull(dependencyUnderTest.getDependency());
        assertNull(dependencyUnderTest.getOrigin());
        assertEquals(Optional.empty(), dependencyUnderTest.getFallback());
    }

    @Test
    public void testLastBuilderInvocationWins() {
        IDependencyNode firstDependent = newNode();
        IDependencyNode secondDependent = newNode();
        IDependencyNode firstDependency = newNode();
        IDependencyNode secondDependency = newNode();

        Dependency dependencyUnderTest = Dependency.builder()
                .withDependent(firstDependent)
                .withDependent(secondDependent)
                .withDependency(firstDependency)
                .withDependency(secondDependency)
                .build();

        assertSame(secondDependent, dependencyUnderTest.getDependent());
        assertSame(secondDependency, dependencyUnderTest.getDependency());
    }

    @Test
    public void testBuiltInstancesAreIndependent() {
        IDependencyNode sharedDependent = newNode();
        IDependencyNode fallbackA = newNode();
        IDependencyNode fallbackB = newNode();

        Dependency first = Dependency.builder()
                .withDependent(sharedDependent)
                .withDependency(newNode())
                .withFallback(Optional.of(fallbackA))
                .build();
        Dependency second = Dependency.builder()
                .withDependent(sharedDependent)
                .withDependency(newNode())
                .withFallback(Optional.of(fallbackB))
                .build();

        assertEquals(Optional.of(fallbackA), first.getFallback());
        assertEquals(Optional.of(fallbackB), second.getFallback());
        assertSame(sharedDependent, first.getDependent());
        assertSame(sharedDependent, second.getDependent());
    }

    // ------------------------------------------------------------------
    // toString
    // ------------------------------------------------------------------

    @Test
    public void testToStringRendersDependentDependencyAndOrigin() {
        Dependency dependencyUnderTest = dependencyWith(newNode(), newNode());

        String result = dependencyUnderTest.toString();

        assertThat(result, Matchers.startsWith("Dependency [dependent="));
        assertThat(result, Matchers.containsString(", dependency="));
        assertThat(result, Matchers.containsString(", origin="));
        assertThat(result, Matchers.endsWith("]"));
        assertEquals("Dependency [dependent=null, dependency=null, origin=null]", result);
    }

    @Test
    public void testToStringReadsTheResourceUriOfBothNodes() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency dependencyUnderTest = dependencyWith(dependent, dependency);
        dependencyUnderTest.toString();

        Mockito.verify(dependent).getResourceURI();
        Mockito.verify(dependency).getResourceURI();
    }

    @Test
    public void testToStringDoesNotTouchTheFallback() {
        IDependencyNode fallback = newNode();

        Dependency dependencyUnderTest = Dependency.builder()
                .withDependent(newNode())
                .withDependency(newNode())
                .withFallback(Optional.of(fallback))
                .build();
        dependencyUnderTest.toString();

        Mockito.verifyZeroInteractions(fallback);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringThrowsIfDependentIsMissing() {
        Dependency dependencyUnderTest = Dependency.builder()
                .withDependency(newNode())
                .build();

        dependencyUnderTest.toString();
    }

    @Test(expected = NullPointerException.class)
    public void testToStringThrowsIfDependencyIsMissing() {
        Dependency dependencyUnderTest = Dependency.builder()
                .withDependent(newNode())
                .build();

        dependencyUnderTest.toString();
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualityForIdenticalValues() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();
        IDependencyNode fallback = newNode();

        Dependency first = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withFallback(Optional.of(fallback))
                .build();
        Dependency second = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withFallback(Optional.of(fallback))
                .build();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testReflexivityAndNullComparison() {
        Dependency dependencyUnderTest = dependencyWith(newNode(), newNode());

        assertEquals(dependencyUnderTest, dependencyUnderTest);
        assertNotEquals(null, dependencyUnderTest);
        assertFalse(dependencyUnderTest.equals(null));
        assertFalse(dependencyUnderTest.equals("not a dependency"));
        assertFalse(dependencyUnderTest.equals(new Object()));
    }

    @Test
    public void testNotEqualToOtherDependent() {
        IDependencyNode dependency = newNode();

        Dependency first = dependencyWith(newNode(), dependency);
        Dependency second = dependencyWith(newNode(), dependency);

        assertNotEquals(first, second);
    }

    @Test
    public void testNotEqualToOtherDependency() {
        IDependencyNode dependent = newNode();

        Dependency first = dependencyWith(dependent, newNode());
        Dependency second = dependencyWith(dependent, newNode());

        assertNotEquals(first, second);
    }

    @Test
    public void testNotEqualToOtherFallbackPresence() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();
        IDependencyNode fallback = newNode();

        Dependency withoutFallback = dependencyWith(dependent, dependency);
        Dependency withFallback = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withFallback(Optional.of(fallback))
                .build();

        assertNotEquals(withoutFallback, withFallback);
        assertNotEquals(withFallback, withoutFallback);
    }

    @Test
    public void testNotEqualToOtherFallbackContent() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency first = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withFallback(Optional.of(newNode()))
                .build();
        Dependency second = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withFallback(Optional.of(newNode()))
                .build();

        assertNotEquals(first, second);
    }

    @Test
    public void testHashCodeIsStable() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency dependencyUnderTest = dependencyWith(dependent, dependency);

        int first = dependencyUnderTest.hashCode();
        int second = dependencyUnderTest.hashCode();

        assertEquals(first, second);
    }

    @Test
    public void testDependenciesCanBeUsedAsMapKeys() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency key = dependencyWith(dependent, dependency);
        Dependency equivalentKey = dependencyWith(dependent, dependency);

        java.util.Map<Dependency, String> map = new java.util.HashMap<>();
        map.put(key, "value");

        assertEquals("value", map.get(equivalentKey));
        assertEquals(1, map.size());
    }
}
