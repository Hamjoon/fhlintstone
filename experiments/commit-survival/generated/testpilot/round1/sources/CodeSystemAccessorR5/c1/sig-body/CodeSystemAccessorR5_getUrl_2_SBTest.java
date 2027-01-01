// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getUrl()
// @Override
//     public Optional<String> getUrl() {
//         if (this.codeSystem.hasUrl()) {
//             return Optional.of(this.codeSystem.getUrl());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR5_getUrl_2_SBTest {

    private static final String TEST_URL = "http://example.org/fhir/CodeSystem/test-code-system";

    @Test
    public void testGetUrl() throws Exception {
        // Case 1: the wrapped CodeSystem carries a url -> the url is returned.
        CodeSystemAccessorR5 accessorWithUrl = newAccessor(TEST_URL);
        Optional<String> result = accessorWithUrl.getUrl();
        assertNotNull("getUrl() must never return null", result);
        assertTrue("getUrl() must be present when the CodeSystem has a url", result.isPresent());
        assertEquals(TEST_URL, result.get());

        // Case 2: the wrapped CodeSystem has no url -> an empty Optional is returned.
        CodeSystemAccessorR5 accessorWithoutUrl = newAccessor(null);
        Optional<String> emptyResult = accessorWithoutUrl.getUrl();
        assertNotNull("getUrl() must never return null", emptyResult);
        assertFalse("getUrl() must be empty when the CodeSystem has no url", emptyResult.isPresent());
    }

    /**
     * Creates a {@link CodeSystemAccessorR5} around a freshly created FHIR CodeSystem resource.
     *
     * @param url the url that is set on the resource, {@code null} keeps the resource without a url
     */
    private static CodeSystemAccessorR5 newAccessor(String url) throws Exception {
        // Determine the constructor that receives the FHIR CodeSystem resource.
        Constructor<?> constructor = null;
        Class<?> codeSystemType = null;
        for (Constructor<?> candidate : CodeSystemAccessorR5.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : candidate.getParameterTypes()) {
                if ("CodeSystem".equals(parameterType.getSimpleName())) {
                    constructor = candidate;
                    codeSystemType = parameterType;
                    break;
                }
            }
            if (constructor != null) {
                break;
            }
        }
        assertNotNull("CodeSystemAccessorR5 does not accept a FHIR CodeSystem resource", constructor);
        constructor.setAccessible(true);

        // Build the resource under test.
        Object codeSystem = codeSystemType.getDeclaredConstructor().newInstance();
        if (url != null) {
            codeSystemType.getMethod("setUrl", String.class).invoke(codeSystem, url);
        }

        // Fill the remaining constructor arguments (e.g. an IAccessorCache) with mocks/defaults.
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType == codeSystemType) {
                arguments[i] = codeSystem;
            } else if (parameterType.isInterface()) {
                arguments[i] = Mockito.mock(parameterType);
            } else {
                try {
                    arguments[i] = parameterType.getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException e) {
                    arguments[i] = Mockito.mock(parameterType);
                }
            }
        }

        return (CodeSystemAccessorR5) constructor.newInstance(arguments);
    }
}
