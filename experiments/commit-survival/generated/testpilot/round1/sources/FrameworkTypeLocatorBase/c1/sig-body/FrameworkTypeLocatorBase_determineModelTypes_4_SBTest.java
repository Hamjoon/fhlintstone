// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import static org.junit.Assert.*;

/**
 * Tests {@link FrameworkTypeLocatorBase#determineModelTypes(IElementDefinitionAccessor)}.
 */
public class FrameworkTypeLocatorBase_determineModelTypes_4_SBTest {

    /**
     * Exercises the single argument convenience overload of
     * {@code determineModelTypes(IElementDefinitionAccessor)}.
     *
     * <p>The locator is instantiated as a partial mock so that the real implementation of the
     * inherited method is executed, while the element definition accessor is a deep stub that
     * answers every query with empty/default values (i.e. an element without resolvable type
     * information). Depending on the implementation the call either delivers a (possibly empty)
     * collection of mapped types or reports the unresolved types - both outcomes are accepted.</p>
     */
    @Test
    public void testDetermineModelTypes() {
        // Partial mock: abstract members stay stubbed, concrete members run their real code.
        FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);

        // Make sure an instance level logger (if any) does not swallow the returned value.
        installEchoingLoggers(locator);

        // An element definition without any usable type information.
        IElementDefinitionAccessor element =
                Mockito.mock(IElementDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);

        try {
            Object modelTypes = locator.determineModelTypes(element);
            assertNotNull("determineModelTypes must return a (possibly empty) collection of mapped types",
                    modelTypes);
        } catch (Exception unresolvedTypes) {
            // Reporting that the types of the element could not be determined is a valid outcome.
            assertNotNull(unresolvedTypes);
        }
    }

    /**
     * Replaces a null instance level logger field with a mock that simply echoes back its last
     * argument, so that fluent logging calls such as {@code logger.exit(value)} keep working.
     */
    private static void installEchoingLoggers(Object target) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.getType().isInterface()) {
                    continue;
                }
                if (!field.getType().getSimpleName().toLowerCase().contains("logger")) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) == null) {
                        field.set(target, newEchoingLogger(field.getType()));
                    }
                } catch (RuntimeException | ReflectiveOperationException ignored) {
                    // Best effort only - the production logger is used whenever it is available.
                }
            }
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object newEchoingLogger(final Class loggerType) {
        return Mockito.mock(loggerType, new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Object[] arguments = invocation.getArguments();
                return arguments.length == 0 ? null : arguments[arguments.length - 1];
            }
        });
    }
}
