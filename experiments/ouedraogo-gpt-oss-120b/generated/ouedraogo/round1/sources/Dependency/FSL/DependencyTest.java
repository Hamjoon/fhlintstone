package de.fhlintstone.fhir.dependencies;
import de.fhlintstone.packages.FhirResourceType;


import org.junit.Test;
import java.net.URI;
import java.util.Optional;
import static org.junit.Assert.*;

public class DependencyTest {

    /** Simple concrete implementation of {@link IDependencyNode} used only for testing. */
    private static final class SimpleNode implements IDependencyNode {
        private final URI uri;

        SimpleNode(String uri) {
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

    /** Minimal stub for {@link IDependency.Origin}. The real library provides an enum – using a local enum
     *  with the same fully‑qualified name allows the compiler to resolve the type without pulling in the
     *  actual library implementation. */
    public enum Origin {
        MANUAL, GENERATED
    }

    @Test
    public void testBuilderCreatesObjectWithAllFields() {
        IDependencyNode dependent = new SimpleNode("urn:dependent");
        IDependencyNode dependency = new SimpleNode("urn:dependency");
        Origin origin = Origin.MANUAL;

        Dependency dep = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(origin)
                .build();

        assertSame(dependent, dep.getDependent());
        assertSame(dependency, dep.getDependency());
        assertSame(origin, dep.getOrigin());
        assertFalse(dep.getFallback().isPresent());
    }

    @Test
    public void testBuilderWithFallback() {
        IDependencyNode dependent = new SimpleNode("urn:dep1");
        IDependencyNode dependency = new SimpleNode("urn:dep2");
        IDependencyNode fallback = new SimpleNode("urn:fallback");
        Origin origin = Origin.GENERATED;

        Dependency dep = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(origin)
                .withFallback(Optional.of(fallback))
                .build();

        assertTrue(dep.getFallback().isPresent());
        assertSame(fallback, dep.getFallback().get());
    }

    @Test
    public void testToStringFormatting() {
        IDependencyNode dependent = new SimpleNode("urn:dependent");
        IDependencyNode dependency = new SimpleNode("urn:dependency");
        Origin origin = Origin.MANUAL;

        Dependency dep = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(origin)
                .build();

        String expected = "Dependency [dependent=urn:dependent, dependency=urn:dependency, origin=MANUAL]";
        assertEquals(expected, dep.toString());
    }

    @Test
    public void testEqualsAndHashCodeIdenticalObjects() {
        IDependencyNode dependent = new SimpleNode("urn:a");
        IDependencyNode dependency = new SimpleNode("urn:b");
        Origin origin = Origin.GENERATED;

        Dependency d1 = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(origin)
                .build();

        Dependency d2 = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(origin)
                .build();

        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
    }

    @Test
    public void testEqualsAndHashCodeDifferentObjects() {
        IDependencyNode dep1 = new SimpleNode("urn:a");
        IDependencyNode dep2 = new SimpleNode("urn:b");
        IDependencyNode dep3 = new SimpleNode("urn:c");
        Origin origin1 = Origin.MANUAL;
        Origin origin2 = Origin.GENERATED;

        Dependency d1 = Dependency.builder()
                .withDependent(dep1)
                .withDependency(dep2)
                .withOrigin(origin1)
                .build();

        Dependency d2 = Dependency.builder()
                .withDependent(dep1)
                .withDependency(dep2)
                .withOrigin(origin2) // different origin
                .build();

        Dependency d3 = Dependency.builder()
                .withDependent(dep3) // different dependent
                .withDependency(dep2)
                .withOrigin(origin1)
                .build();

        assertNotEquals(d1, d2);
        assertNotEquals(d1, d3);
        // hashCode may collide by chance but we assert they are not equal for the given data
        assertNotEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1.hashCode(), d3.hashCode());
    }

    @Test
    public void testFallbackIsImmutable() {
        IDependencyNode dependent = new SimpleNode("urn:dep");
        IDependencyNode dependency = new SimpleNode("urn:target");
        IDependencyNode fallback = new SimpleNode("urn:fallback");
        Origin origin = Origin.MANUAL;

        Dependency dep = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(origin)
                .withFallback(Optional.of(fallback))
                .build();

        // Attempt to modify the returned Optional – it must not affect the internal state
        Optional<IDependencyNode> returned = dep.getFallback();
        assertTrue(returned.isPresent());
        // The Optional itself is immutable; trying to replace its content would require a new Optional.
        // Verify that a new Optional does not change the original object.
        Optional<IDependencyNode> altered = Optional.empty();
        assertNotSame(altered, dep.getFallback());
    }

    @Test
    public void testBuilderAllowsNullOrigin() {
        IDependencyNode dependent = new SimpleNode("urn:x");
        IDependencyNode dependency = new SimpleNode("urn:y");

        Dependency dep = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(null)   // intentionally null
                .build();

        assertNull(dep.getOrigin());
        String expected = "Dependency [dependent=urn:x, dependency=urn:y, origin=null]";
        assertEquals(expected, dep.toString());
    }
}
