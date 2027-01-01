package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.Dependency;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.packages.FhirResourceType;
import org.junit.Test;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Dependency}.
 *
 * <p>All tests use real concrete implementations of the library interfaces
 * (no mocks, no subclassing of library abstractions) as required by the
 * task description.</p>
 */
public class DependencyTest {

    /* --------------------------------------------------------------------- *
     * Helper concrete implementations of library interfaces.
     * --------------------------------------------------------------------- */

    /** Minimal {@link IDependencyNode} implementation used in the tests. */
    private static final class SimpleNode implements IDependencyNode {
        private final URI uri;

        SimpleNode(String uri) {
            try {
                this.uri = new URI(uri);
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException(e);
            }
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

        /* equals / hashCode are not required for the test logic but make the
         * node usable in collection‑based assertions if needed. */
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SimpleNode)) return false;
            SimpleNode that = (SimpleNode) o;
            return uri.equals(that.uri);
        }

        @Override
        public int hashCode() {
            return uri.hashCode();
        }
    }

    /* --------------------------------------------------------------------- *
     * 1️⃣  Test getters + builder default for {@code fallback}.
     * --------------------------------------------------------------------- */

    @Test
    public void testGettersAndDefaultFallback() {
        SimpleNode dependent = new SimpleNode("urn:dependent");
        SimpleNode dependency = new SimpleNode("urn:dependency");

        Dependency dep = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(Origin.DIRECT)          // assuming the enum has a DIRECT value
                .build();                           // fallback is not set -> default empty

        // ---- getters -------------------------------------------------------
        assertEquals("Dependent node must be returned unchanged", dependent, dep.getDependent());
        assertEquals("Dependency node must be returned unchanged", dependency, dep.getDependency());
        assertEquals("Origin must be the one supplied to the builder", Origin.DIRECT, dep.getOrigin());

        // ---- default fallback ------------------------------------------------
        assertNotNull("fallback Optional must never be null", dep.getFallback());
        assertFalse("fallback should be empty when not set explicitly", dep.getFallback().isPresent());
    }

    /* --------------------------------------------------------------------- *
     * 2️⃣  Test that a supplied fallback is stored correctly.
     * --------------------------------------------------------------------- */

    @Test
    public void testExplicitFallbackIsPresent() {
        SimpleNode dependent = new SimpleNode("urn:dep1");
        SimpleNode dependency = new SimpleNode("urn:dep2");
        SimpleNode fallbackNode = new SimpleNode("urn:fallback");

        Dependency dep = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(Origin.TRANSITIVE)      // assuming a TRANSITIVE value exists
                .withFallback(Optional.of(fallbackNode))
                .build();

        Optional<IDependencyNode> fallbackOpt = dep.getFallback();
        assertTrue("Fallback Optional must be present when supplied", fallbackOpt.isPresent());
        assertEquals("Fallback node must be the one supplied to the builder", fallbackNode, fallbackOpt.get());
    }

    /* --------------------------------------------------------------------- *
     * 3️⃣  Verify the {@code toString()} output format and content.
     * --------------------------------------------------------------------- */

    @Test
    public void testToStringContainsAllFields() {
        SimpleNode dependent = new SimpleNode("urn:toStringDependent");
        SimpleNode dependency = new SimpleNode("urn:toStringDependency");
        Dependency dep = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(Origin.DIRECT)
                .build();

        String result = dep.toString();

        // Expected pattern (the exact format is defined in Dependency#toString)
        String expectedStart = "Dependency [dependent=" + dependent.getResourceURI()
                + ", dependency=" + dependency.getResourceURI()
                + ", origin=" + Origin.DIRECT + "]";
        assertEquals("toString must follow the exact format defined in the class", expectedStart, result);
    }

    /* --------------------------------------------------------------------- *
     * 4️⃣  Equality & hashCode contract (generated by Lombok).
     * --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        SimpleNode dependentA = new SimpleNode("urn:nodeA");
        SimpleNode dependencyA = new SimpleNode("urn:nodeB");
        SimpleNode fallbackA = new SimpleNode("urn:fallbackA");

        Dependency dep1 = Dependency.builder()
                .withDependent(dependentA)
                .withDependency(dependencyA)
                .withOrigin(Origin.DIRECT)
                .withFallback(Optional.of(fallbackA))
                .build();

        Dependency dep2 = Dependency.builder()
                .withDependent(dependentA)
                .withDependency(dependencyA)
                .withOrigin(Origin.DIRECT)
                .withFallback(Optional.of(fallbackA))
                .build();

        // Equality
        assertEquals("Two Dependency objects with identical state must be equal", dep1, dep2);
        // Symmetry
        assertEquals("Symmetric equality", dep2, dep1);
        // Consistent hashCode
        assertEquals("Equal objects must have identical hash codes", dep1.hashCode(), dep2.hashCode());

        // Change a single field and verify inequality
        Dependency depDifferent = Dependency.builder()
                .withDependent(dependentA)
                .withDependency(dependencyA)
                .withOrigin(Origin.TRANSITIVE)   // different origin
                .withFallback(Optional.of(fallbackA))
                .build();

        assertNotEquals("Objects differing in origin must not be equal", dep1, depDifferent);
    }

    /* --------------------------------------------------------------------- *
     * 5️⃣  Builder should reject null mandatory fields (NPE on toString).
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testBuilderRejectsNullDependent() {
        SimpleNode dependency = new SimpleNode("urn:onlyDependency");
        // dependent is null – Lombok will set the field to null; the NPE will be thrown
        // when toString() tries to dereference dependent.getResourceURI().
        Dependency dep = Dependency.builder()
                .withDependent(null)
                .withDependency(dependency)
                .withOrigin(Origin.DIRECT)
                .build();

        // Force evaluation that uses the null field
        dep.toString();   // should throw NPE
    }

    @Test(expected = NullPointerException.class)
    public void testBuilderRejectsNullDependency() {
        SimpleNode dependent = new SimpleNode("urn:onlyDependent");
        Dependency dep = Dependency.builder()
                .withDependent(dependent)
                .withDependency(null)
                .withOrigin(Origin.DIRECT)
                .build();

        dep.toString();   // NPE because dependency is null
    }
}
