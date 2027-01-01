// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Tests {@link PackageRegistry#getResources(IFhirPackage)}.
 *
 * <p>A freshly created registry does not know about any package, therefore
 * {@code getResources(IFhirPackage)} has to reject the requested package with an
 * {@link IllegalArgumentException} whose message names the offending package.</p>
 *
 * <p>{@code PackageRegistry} does not offer a no-arg constructor (it requires an
 * {@code IContextProvider} and an {@code IResourceUtilities}), therefore the registry
 * is instantiated reflectively: every constructor parameter is replaced by a Mockito
 * mock. This keeps the test independent of the concrete dependency types/packages.</p>
 */
public class PackageRegistry_getResources_3_SBTest {

    private static final String UNREGISTERED_PACKAGE_NAME = "example.not.registered";

    /**
     * Creates a {@link PackageRegistry} instance, supplying mocks for all constructor
     * arguments (e.g. {@code IContextProvider} and {@code IResourceUtilities}).
     */
    private static PackageRegistry newRegistry() {
        final Constructor<?>[] constructors = PackageRegistry.class.getConstructors();
        final List<Constructor<?>> sorted = new ArrayList<>(Arrays.asList(constructors));
        sorted.sort(Comparator.comparingInt(Constructor::getParameterCount));

        for (final Constructor<?> constructor : sorted) {
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = Mockito.mock(parameterTypes[i], Mockito.RETURNS_SMART_NULLS);
            }

            try {
                return (PackageRegistry) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next available constructor
            }
        }

        throw new AssertionError("Could not instantiate a PackageRegistry instance");
    }

    @Test
    public void testGetResources() {
        final PackageRegistry registry = newRegistry();

        final IFhirPackage fhirPackage = Mockito.mock(IFhirPackage.class);
        Mockito.when(fhirPackage.getName()).thenReturn(UNREGISTERED_PACKAGE_NAME);

        // 1) Lookup of a package that was never registered must fail.
        try {
            final Object resources = registry.getResources(fhirPackage);
            fail("Expected an IllegalArgumentException for the unregistered package '"
                    + UNREGISTERED_PACKAGE_NAME + "' but received: " + resources);
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.notNullValue());
            assertThat(expected.getMessage(), Matchers.containsString(UNREGISTERED_PACKAGE_NAME));
            assertThat(expected.getMessage(), Matchers.containsString("has not been registered"));
        }

        // 2) The failing lookup must not change the state of the registry: repeating it
        //    yields exactly the same behaviour.
        try {
            registry.getResources(fhirPackage);
            fail("Expected an IllegalArgumentException for the unregistered package '"
                    + UNREGISTERED_PACKAGE_NAME + "' on the second lookup as well");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.containsString(UNREGISTERED_PACKAGE_NAME));
            assertThat(expected.getMessage(), Matchers.containsString("has not been registered"));
        }

        // 3) The package name is resolved from the passed in package while reporting.
        Mockito.verify(fhirPackage, Mockito.atLeast(2)).getName();
        Mockito.verifyNoMoreInteractions(fhirPackage);
    }
}
