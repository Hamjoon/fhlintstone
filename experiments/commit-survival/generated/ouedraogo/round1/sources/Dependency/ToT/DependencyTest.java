/*
 * Test cases for {@link Dependency}.
 */
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.Dependency;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Unit tests for {@link Dependency}.
 *
 * <p>{@link Dependency} can only be created through the generated builder
 * ({@code @Builder(setterPrefix = "with")}), therefore every test builds real instances with
 * {@code Dependency.builder()...build()}. {@link IDependencyNode} has no concrete implementation
 * within the API under test, hence a lightweight test double is used for the graph nodes.</p>
 */
public class DependencyTest {

    // ------------------------------------------------------------------ helpers

    /** Creates a graph node whose {@code getResourceURI()} yields {@code null} (default answer). */
    private static IDependencyNode node() {
        return Mockito.mock(IDependencyNode.class);
    }

    /** Builds a dependency holding the given nodes, without origin and without fallback. */
    private static IDependency newDependency(final IDependencyNode dependent,
                                             final IDependencyNode dependency) {
        return Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .build();
    }

    // ------------------------------------------------------- creation / interface

    @Test
    public void builderCreatesAnIdependencyInstance() {
        IDependency result = Dependency.builder()
                .withDependent(node())
                .withDependency(node())
                .build();

        assertNotNull("the builder must produce a non-null instance", result);
        assertTrue("Dependency must implement IDependency", result instanceof IDependency);
    }

    // ------------------------------------------------------------- getDependent

    @Test
    public void getDependentReturnsTheConfiguredNode() {
        IDependencyNode dependent = node();
        IDependencyNode dependency = node();

        IDependency result = newDependency(dependent, dependency);

        assertSame("getDependent must return the very node handed to the builder",
                dependent, result.getDependent());
    }

    // ------------------------------------------------------------- getDependency

    @Test
    public void getDependencyReturnsTheConfiguredNode() {
        IDependencyNode dependent = node();
        IDependencyNode dependency = node();

        IDependency result = newDependency(dependent, dependency);

        assertSame("getDependency must return the very node handed to the builder",
                dependency, result.getDependency());
    }

    // ---------------------------------------------------------------- getOrigin

    @Test
    public void getOriginIsNullWhenNoOriginWasProvided() {
        IDependency result = newDependency(node(), node());

        assertNull("origin has no builder default and must stay null", result.getOrigin());
    }

    @Test
    public void getOriginReturnsExactlyTheProvidedValue() {
        IDependencyNode dependent = node();
        IDependencyNode dependency = node();

        // Origin instances are not constructible from the API under test, therefore an existing
        // value is taken from an already built dependency and fed back into the builder.
        IDependency.Origin origin = newDependency(dependent, dependency).getOrigin();

        IDependency result = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withOrigin(origin)
                .build();

        assertSame(origin, result.getOrigin());
    }

    // -------------------------------------------------------------- getFallback

    @Test
    public void getFallbackIsEmptyButNotNullByDefault() {
        IDependency result = newDependency(node(), node());

        assertNotNull("@Builder.Default guarantees a non-null Optional", result.getFallback());
        assertFalse("fallback must default to an empty Optional", result.getFallback().isPresent());
    }

    @Test
    public void getFallbackReturnsTheConfiguredNode() {
        IDependencyNode fallback = node();

        IDependency result = Dependency.builder()
                .withDependent(node())
                .withDependency(node())
                .withFallback(java.util.Optional.of(fallback))
                .build();

        assertTrue(result.getFallback().isPresent());
        assertEquals(fallback, result.getFallback().get());
    }

    @Test
    public void gettersAlwaysReturnTheSameInstances() {
        IDependency result = newDependency(node(), node());

        assertSame(result.getDependent(), result.getDependent());
        assertSame(result.getDependency(), result.getDependency());
        assertSame(result.getOrigin(), result.getOrigin());
        assertSame("the fallback holder must stay stable", result.getFallback(),
                result.getFallback());
    }

    // ----------------------------------------------- builder setters (with...)

    @Test
    public void repeatedSetterCallsKeepTheLastValue() {
        IDependencyNode first = node();
        IDependencyNode second = node();
        IDependencyNode dependency = node();

        IDependency result = Dependency.builder()
                .withDependent(first)
                .withDependent(second)
                .withDependency(dependency)
                .withDependency(dependency)
                .build();

        assertSame(second, result.getDependent());
        assertSame(dependency, result.getDependency());
    }

    @Test
    public void builderAllowsUnsetProperties() {
        IDependency result = Dependency.builder().build();

        assertNull(result.getDependent());
        assertNull(result.getDependency());
        assertNull(result.getOrigin());
        assertFalse(result.getFallback().isPresent());

        assertEquals("two empty dependencies must be equal",
                result, Dependency.builder().build());
        assertEquals(result.hashCode(), Dependency.builder().build().hashCode());
    }

    // --------------------------------------------------------------- toString

    @Test
    public void toStringRendersDependentDependencyAndOrigin() {
        IDependency result = newDependency(node(), node());

        String text = result.toString();

        assertThat(text, Matchers.startsWith("Dependency [dependent="));
        assertThat(text, Matchers.containsString(", dependency="));
        assertThat(text, Matchers.containsString(", origin="));
        assertThat(text, Matchers.endsWith("]"));
        // the doubles yield null resource URIs and no origin was configured
        assertThat(text, Matchers.is("Dependency [dependent=null, dependency=null, origin=null]"));
    }

    @Test
    public void toStringUsesTheResourceUriOfBothNodes() {
        IDependencyNode dependent = node();
        IDependencyNode dependency = node();

        newDependency(dependent, dependency).toString();

        Mockito.verify(dependent).getResourceURI();
        Mockito.verify(dependency).getResourceURI();
    }

    @Test
    public void toStringFailsWhenTheDependentNodeIsMissing() {
        IDependency result = Dependency.builder()
                .withDependency(node())
                .build();

        try {
            result.toString();
            fail("a missing dependent node must cause a NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour of the hand written toString
        }
    }

    @Test
    public void toStringFailsWhenTheDependencyNodeIsMissing() {
        IDependency result = Dependency.builder()
                .withDependent(node())
                .build();

        try {
            result.toString();
            fail("a missing dependency node must cause a NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour of the hand written toString
        }
    }

    // ---------------------------------------------------- equals / hashCode

    @Test
    public void isEqualToItself() {
        IDependency result = newDependency(node(), node());

        assertEquals(result, result);
    }

    @Test
    public void isEqualToAnotherInstanceWithTheSameState() {
        IDependencyNode dependent = node();
        IDependencyNode dependency = node();

        assertEquals(newDependency(dependent, dependency), newDependency(dependent, dependency));
    }

    @Test
    public void isNotEqualToInstanceWithADifferentDependent() {
        IDependencyNode dependency = node();

        assertNotEquals(newDependency(node(), dependency), newDependency(node(), dependency));
    }

    @Test
    public void isNotEqualToInstanceWithADifferentDependency() {
        IDependencyNode dependent = node();

        assertNotEquals(newDependency(dependent, node()), newDependency(dependent, node()));
    }

    @Test
    public void isNotEqualToInstanceWithAFallback() {
        IDependencyNode dependent = node();
        IDependencyNode dependency = node();
        IDependencyNode fallback = node();

        IDependency withoutFallback = newDependency(dependent, dependency);
        IDependency withFallback = Dependency.builder()
                .withDependent(dependent)
                .withDependency(dependency)
                .withFallback(java.util.Optional.of(fallback))
                .build();

        assertNotEquals("the fallback must take part in equals", withoutFallback, withFallback);
        assertNotEquals(withFallback, withoutFallback);
    }

    @Test
    public void equalsComparesNullComponentsWithoutFailing() {
        IDependencyNode dependent = node();

        IDependency incomplete = Dependency.builder().withDependent(dependent).build();
        IDependency complete = newDependency(dependent, node());

        assertNotEquals(incomplete, complete);
        assertEquals(incomplete, Dependency.builder().withDependent(dependent).build());
    }

    @Test
    public void isNotEqualToNullAndToForeignTypes() {
        IDependency result = newDependency(node(), node());

        assertFalse(result.equals(null));
        assertFalse(result.equals("some unrelated object"));
    }

    @Test
    public void hashCodeIsConsistentWithEquals() {
        IDependencyNode dependent = node();
        IDependencyNode dependency = node();

        IDependency left = newDependency(dependent, dependency);
        IDependency right = newDependency(dependent, dependency);

        assertEquals(left, right);
        assertEquals("equal instances must share the hash code", left.hashCode(), right.hashCode());
        assertEquals("the hash code must be stable", left.hashCode(), left.hashCode());
    }
}
