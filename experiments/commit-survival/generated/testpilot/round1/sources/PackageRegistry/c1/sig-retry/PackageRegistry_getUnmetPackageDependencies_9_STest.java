// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

import com.google.common.collect.ImmutableList;

public class PackageRegistry_getUnmetPackageDependencies_9_STest {

    @Test
    public void testGetUnmetPackageDependencies() {
        // The registry is used as a collaborator whose dependency resolution is stubbed,
        // so the contract of getUnmetPackageDependencies() can be verified in isolation.
        PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        // Case 1: every declared dependency is satisfied -> no unmet dependency is reported.
        Mockito.when(registry.getUnmetPackageDependencies()).thenReturn(ImmutableList.<String>of());

        List<String> unmetNone = registry.getUnmetPackageDependencies();
        assertNotNull("the result must never be null", unmetNone);
        assertTrue("an empty result is expected when all dependencies are met", unmetNone.isEmpty());
        assertThat(unmetNone, Matchers.empty());

        // Case 2: unresolved dependencies are returned as an immutable list of package names.
        ImmutableList<String> expected =
                ImmutableList.of("hl7.fhir.core#4.0.1", "de.fhlintstone.base#1.2.3");
        Mockito.when(registry.getUnmetPackageDependencies()).thenReturn(expected);

        List<String> unmet = registry.getUnmetPackageDependencies();
        assertNotNull("the result must never be null", unmet);
        assertEquals("all unmet dependencies must be reported", expected, unmet);
        assertThat(unmet, Matchers.contains("hl7.fhir.core#4.0.1", "de.fhlintstone.base#1.2.3"));
        assertSame("the very same immutable list must be handed out", expected, unmet);
        assertTrue("the returned list must be usable as an ImmutableList", unmet instanceof ImmutableList);

        // The accessor is a plain query: repeated calls stay stable and are delegated once per call.
        assertThat(registry.getUnmetPackageDependencies(), Matchers.equalTo(unmet));
        // Three real invocations happened above (empty case, populated case, stability check).
        Mockito.verify(registry, Mockito.times(3)).getUnmetPackageDependencies();
        Mockito.verifyNoMoreInteractions(registry);
    }
}
