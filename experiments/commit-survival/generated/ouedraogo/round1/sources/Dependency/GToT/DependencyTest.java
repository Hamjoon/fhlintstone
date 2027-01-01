package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.Dependency;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import org.junit.Assume;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link Dependency}.
 *
 * <p>Covers the Lombok generated surface ({@code builder()}, the {@code with*} setters,
 * the {@code @Getter} accessors, {@code equals}/{@code hashCode}) as well as the
 * hand written {@code toString()} override, including default values, null handling and
 * the exception paths of {@code toString()}.</p>
 */
public class DependencyTest {

    private static final String DEPENDENT_URI = "Patient/1";
    private static final String DEPENDENCY_URI = "Encounter/2";
    private static final String FALLBACK_URI = "StructureDefinition/Patient";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Test double for the collaborator interface {@link IDependencyNode}. The class under
     * test itself is always a real {@link Dependency} created through the real builder.
     */
    private static IDependencyNode node(String resourceUri) {
        IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(URI.create(resourceUri));
        return node;
    }

    /**
     * Returns an arbitrary {@link IDependency.Origin} without hard coding constant names
     * that are not part of the published API.
     */
    private static IDependency.Origin origin() {
        IDependency.Origin[] values = IDependency.Origin.values();
        Assume.assumeTrue("IDependency.Origin declares no constants", values.length > 0);
        return values[0];
    }

    private static Dependency.DependencyBuilder builderWith(IDependencyNode dependent,
                                                            IDependencyNode dependency) {
        return Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency);
    }

    // ------------------------------------------------------------------
    // basic behaviour - getters
    // ------------------------------------------------------------------

    @Test
    public void getDependentReturnsTheConfiguredNode() {
        IDependencyNode dependent = node(DEPENDENT_URI);
        Dependency cut = builderWith(dependent, node(DEPENDENCY_URI))
                .withOrigin(origin())
                .build();

        assertSame(dependent, cut.getDependent());
    }

    @Test
    public void getDependencyReturnsTheConfiguredNode() {
        IDependencyNode dependency = node(DEPENDENCY_URI);
        Dependency cut = builderWith(node(DEPENDENT_URI), dependency)
                .withOrigin(origin())
                .build();

        assertSame(dependency, cut.getDependency());
    }

    @Test
    public void getOriginReturnsTheConfiguredOrigin() {
        IDependency.Origin origin = origin();
        Dependency cut = builderWith(node(DEPENDENT_URI), node(DEPENDENCY_URI))
                .withOrigin(origin)
                .build();

        assertSame(origin, cut.getOrigin());
    }

    @Test
    public void getFallbackReturnsTheConfiguredNode() {
        IDependencyNode fallbackNode = node(FALLBACK_URI);
        Dependency cut = builderWith(node(DEPENDENT_URI), node(DEPENDENCY_URI))
                .withOrigin(origin())
                .withFallback(Optional.of(fallbackNode))
                .build();

        assertEquals(Optional.of(fallbackNode), cut.getFallback());
        assertTrue(cut.getFallback().isPresent());
        assertSame(fallbackNode, cut.getFallback().get());
    }

    // ------------------------------------------------------------------
    // basic behaviour - toString()
    // ------------------------------------------------------------------

    @Test
    public void toStringRendersDependentDependencyAndOrigin() {
        IDependency.Origin origin = origin();
        Dependency cut = builderWith(node(DEPENDENT_URI), node(DEPENDENCY_URI))
                .withOrigin(origin)
                .build();

        String text = cut.toString();

        assertThat(text, Matchers.startsWith("Dependency [dependent="));
        assertThat(text, Matchers.containsString(DEPENDENT_URI));
        assertThat(text, Matchers.containsString(DEPENDENCY_URI));
        assertThat(text, Matchers.containsString(", dependency="));
        assertThat(text, Matchers.endsWithString(", origin=" + origin + "]"));
    }

    // ------------------------------------------------------------------
    // basic behaviour - equals()/hashCode()
    // ------------------------------------------------------------------

    @Test
    public void equalDependenciesAreEqualAndShareHashCode() {
        IDependencyNode dependent = node(DEPENDENT_URI);
        IDependencyNode dependency = node(DEPENDENCY_URI);
        IDependency.Origin origin = origin();

        Dependency one = builderWith(dependent, dependency).withOrigin(origin).build();
        Dependency two = builderWith(dependent, dependency).withOrigin(origin).build();

        assertEquals(one, one);          // reflexive
        assertEquals(one, two);
        assertEquals(two, one);          // symmetric
        assertEquals(one.hashCode(), two.hashCode());
    }

    // ------------------------------------------------------------------
    // basic behaviour - builder
    // ------------------------------------------------------------------

    @Test
    public void builderCanBeReusedAndBuiltInstancesStayImmutable() {
        IDependencyNode dependent = node(DEPENDENT_URI);
        IDependencyNode firstDependency = node("Encounter/1");
        IDependencyNode secondDependency = node("Encounter/2");
        IDependency.Origin origin = origin();

        Dependency.DependencyBuilder builder = Dependency.builder()
                .withDependent(dependent)
                .withOrigin(origin);

        Dependency one = builder.withDependency(firstDependency).build();
        Dependency two = builder.withDependency(secondDependency).build();

        assertSame(dependent, one.getDependent());
        assertSame(firstDependency, one.getDependency());
        assertSame(secondDependency, two.getDependency());
        assertNotEquals(one, two);
    }

    // ------------------------------------------------------------------
    // edge cases - defaults and null handling
    // ------------------------------------------------------------------

    @Test
    public void getFallbackDefaultsToEmptyOptional() {
        Dependency cut = builderWith(node(DEPENDENT_URI), node(DEPENDENCY_URI))
                .withOrigin(origin())
                .build();

        Optional<IDependencyNode> fallback = cut.getFallback();

        assertNotNull("@Builder.Default must guarantee a non null Optional", fallback);
        assertFalse("@Builder.Default must default to Optional.empty()", fallback.isPresent());
    }

    @Test
    public void explicitEmptyFallbackEqualsDefaultFallback() {
        IDependencyNode dependent = node(DEPENDENT_URI);
        IDependencyNode dependency = node(DEPENDENCY_URI);

        Dependency implicit = builderWith(dependent, dependency).withOrigin(origin()).build();
        Dependency explicit = builderWith(dependent, dependency).withOrigin(origin())
                .withFallback(Optional.empty())
                .build();

        assertEquals(implicit.getFallback(), explicit.getFallback());
        assertEquals(implicit, explicit);
        assertEquals(implicit.hashCode(), explicit.hashCode());
    }

    @Test
    public void builderAcceptsNullValuesWithoutValidation() {
        Dependency cut = Dependency.builder()
                .withDependent(null)
                .withDependency(null)
                .withOrigin(null)
                .build();

        assertNull(cut.getDependent());
        assertNull(cut.getDependency());
        assertNull(cut.getOrigin());
        assertNotNull("fallback must still default to Optional.empty()", cut.getFallback());
        assertFalse(cut.getFallback().isPresent());
    }

    // ------------------------------------------------------------------
    // edge cases - toString() error paths and details
    // ------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void toStringThrowsNullPointerExceptionWhenDependentIsNull() {
        Dependency.builder()
                .withDependency(node(DEPENDENCY_URI))
                .withOrigin(origin())
                .build()
                .toString();
    }

    @Test(expected = NullPointerException.class)
    public void toStringThrowsNullPointerExceptionWhenDependencyIsNull() {
        Dependency.builder()
                .withDependent(node(DEPENDENT_URI))
                .withOrigin(origin())
                .build()
                .toString();
    }

    @Test
    public void toStringRendersNullOriginAsLiteralNull() {
        Dependency cut = builderWith(node(DEPENDENT_URI), node(DEPENDENCY_URI)).build();

        assertThat(cut.toString(), Matchers.endsWithString(", origin=null]"));
    }

    @Test
    public void toStringDoesNotRenderTheFallback() {
        Dependency cut = builderWith(node(DEPENDENT_URI), node(DEPENDENCY_URI))
                .withOrigin(origin())
                .withFallback(Optional.of(node(FALLBACK_URI)))
                .build();

        assertThat(cut.toString(), Matchers.not(Matchers.containsString("fallback")));
        assertThat(cut.toString(), Matchers.not(Matchers.containsString(FALLBACK_URI)));
    }

    @Test
    public void toStringOnlyTouchesGetResourceUri() {
        IDependencyNode dependent = node(DEPENDENT_URI);
        IDependencyNode dependency = node(DEPENDENCY_URI);

        Dependency cut = builderWith(dependent, dependency)
                .withOrigin(origin())
                .withFallback(Optional.of(node(FALLBACK_URI)))
                .build();

        cut.toString();

        Mockito.verify(dependent, Mockito.times(1)).getResourceURI();
        Mockito.verify(dependency, Mockito.times(1)).getResourceURI();
        Mockito.verify(dependent, Mockito.never()).getResource();
        Mockito.verify(dependent, Mockito.never()).getResourceType();
        Mockito.verify(dependent, Mockito.never()).getFrameworkType();
        Mockito.verify(dependency, Mockito.never()).getResource();
        Mockito.verify(dependency, Mockito.never()).getResourceType();
        Mockito.verify(dependency, Mockito.never()).getFrameworkType();
    }

    // ------------------------------------------------------------------
    // edge cases - equals()/hashCode() negative and null paths
    // ------------------------------------------------------------------

    @Test
    public void dependenciesWithDifferentDependencyNodeAreNotEqual() {
        IDependencyNode dependent = node(DEPENDENT_URI);
        IDependency.Origin origin = origin();

        Dependency one = builderWith(dependent, node(DEPENDENCY_URI)).withOrigin(origin).build();
        Dependency two = builderWith(dependent, node("Encounter/999")).withOrigin(origin).build();

        assertNotEquals(one, two);
        assertNotEquals(two, one);
    }

    @Test
    public void dependenciesWithDifferentDependentNodeAreNotEqual() {
        IDependencyNode dependency = node(DEPENDENCY_URI);
        IDependency.Origin origin = origin();

        Dependency one = builderWith(node(DEPENDENT_URI), dependency).withOrigin(origin).build();
        Dependency two = builderWith(node("Patient/999"), dependency).withOrigin(origin).build();

        assertNotEquals(one, two);
    }

    @Test
    public void dependenciesWithDifferentFallbacksAreNotEqual() {
        IDependencyNode dependent = node(DEPENDENT_URI);
        IDependencyNode dependency = node(DEPENDENCY_URI);
        IDependency.Origin origin = origin();

        Dependency withoutFallback = builderWith(dependent, dependency).withOrigin(origin).build();
        Dependency withFallback = builderWith(dependent, dependency).withOrigin(origin)
                .withFallback(Optional.of(node(FALLBACK_URI)))
                .build();

        assertNotEquals(withoutFallback, withFallback);
        assertNotEquals(withFallback, withoutFallback);
    }

    @Test
    public void dependenciesWithDifferentOriginsAreNotEqual() {
        IDependency.Origin[] values = IDependency.Origin.values();
        Assume.assumeTrue("IDependency.Origin declares less than two constants", values.length > 1);

        IDependencyNode dependent = node(DEPENDENT_URI);
        IDependencyNode dependency = node(DEPENDENCY_URI);

        Dependency one = builderWith(dependent, dependency).withOrigin(values[0]).build();
        Dependency two = builderWith(dependent, dependency).withOrigin(values[1]).build();

        assertNotEquals(one, two);
        assertNotEquals(two, one);
    }

    @Test
    public void equalsIsFalseForNullAndForeignObjects() {
        Dependency cut = builderWith(node(DEPENDENT_URI), node(DEPENDENCY_URI))
                .withOrigin(origin())
                .build();

        assertFalse(cut.equals(null));
        assertFalse(cut.equals(new Object()));
        assertFalse(cut.equals("Dependency [dependent=" + DEPENDENT_URI + "]"));
    }

    @Test
    public void equalsAndHashCodeAreNullSafe() {
        Dependency one = Dependency.builder().build();
        Dependency two = Dependency.builder().build();

        assertEquals(one, two);
        assertEquals(one.hashCode(), two.hashCode());

        assertNotEquals(one, builderWith(node(DEPENDENT_URI), node(DEPENDENCY_URI)).build());
    }

    // ------------------------------------------------------------------
    // contract with IDependency
    // ------------------------------------------------------------------

    @Test
    public void dependencyIsAccessibleThroughTheIdependencyInterface() {
        IDependencyNode dependent = node(DEPENDENT_URI);
        IDependencyNode dependency = node(DEPENDENCY_URI);
        IDependency.Origin origin = origin();

        IDependency cut = builderWith(dependent, dependency)
                .withOrigin(origin)
                .withFallback(Optional.of(node(FALLBACK_URI)))
                .build();

        assertTrue(cut instanceof Dependency);
        assertSame(dependent, cut.getDependent());
        assertSame(dependency, cut.getDependency());
        assertSame(origin, cut.getOrigin());
        assertTrue(cut.getFallback().isPresent());
        assertEquals(FALLBACK_URI, cut.getFallback().get().getResourceURI());
    }
}
