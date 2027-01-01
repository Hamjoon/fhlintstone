package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import java.lang.reflect.Constructor;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ValueSetAccessorR5_getDescription_3_SBTest {

    /**
     * Builds a ValueSetAccessorR5 through its (IAccessorCache, ValueSet) constructor.
     * The cache type is resolved reflectively so that the test does not depend on
     * the exact package/name of the cache interface - only a mock instance is needed.
     */
    private static ValueSetAccessorR5 createAccessor(ValueSet valueSet) throws Exception {
        Constructor<?> target = null;
        for (Constructor<?> candidate : ValueSetAccessorR5.class.getConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 2 && ValueSet.class.equals(parameterTypes[1])) {
                target = candidate;
                break;
            }
        }
        assertNotNull("ValueSetAccessorR5 must offer a (IAccessorCache, ValueSet) constructor", target);
        target.setAccessible(true);

        Object cache = Mockito.mock(rawClass(target.getParameterTypes()[0]));
        return (ValueSetAccessorR5) target.newInstance(cache, valueSet);
    }

    @SuppressWarnings("rawtypes")
    private static Class rawClass(Class<?> type) {
        return type;
    }

    @Test
    public void testGetDescription() throws Exception {
        // --- case 1: the value set carries a description -------------------
        ValueSet valueSetWithDescription = Mockito.mock(ValueSet.class);
        Mockito.when(valueSetWithDescription.hasDescription()).thenReturn(true);
        Mockito.when(valueSetWithDescription.getDescription()).thenReturn("A test description");

        ValueSetAccessorR5 accessor = createAccessor(valueSetWithDescription);

        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("a present description is expected", description.isPresent());
        assertEquals("A test description", description.get());
        assertThat(description, Matchers.equalTo(Optional.of("A test description")));

        // --- case 2: the value set has no description ----------------------
        ValueSet valueSetWithoutDescription = Mockito.mock(ValueSet.class);
        Mockito.when(valueSetWithoutDescription.hasDescription()).thenReturn(false);

        ValueSetAccessorR5 emptyAccessor = createAccessor(valueSetWithoutDescription);

        Optional<String> emptyDescription = emptyAccessor.getDescription();

        assertNotNull("getDescription() must never return null", emptyDescription);
        assertFalse("an absent description is expected", emptyDescription.isPresent());
        assertThat(emptyDescription, Matchers.equalTo(Optional.empty()));
    }
}
