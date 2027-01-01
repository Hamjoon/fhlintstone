package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.*;

public class CodeSystemAccessorR4B_getUrl_2_SBTest {

    /**
     * Builds a {@link CodeSystemAccessorR4B} around the given {@link CodeSystem}.
     * The constructor lookup is done reflectively so that additional dependencies
     * (e.g. an {@link IAccessorCache}) are provided automatically.
     */
    private static CodeSystemAccessorR4B createAccessor(CodeSystem codeSystem) throws Exception {
        Constructor<?> candidate = null;
        for (Constructor<?> constructor : CodeSystemAccessorR4B.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (parameterType.isAssignableFrom(CodeSystem.class)) {
                    candidate = constructor;
                    break;
                }
            }
            if (candidate != null) {
                break;
            }
        }
        if (candidate == null) {
            throw new IllegalStateException("No suitable constructor found for CodeSystemAccessorR4B");
        }

        candidate.setAccessible(true);
        Class<?>[] parameterTypes = candidate.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isAssignableFrom(CodeSystem.class)) {
                arguments[i] = codeSystem;
            } else if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            } else {
                arguments[i] = null;
            }
        }
        return (CodeSystemAccessorR4B) candidate.newInstance(arguments);
    }

    @Test
    public void testGetUrl() throws Exception {
        // given: a code system that carries a url
        String expectedUrl = "http://example.org/fhir/CodeSystem/test-codes";
        CodeSystem codeSystemWithUrl = new CodeSystem();
        codeSystemWithUrl.setUrl(expectedUrl);

        CodeSystemAccessorR4B accessorWithUrl = createAccessor(codeSystemWithUrl);

        // when
        Optional<String> url = accessorWithUrl.getUrl();

        // then
        assertNotNull("getUrl() must never return null", url);
        assertTrue("A code system with a url must return an present value", url.isPresent());
        assertEquals(expectedUrl, url.get());

        // and: a code system without a url yields an empty optional
        CodeSystem codeSystemWithoutUrl = new CodeSystem();
        CodeSystemAccessorR4B accessorWithoutUrl = createAccessor(codeSystemWithoutUrl);

        Optional<String> emptyUrl = accessorWithoutUrl.getUrl();

        assertNotNull("getUrl() must never return null", emptyUrl);
        assertFalse("A code system without a url must return an empty optional", emptyUrl.isPresent());
    }
}
