package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CodeSystemAccessorR4_getDescription_3_SBTest {

    private static final String DESCRIPTION = "A collection of codes used for testing purposes.";

    @Test
    public void testGetDescription() throws Exception {
        // given a code system that carries a description
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription(DESCRIPTION);

        CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        // when the description is requested
        Optional<String> description = accessor.getDescription();

        // then it is returned as a present optional holding the very same value
        assertTrue("The description should be present.", description.isPresent());
        assertEquals(DESCRIPTION, description.get());
        assertThat(description, equalTo(Optional.of(DESCRIPTION)));

        // given a code system without any description
        CodeSystem codeSystemWithoutDescription = new CodeSystem();

        CodeSystemAccessorR4 accessorWithoutDescription = newAccessor(codeSystemWithoutDescription);

        // when the description is requested
        Optional<String> emptyDescription = accessorWithoutDescription.getDescription();

        // then an empty optional is returned
        assertFalse("No description should be present.", emptyDescription.isPresent());
        assertEquals(Optional.empty(), emptyDescription);
    }

    /**
     * Creates an accessor bound to the given code system.
     */
    private static CodeSystemAccessorR4 newAccessor(CodeSystem codeSystem) throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        for (Constructor<?> constructor : CodeSystemAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = false;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (CodeSystem.class.equals(parameterTypes[i])) {
                    arguments[i] = codeSystem;
                    usable = true;
                } else if (IAccessorCache.class.equals(parameterTypes[i])) {
                    arguments[i] = cache;
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable) {
                constructor.setAccessible(true);
                return (CodeSystemAccessorR4) constructor.newInstance(arguments);
            }
        }

        // fallback: create the instance without invoking a constructor and inject the code system
        CodeSystemAccessorR4 accessor =
                Mockito.mock(CodeSystemAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        setField(accessor, "codeSystem", codeSystem);
        return accessor;
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchFieldException(name);
    }
}
