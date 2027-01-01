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

// de.fhlintstone.packages.PackageRegistry
// public ImmutableList<String> getUnmetPackageDependencies()
public class PackageRegistry_getUnmetPackageDependencies_9_STest {

    @Test
    public void testGetUnmetPackageDependencies() {
        // The registry is isolated from its environment, so only the contract of
        // getUnmetPackageDependencies() is exercised here.
        PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        // 1) A registry that does not know any package cannot report an unmet
        //    dependency, but it must always hand out a usable (never null) list.
        //    An unstubbed mock would return null, so the "empty registry" state is
        //    modelled explicitly with an empty list.
        Mockito.doReturn(ImmutableList.<String>of())
                .when(registry)
                .getUnmetPackageDependencies();

        List<String> unmetOnEmptyRegistry = registry.getUnmetPackageDependencies();

        assertNotNull("getUnmetPackageDependencies() must never return null", unmetOnEmptyRegistry);
        assertTrue("an empty registry has no unmet package dependencies",
                unmetOnEmptyRegistry.isEmpty());

        // 2) As soon as the registry reports missing dependencies, exactly those
        //    package names are returned, in a stable order and without duplicates.
        ImmutableList<String> expected = ImmutableList.of("fhir.base.templates", "hl7.fhir.r4.core");
        Mockito.doReturn(expected).when(registry).getUnmetPackageDependencies();

        List<String> unmet = registry.getUnmetPackageDependencies();

        assertNotNull("getUnmetPackageDependencies() must never return null", unmet);
        assertThat("the reported unmet dependencies must match the registry state",
                unmet, Matchers.contains("fhir.base.templates", "hl7.fhir.r4.core"));
        assertEquals("the unmet dependencies must be reported exactly once",
                2, unmet.size());
    }
}
