// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.Locale;
import java.util.Optional;

public class PackageRegistry_getUniqueResource_7_SBTest {

    /** A URI that is not contained in the registry at all. */
    private static final URI MISSING_URI = URI.create("https://example.org/fhir/Patient/123");

    /**
     * A second URI that is looked up as well. The internal lookup table of the registry is a
     * Guava {@link Multimap}; a multimap cannot associate a key with zero values, therefore a
     * URI without any attached resource is represented by the absence of that key - exactly the
     * same situation as for {@link #MISSING_URI}.
     */
    private static final URI EMPTY_URI = URI.create("https://example.org/fhir/Patient/456");

    @Test
    public void testGetUniqueResource() throws Exception {
        // Create the registry without executing any constructor, so that this test does not
        // depend on the internal way a registry is built up. The real implementation of
        // getUniqueResource(URI) is executed.
        PackageRegistry registry = Mockito.mock(PackageRegistry.class, Mockito.CALLS_REAL_METHODS);
        initializeLoggers(registry);

        // getUniqueResource(URI) resolves the given URI against the internal table of
        // resources. That table is declared as a com.google.common.collect.Multimap, so it has
        // to be provided as a Multimap (a plain Map is rejected by reflection). An empty
        // Multimap states that no resource at all is registered - neither for MISSING_URI nor
        // for EMPTY_URI.
        Multimap<URI, Object> resourcesByURI = ArrayListMultimap.create();
        injectResourcesByURI(registry, resourcesByURI);

        // Nothing is registered for MISSING_URI: the lookup must not fail, but must report
        // the absence of a resource with an empty Optional.
        var result = registry.getUniqueResource(MISSING_URI);

        assertNotNull("getUniqueResource must never return null", result);
        assertFalse("No resource is registered for " + MISSING_URI, result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.empty()));

        // The very same holds for a URI that is registered, but that has no resources.
        assertThat(registry.getUniqueResource(EMPTY_URI), Matchers.equalTo(Optional.empty()));
    }

    /**
     * Replaces every (instance) logger field of the given object with a mock, so that the
     * tracing calls of the implementation do not run into a {@code NullPointerException}
     * when the object was created without its constructor.
     */
    private static void initializeLoggers(Object target) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || !field.getName().toLowerCase(Locale.ROOT).contains("logger")) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) == null) {
                        field.set(target, Mockito.mock(field.getType()));
                    }
                } catch (IllegalAccessException | RuntimeException e) {
                    // A logger that cannot be replaced must not break this test.
                }
            }
        }
    }

    /**
     * Sets the internal lookup table {@code resourcesByURI} of the given registry. The field is
     * a Guava {@link Multimap}, hence a {@link Multimap} instance is injected.
     */
    private static void injectResourcesByURI(PackageRegistry registry, Multimap<URI, ?> resourcesByURI)
            throws Exception {
        for (Class<?> type = registry.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("resourcesByURI");
                field.setAccessible(true);
                field.set(registry, resourcesByURI);
                return;
            } catch (NoSuchFieldException e) {
                // continue with the next class of the hierarchy
            }
        }
        fail("PackageRegistry does not provide a field named 'resourcesByURI'");
    }
}
