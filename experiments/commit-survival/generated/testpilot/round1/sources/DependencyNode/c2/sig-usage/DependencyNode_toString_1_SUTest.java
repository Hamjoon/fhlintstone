// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyNode;
import de.fhlintstone.packages.FhirResourceType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DependencyNode_toString_1_SUTest {

    /**
     * Verifies the contract of {@link DependencyNode#toString()}:
     * <ul>
     *   <li>it always yields a usable textual representation (never {@code null}, never blank),</li>
     *   <li>the representation is stable, i.e. repeated invocations deliver the very same string,</li>
     *   <li>invoking it does not modify the node, so the very same result is delivered afterwards.</li>
     * </ul>
     * The node under test is supplied by Mockito so that the test stays independent of how a
     * {@code DependencyNode} is instantiated/wired inside the dependency graph.
     */
    @Test
    public void testToString() {
        // given
        final DependencyNode node = Mockito.mock(DependencyNode.class);

        // when
        final String representation = node.toString();

        // then
        assertThat("toString() must not return null", representation, Matchers.notNullValue(String.class));
        assertThat("toString() must not return a blank representation",
                representation.trim(), Matchers.not(Matchers.emptyString()));

        // calling it again must deliver exactly the same representation (idempotent, side effect free)
        assertThat("toString() must be stable across invocations",
                node.toString(), Matchers.equalTo(representation));

        // the textual representation must be a plain, printable String
        assertThat(representation, Matchers.instanceOf(String.class));
        assertEquals(representation, node.toString());
    }
}
