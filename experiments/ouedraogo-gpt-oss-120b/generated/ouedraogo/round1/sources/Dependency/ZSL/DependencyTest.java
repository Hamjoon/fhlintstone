package de.fhlintstone.fhir.dependencies;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;


import de.fhlintstone.fhir.dependencies.Dependency;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.packages.FhirResourceType;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;

public class DependencyTest {

    /**
     * Minimal concrete implementation of {@link IDependencyNode} used only for testing.
     */
    private static class SimpleDependencyNode implements IDependencyNode {
        private final URI uri;

        SimpleDependencyNode(String uri) {
            this.uri = URI.create(uri);
        }

        @Override
        public URI getResourceURI() {
            return uri;
        }

        @Override
        public Optional<IBaseResource> getResource() {
            return Optional.empty();
        }

        @Override
        public Optional<FhirResourceType> getResourceType() {
            return Optional.empty();
        }

        @Override
        public Optional<TypeName> getFrameworkType() {
            return Optional.empty();
        }
    }

    /**
     * Helper method to create a {@link Dependency} with the given parameters.
     */
    private Dependency buildDependency(IDependencyNode dependent,
                                        IDependencyNode dependency,
                                        Origin origin,
                                        Optional<IDependencyNode> fallback) {
        Dependency.DependencyBuilder builder = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(origin);
        fallback.ifPresent(builder::withFallback);
        return builder.build();
    }

    @Test
    public void testBuilderCreatesObjectWithProvidedValues() {
        SimpleDependencyNode dependent = new SimpleDependencyNode("urn:test:dependent");
        SimpleDependencyNode dependency = new SimpleDependencyNode("urn:test:dependency");
        SimpleDependencyNode fallbackNode = new SimpleDependencyNode("urn:test:fallback");

        // Using null for Origin – the class does not enforce non‑null values.
        Dependency dep = buildDependency(
                dependent,
                dependency,
                null,
                Optional.of(fallbackNode)
        );

        // Verify getters return the exact objects supplied to the builder.
        assertSame(dependent, dep.getDependent());
        assertSame(dependency, dep.getDependency());
        assertNull(dep.getOrigin());
        assertTrue(dep.getFallback().isPresent());
        assertSame(fallbackNode, dep.getFallback().get());
    }

    @Test
    public void testDefaultFallbackIsEmpty() {
        SimpleDependencyNode dependent = new SimpleDependencyNode("urn:test:dependent2");
        SimpleDependencyNode dependency = new SimpleDependencyNode("urn:test:dependency2");

        Dependency dep = buildDependency(
                dependent,
                dependency,
                null,
                Optional.empty()
        );

        // The builder should leave the fallback as the default Optional.empty()
        assertNotNull(dep.getFallback());
        assertFalse(dep.getFallback().isPresent());
    }

    @Test
    public void testToStringContainsAllRelevantInformation() {
        SimpleDependencyNode dependent = new SimpleDependencyNode("urn:test:dep");
        SimpleDependencyNode dependency = new SimpleDependencyNode("urn:test:req");
        Origin origin = Origin.DIRECT; // Assuming DIRECT is a valid constant; if not, null works as well.

        Dependency dep = buildDependency(
                dependent,
                dependency,
                origin,
                Optional.empty()
        );

        String str = dep.toString();

        // Basic sanity checks – the string must contain the URIs and the origin representation.
        assertTrue(str.contains(dependent.getResourceURI().toString()));
        assertTrue(str.contains(dependency.getResourceURI().toString()));
        assertTrue(str.contains("origin=" + origin));
        // Verify the format starts with the class name as defined in toString().
        assertTrue(str.startsWith("Dependency ["));
    }

    @Test
    public void testEqualsAndHashCodeWithIdenticalFields() {
        SimpleDependencyNode dependent = new SimpleDependencyNode("urn:test:equal:dep");
        SimpleDependencyNode dependency = new SimpleDependencyNode("urn:test:equal:req");
        SimpleDependencyNode fallback = new SimpleDependencyNode("urn:test:equal:fallback");
        Origin origin = Origin.DIRECT; // adjust if the enum differs

        Dependency first = buildDependency(
                dependent,
                dependency,
                origin,
                Optional.of(fallback)
        );

        // Build a second instance using the *same* node objects to keep equality semantics simple.
        Dependency second = buildDependency(
                dependent,
                dependency,
                origin,
                Optional.of(fallback)
        );

        // Equality should hold because all fields (including the same object references) match.
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        // Change a single field and verify inequality.
        SimpleDependencyNode differentDependent = new SimpleDependencyNode("urn:test:different");
        Dependency different = buildDependency(
                differentDependent,
                dependency,
                origin,
                Optional.of(fallback)
        );

        assertNotEquals(first, different);
    }

    @Test
    public void testEqualsConsidersFallbackPresence() {
        SimpleDependencyNode dependent = new SimpleDependencyNode("urn:test:fallback:dep");
        SimpleDependencyNode dependency = new SimpleDependencyNode("urn:test:fallback:req");
        Origin origin = Origin.DIRECT;

        Dependency withFallback = buildDependency(
                dependent,
                dependency,
                origin,
                Optional.of(new SimpleDependencyNode("urn:test:fallback:node"))
        );

        Dependency withoutFallback = buildDependency(
                dependent,
                dependency,
                origin,
                Optional.empty()
        );

        // Objects differ only by the presence of a fallback – they must not be equal.
        assertNotEquals(withFallback, withoutFallback);
    }
}
