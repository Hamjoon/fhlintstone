// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.Collection;
import java.util.Collections;

public class GeneratedTypeNameRegistry_setConfiguration_1_SBTest {

    /**
     * Answer that never returns {@code null} for collection-like return types. The plain
     * default answer produced {@code null} for the concrete immutable collection types used by
     * {@link ProcessConfiguration}, which made the registry throw a NullPointerException while
     * iterating over the returned values.
     */
    private static final Answer<Object> EMPTY_COLLECTIONS_ANSWER = new Answer<Object>() {
        @Override
        public Object answer(InvocationOnMock invocation) {
            final Class<?> returnType = invocation.getMethod().getReturnType();
            if (returnType != null
                    && (Collection.class.isAssignableFrom(returnType)
                    || Iterable.class.isAssignableFrom(returnType))) {
                return Collections.emptyList();
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    };

    @Test
    public void testSetConfiguration() throws Exception {
        // A mocked configuration without any configured value sets or structure definitions.
        // Collection-returning methods yield empty collections, so the registry simply clears
        // its internal caches and processes nothing.
        final ProcessConfiguration configuration =
                Mockito.mock(ProcessConfiguration.class, EMPTY_COLLECTIONS_ANSWER);
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // The first call must not fail and must read both parts of the configuration.
        registry.setConfiguration(configuration);

        Mockito.verify(configuration).getValueSetEnums();
        Mockito.verify(configuration).getStructureDefinitionClasses();

        // Calling the method again replaces the previous configuration: the configuration
        // is read once more and the previously collected names are discarded beforehand.
        registry.setConfiguration(configuration);

        Mockito.verify(configuration, Mockito.times(2)).getValueSetEnums();
        Mockito.verify(configuration, Mockito.times(2)).getStructureDefinitionClasses();
    }
}
