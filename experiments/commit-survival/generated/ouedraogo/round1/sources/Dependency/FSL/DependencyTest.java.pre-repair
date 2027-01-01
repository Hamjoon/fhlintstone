package de.fhlintstone.fhir.dependencies;

import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;

// Redundant (but legal) same package imports kept explicit for clarity.
import de.fhlintstone.fhir.dependencies.Dependency;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link Dependency}.
 *
 * <p>{@code IDependencyNode} is an interface of the library under test, therefore it is created with
 * Mockito (no hand written / subclassed implementations are used). {@code Origin} is intentionally left
 * {@code null} because no public factory method or constant for it is exposed in the tested API surface;
 * the builder accepts it as a plain value.</p>
 */
public class DependencyTest {

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IDependencyNode newNode() {
        return Mockito.mock(IDependencyNode.class);
    }

    private static Dependency build(IDependencyNode dependent,
                                   IDependencyNode dependency,
                                   Optional<IDependencyNode> fallback) {
        return Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(null)
                .withFallback(fallback)
                .build();
    }

    // ------------------------------------------------------------------
    // getters / builder
    // ------------------------------------------------------------------

    @Test
    public void testGettersReturnTheValuesPassedToTheBuilder() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency cut = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(null)
                .build();

        assertSame(dependent, cut.getDependent());
        assertSame(dependency, cut.getDependency());
        assertNull(cut.getOrigin());
    }

    @Test
    public void testDependencyIsAnIDependency() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency cut = build(dependent, dependency, Optional.empty());

        assertTrue("Dependency must implement IDependency", cut instanceof IDependency);

        IDependency asInterface = cut;
        assertSame(dependent, asInterface.getDependent());
        assertSame(dependency, asInterface.getDependency());
        assertNull(asInterface.getOrigin());
        assertEquals(Optional.empty(), asInterface.getFallback());
    }

    @Test
    public void testFallbackDefaultsToEmptyOptional() {
        Dependency cut = Dependency.builder().build();

        // nothing has been supplied -> every optional/value stays empty
        assertNull(cut.getDependent());
        assertNull(cut.getDependency());
        assertNull(cut.getOrigin());

        assertNotNull("getFallback() must never return null", cut.getFallback());
        assertEquals(Optional.empty(), cut.getFallback());
        assertFalse(cut.getFallback().isPresent());
    }

    @Test
    public void testFallbackIsWrappedInAnOptional() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();
        IDependencyNode fallback = newNode();

        Dependency cut = build(dependent, dependency, Optional.of(fallback));

        assertNotNull(cut.getFallback());
        assertTrue(cut.getFallback().isPresent());
        assertEquals(Optional.of(fallback), cut.getFallback());
        assertSame(fallback, cut.getFallback().get());
    }

    @Test
    public void testFallbackCanBeExplicitlySetToEmpty() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency cut = build(dependent, dependency, Optional.<IDependencyNode>empty());

        assertEquals(Optional.empty(), cut.getFallback());
        assertFalse(cut.getFallback().isPresent());
    }

    @Test
    public void testBuilderCreatesIndependentInstances() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency first = build(dependent, dependency, Optional.empty());
        Dependency second = build(dependent, dependency, Optional.empty());

        assertNotSame(first, second);
        assertEquals(first, second);
    }

    // ------------------------------------------------------------------
    // toString
    // ------------------------------------------------------------------

    @Test
    public void testToStringContainsDependentDependencyAndOrigin() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency cut = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(null)
                .build();

        String result = cut.toString();

        assertThat(result, startsWith("Dependency [dependent="));
        assertThat(result, containsString(", dependency="));
        assertThat(result, containsString(", origin="));
        assertThat(result, endsWith("]"));

        // the resource URIs of the (unstubbed) mocks are null, the origin was never set
        assertEquals("Dependency [dependent=" + dependent.getResourceURI()
                + ", dependency=" + dependency.getResourceURI()
                + ", origin=null]", result);
    }

    @Test
    public void testToStringIgnoresTheFallback() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();
        IDependencyNode fallback = newNode();

        String withoutFallback = build(dependent, dependency, Optional.empty()).toString();
        String withFallback = build(dependent, dependency, Optional.of(fallback)).toString();

        assertEquals(withoutFallback, withFallback);
        assertThat(withFallback, not(containsString(fallback.toString())));
    }

    // ------------------------------------------------------------------
    // equals / hashCode (@EqualsAndHashCode)
    // ------------------------------------------------------------------

    @Test
    public void testEqualityOnIdenticalValues() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();
        IDependencyNode fallback = newNode();

        Dependency cut = build(dependent, dependency, Optional.of(fallback));
        Dependency same = build(dependent, dependency, Optional.of(fallback));

        assertEquals(cut, cut);          // reflexive
        assertEquals(cut, same);         // structurally identical
        assertEquals(same, cut);         // symmetric
        assertEquals(cut.hashCode(), same.hashCode());
    }

    @Test
    public void testEqualityWithEmptyFallbacks() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency cut = build(dependent, dependency, Optional.empty());
        Dependency same = build(dependent, dependency, Optional.empty());

        assertEquals(cut, same);
        assertEquals(cut.hashCode(), same.hashCode());
    }

    @Test
    public void testNotEqualWhenDependentDiffers() {
        IDependencyNode dependent = newNode();
        IDependencyNode otherDependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency cut = build(dependent, dependency, Optional.empty());
        Dependency other = build(otherDependent, dependency, Optional.empty());

        assertFalse(cut.equals(other));
        assertFalse(other.equals(cut));
    }

    @Test
    public void testNotEqualWhenDependencyDiffers() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();
        IDependencyNode otherDependency = newNode();

        Dependency cut = build(dependent, dependency, Optional.empty());
        Dependency other = build(dependent, otherDependency, Optional.empty());

        assertFalse(cut.equals(other));
        assertFalse(other.equals(cut));
    }

    @Test
    public void testNotEqualWhenFallbackDiffers() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();
        IDependencyNode fallback = newNode();

        Dependency withoutFallback = build(dependent, dependency, Optional.empty());
        Dependency withFallback = build(dependent, dependency, Optional.of(fallback));

        assertFalse(withoutFallback.equals(withFallback));
        assertFalse(withFallback.equals(withoutFallback));
    }

    @Test
    public void testNotEqualToNullAndOtherTypes() {
        Dependency cut = build(newNode(), newNode(), Optional.empty());

        assertFalse(cut.equals(null));
        assertFalse(cut.equals("Dependency"));
        assertFalse(cut.equals(new Object()));
        assertFalse(cut.equals(Collections.emptyList()));
    }

    @Test
    public void testHashCodeIsStable() {
        IDependencyNode dependent = newNode();
        IDependencyNode dependency = newNode();

        Dependency cut = build(dependent, dependency, Optional.empty());

        int first = cut.hashCode();
        int second = cut.hashCode();

        assertEquals(first, second);
    }

    // small helper collection used by testNotEqualToNullAndOtherTypes
    private static final class Collections {
        static java.util.List<Object> emptyList() {
            return java.util.Collections.emptyList();
        }
    }
}
