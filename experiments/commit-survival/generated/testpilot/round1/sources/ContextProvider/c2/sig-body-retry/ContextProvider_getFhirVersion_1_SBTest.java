// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import de.fhlintstone.process.ContextProvider;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public Optional<FhirVersionEnum> getFhirVersion()
// @Override
//     public Optional<FhirVersionEnum> getFhirVersion() {
//         return this.fhirVersion;
//     }
public class ContextProvider_getFhirVersion_1_SBTest {

    @Test
    public void testGetFhirVersion() throws Exception {
        // Create an instance whose real (non-stubbed) methods are executed, so that
        // the production code of getFhirVersion() is really exercised.
        ContextProvider provider = Mockito.mock(ContextProvider.class, Mockito.CALLS_REAL_METHODS);

        // Inject the state that getFhirVersion() simply hands out again.
        Field fhirVersionField = ContextProvider.class.getDeclaredField("fhirVersion");
        fhirVersionField.setAccessible(true);

        // Resolve the FHIR version enum reflectively from the method signature, so that
        // the test does not depend on the package the enum lives in.
        Method getFhirVersion = ContextProvider.class.getMethod("getFhirVersion");

        Type genericReturnType = getFhirVersion.getGenericReturnType();
        assertTrue("getFhirVersion() must return an Optional",
                genericReturnType instanceof ParameterizedType);

        Type valueType = ((ParameterizedType) genericReturnType).getActualTypeArguments()[0];
        assertTrue("The Optional must be parameterised with a concrete type",
                valueType instanceof Class);

        Class<?> fhirVersionEnumClass = (Class<?>) valueType;
        assertTrue("The Optional must carry the FHIR version enum",
                fhirVersionEnumClass.isEnum());

        Object[] constants = fhirVersionEnumClass.getEnumConstants();
        assertNotNull("The FHIR version enum must declare constants", constants);
        assertTrue("The FHIR version enum must declare constants", constants.length > 0);

        Object fhirVersion = constants[0];
        for (Object constant : constants) {
            if ("DSTU3".equals(((Enum<?>) constant).name())) {
                fhirVersion = constant;
                break;
            }
        }

        // Case 1: a FHIR version is present -> it must be returned unchanged.
        Optional<?> expected = Optional.of(fhirVersion);
        fhirVersionField.set(provider, expected);

        Object actual = getFhirVersion.invoke(provider);

        assertThat(actual, notNullValue());
        assertThat(actual, equalTo((Object) expected));
        assertEquals(expected, actual);
        assertTrue("the returned Optional must carry a value", ((Optional<?>) actual).isPresent());
        assertSame(fhirVersion, ((Optional<?>) actual).get());

        // Case 2: no FHIR version available -> an empty Optional must be returned.
        Optional<?> emptyExpected = Optional.empty();
        fhirVersionField.set(provider, emptyExpected);

        Object emptyResult = getFhirVersion.invoke(provider);

        assertThat(emptyResult, notNullValue());
        assertThat(emptyResult, equalTo((Object) emptyExpected));
        assertEquals(emptyExpected, emptyResult);
        assertFalse("the returned Optional must be empty", ((Optional<?>) emptyResult).isPresent());
    }
}
