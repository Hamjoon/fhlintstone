// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Coding;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptPropertyComponentAccessorR5_getValue_2_SBUTest {

    /**
     * The FHIR component type wrapped by the accessor is not referenced by name (it is not
     * resolvable in this compilation), therefore it is looked up from the accessor itself.
     */
    private static Constructor<?> sutConstructor() {
        for (Constructor<?> candidate : ConceptPropertyComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 2 && IAccessorCache.class.isAssignableFrom(parameterTypes[1])) {
                candidate.setAccessible(true);
                return candidate;
            }
        }
        throw new IllegalStateException("No constructor taking an " + IAccessorCache.class.getName()
                + " found in " + ConceptPropertyComponentAccessorR5.class.getName());
    }

    /**
     * Stubs a no-argument method of the mocked component.
     */
    private static void stub(final Object mock, final Class<?> mockType, final String methodName,
                             final Object returnValue) throws Exception {
        final Method method = mockType.getMethod(methodName);
        final Object lastInvocation = method.invoke(mock);
        Mockito.when(lastInvocation).thenReturn(returnValue);
    }

    @Test
    public void testGetValue() throws Exception {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final Constructor<?> constructor = sutConstructor();
        final Class<?> propertyType = constructor.getParameterTypes()[0];

        // ---- case 1: the property does not carry a value -> Optional#isEmpty() ----
        final Object propertyWithoutValue = Mockito.mock(propertyType);
        stub(propertyWithoutValue, propertyType, "hasValue", false);

        final ConceptPropertyComponentAccessorR5 accessorWithoutValue =
                (ConceptPropertyComponentAccessorR5) constructor.newInstance(propertyWithoutValue, cache);

        final Optional<ITypeAccessor> resultWithoutValue = accessorWithoutValue.getValue();

        assertNotNull("getValue() must never return null", resultWithoutValue);
        assertFalse("a property without a value must lead to an empty Optional",
                resultWithoutValue.isPresent());
        assertThat(resultWithoutValue, Matchers.equalTo(Optional.empty()));

        // ---- case 2: the property carries a value -> accessor of that value ----
        final Coding coding = new Coding(
                "http://terminology.hl7.org/CodeSystem/v3-ActCode",
                "SUBSETTED",
                "subsetted");

        final Object propertyWithValue = Mockito.mock(propertyType);
        stub(propertyWithValue, propertyType, "hasValue", true);
        stub(propertyWithValue, propertyType, "getValue", coding);

        final ITypeAccessor expectedValueAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.doReturn(expectedValueAccessor).when(cache)
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        final ConceptPropertyComponentAccessorR5 accessorWithValue =
                (ConceptPropertyComponentAccessorR5) constructor.newInstance(propertyWithValue, cache);

        final Optional<ITypeAccessor> resultWithValue = accessorWithValue.getValue();

        assertTrue("a property with a value must lead to a present Optional",
                resultWithValue.isPresent());
        assertThat(resultWithValue.get(), Matchers.sameInstance(expectedValueAccessor));

        Mockito.verify(cache).getAccessor(Mockito.eq(coding), Mockito.eq(ITypeAccessor.class));
    }
}
