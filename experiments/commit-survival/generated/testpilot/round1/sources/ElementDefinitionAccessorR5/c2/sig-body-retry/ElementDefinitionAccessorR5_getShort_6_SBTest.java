// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getShort()
// @Override
//     public Optional<String> getShort() {
//         if (this.elementDefinition.hasShort()) {
//             return Optional.of(this.elementDefinition.getShort());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR5_getShort_6_SBTest {

    @Test
    public void testGetShort() throws Exception {
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- given: the wrapped ElementDefinition carries a "short" ---------
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.hasShort()).thenReturn(true);
        Mockito.when(elementDefinition.getShort()).thenReturn("Given name - mandatory");

        ElementDefinitionAccessorR5 accessor = createAccessor(elementDefinition, accessorCache);

        // --- when -----------------------------------------------
        Optional<String> result = accessor.getShort();

        // --- then: the short value is wrapped into an Optional ----
        assertTrue("getShort() must return a present Optional", result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.of("Given name - mandatory")));
        assertEquals("Given name - mandatory", result.get());
        Mockito.verify(elementDefinition).hasShort();
        Mockito.verify(elementDefinition).getShort();

        // --- given: the wrapped ElementDefinition has no "short" -----------
        ElementDefinition emptyElementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(emptyElementDefinition.hasShort()).thenReturn(false);

        ElementDefinitionAccessorR5 emptyAccessor = createAccessor(emptyElementDefinition, accessorCache);

        // --- when -----------------------------------------------
        Optional<String> emptyResult = emptyAccessor.getShort();

        // --- then: an empty Optional is returned ------------------
        assertFalse("getShort() must return an empty Optional", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Optional.<String>empty()));
        Mockito.verify(emptyElementDefinition).hasShort();
        Mockito.verify(emptyElementDefinition, Mockito.never()).getShort();
    }

    /**
     * Creates the accessor under test.
     *
     * The constructor of {@link ElementDefinitionAccessorR5} expects the
     * {@link IAccessorCache} together with the wrapped {@link ElementDefinition},
     * but the order of those two parameters is not guaranteed. Therefore the
     * matching constructor is searched for instead of hard coding one argument
     * order (which caused the "ElementDefinition cannot be converted to
     * IAccessorCache" compile error).
     */
    private static ElementDefinitionAccessorR5 createAccessor(ElementDefinition elementDefinition,
            IAccessorCache accessorCache) throws Exception {
        for (Constructor<?> constructor : ElementDefinitionAccessorR5.class.getDeclaredConstructors()) {
            Object[] arguments = buildArguments(constructor.getParameterTypes(), elementDefinition, accessorCache);
            if (arguments != null) {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR5) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException(
                "ElementDefinitionAccessorR5 provides no constructor for an ElementDefinition and an IAccessorCache");
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes, ElementDefinition elementDefinition,
            IAccessorCache accessorCache) {
        Object[] arguments = new Object[parameterTypes.length];
        boolean elementDefinitionUsed = false;

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];

            boolean fitsElementDefinition = parameterType.isInstance(elementDefinition)
                    && !parameterType.isInstance(accessorCache);
            boolean fitsAccessorCache = parameterType.isInstance(accessorCache)
                    && !parameterType.isInstance(elementDefinition);

            if (fitsElementDefinition) {
                arguments[i] = elementDefinition;
                elementDefinitionUsed = true;
            } else if (fitsAccessorCache) {
                arguments[i] = accessorCache;
            } else {
                // this constructor cannot be used for this test
                return null;
            }
        }

        return elementDefinitionUsed ? arguments : null;
    }
}
