package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.Dependency;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.packages.FhirResourceType;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * JUnit‑4 test suite for {@link Dependency}.
 *
 * The test class contains:
 *   • basic getter verification,
 *   • verification of the default (empty) fallback,
 *   • edge‑case tests for null fields and for a supplied fallback,
 *   • sanity checks that {@code toString()} never throws NPE and contains the expected data.
 *
 * A tiny concrete implementation of {@link IDependencyNode} is provided
 * because the library only supplies the interface.
 */
public class DependencyTest {

    /** Simple concrete {@link IDependencyNode} used only for testing. */
    private static class SimpleNode implements IDependencyNode {
        private final URI uri;

        SimpleNode(URI uri) {
            this.uri = uri;
        }

        @Override
        public URI getResourceURI() {
            return this.uri;
        }

        @Override
        public Optional<Object> getResource() {
            return Optional.empty(); // not needed for the current tests
        }

        @Override
        public Optional<FhirResourceType> getResourceType() {
            return Optional.empty(); // not needed for the current tests
        }

        @Override
        public Optional<Object> getFrameworkType() {
            return Optional.empty(); // not needed for the current tests
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 1. Basic behaviour – getters and default toString                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGettersAndToString_basic() {
        IDependencyNode dependent = new SimpleNode(URI.create("urn:dep:1"));
        IDependencyNode dependency = new SimpleNode(URI.create("urn:dep:2"));
        Origin origin = null; // any value is acceptable; using null keeps the test independent of the enum

        Dependency dep = Dependency.builder()
                                   .withDependent(dependent)
                                   .withDependency(dependency)
                                   .withOrigin(origin)
                                   .build();

        // getters
        assertSame(dependent, dep.getDependent());
        assertSame(dependency, dep.getDependency());
        assertSame(origin, dep.getOrigin());

        // default fallback is empty
        assertFalse(dep.getFallback().isPresent());

        // toString must contain the two URIs and the origin (even if null)
        String txt = dep.toString();
        assertThat(txt, Matchers.containsString(dependent.getResourceURI().toString()));
        assertThat(txt, Matchers.containsString(dependency.getResourceURI().toString()));
        assertThat(txt, Matchers.containsString(String.valueOf(origin)));
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Fallback supplied                                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testFallbackPresent() {
        IDependencyNode dependent = new SimpleNode(URI.create("urn:dep:1"));
        IDependencyNode dependency = new SimpleNode(URI.create("urn:dep:2"));
        IDependencyNode fallback = new SimpleNode(URI.create("urn:fallback"));
        Origin origin = null;

        Dependency dep = Dependency.builder()
                                   .withDependent(dependent)
                                   .withDependency(dependency)
                                   .withOrigin(origin)
                                   .withFallback(Optional.of(fallback))
                                   .build();

        assertTrue(dep.getFallback().isPresent());
        assertSame(fallback, dep.getFallback().get());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Null dependent / dependency (builder accepts null)                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNullDependentAndDependency() {
        Origin origin = null;

        Dependency dep = Dependency.builder()
                                   .withDependent(null)
                                   .withDependency(null)
                                   .withOrigin(origin)
                                   .build();

        assertNull(dep.getDependent());
        assertNull(dep.getDependency());

        // toString must survive null fields
        String txt = dep.toString();
        assertThat(txt, Matchers.containsString("null"));
        assertThat(txt, Matchers.containsString(String.valueOf(origin)));
    }

    /* ---------------------------------------------------------------------- */
    /* 4. Nodes whose getResourceURI() returns null                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNodeWithNullUri() {
        IDependencyNode dependent = new SimpleNode(null);
        IDependencyNode dependency = new SimpleNode(null);
        Origin origin = null;

        Dependency dep = Dependency.builder()
                                   .withDependent(dependent)
                                   .withDependency(dependency)
                                   .withOrigin(origin)
                                   .build();

        assertSame(dependent, dep.getDependent());
        assertSame(dependency, dep.getDependency());

        // toString must not throw NPE and must contain the literal "null"
        String txt = dep.toString();
        assertThat(txt, Matchers.containsString("null"));
    }

    /* ---------------------------------------------------------------------- */
    /* 5. Independence of multiple instances (immutability sanity check)       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testMultipleInstancesIndependence() {
        IDependencyNode dep1 = new SimpleNode(URI.create("urn:a"));
        IDependencyNode dep2 = new SimpleNode(URI.create("urn:b"));
        Origin origin = null;

        Dependency first = Dependency.builder()
                                     .withDependent(dep1)
                                     .withDependency(dep2)
                                     .withOrigin(origin)
                                     .build();

        Dependency second = Dependency.builder()
                                      .withDependent(dep2)
                                      .withDependency(dep1)
                                      .withOrigin(origin)
                                      .build();

        // each instance must keep its own data
        assertSame(dep1, first.getDependent());
        assertSame(dep2, first.getDependency());

        assertSame(dep2, second.getDependent());
        assertSame(dep1, second.getDependency());
    }
}
