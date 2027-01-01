// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import de.fhlintstone.process.ContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class ContextProvider_newJsonParser_3_SBUTest {

    /**
     * Finds a public method with the given name and parameter types.
     */
    private static Method findMethod(Object target, String name, Class<?>... paramTypes) {
        for (Method m : target.getClass().getMethods()) {
            if (!name.equals(m.getName())) {
                continue;
            }
            Class<?>[] actual = m.getParameterTypes();
            if (actual.length != paramTypes.length) {
                continue;
            }
            boolean match = true;
            for (int i = 0; i < actual.length; i++) {
                Class<?> expected = paramTypes[i];
                if (expected == boolean.class) {
                    if (!(actual[i] == boolean.class || actual[i] == Boolean.class)) {
                        match = false;
                        break;
                    }
                } else if (!expected.isAssignableFrom(actual[i])) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return m;
            }
        }
        return null;
    }

    @Test
    public void testNewJsonParser() throws Exception {
        final ContextProvider provider = new ContextProvider();

        // exercise the method under test
        final Object parser = provider.newJsonParser();

        // a parser instance must be handed out ...
        assertNotNull("newJsonParser() must not return null", parser);

        // ... and it must be usable/configurable: it has to offer a
        // setPrettyPrint(boolean) method (the JSON flavour of the parser).
        final Method prettySetter = findMethod(parser, "setPrettyPrint", boolean.class);
        assertNotNull(
                "newJsonParser() must return a configurable (JSON) parser supporting setPrettyPrint(boolean)",
                prettySetter);

        prettySetter.invoke(parser, Boolean.TRUE);

        // the returned parser must be able to parse a resource from JSON text
        final Method parseResource = findMethod(parser, "parseResource", String.class);
        assertNotNull("the parser must be able to parse resources", parseResource);

        final Object raw = parseResource.invoke(
                parser, "{\"resourceType\":\"Patient\",\"id\":\"example\"}");

        assertNotNull("the JSON parser must be able to parse a resource", raw);
        assertTrue(
                "parseResource(String) must deliver an IBaseResource",
                raw instanceof IBaseResource);

        final IBaseResource parsed = (IBaseResource) raw;
        assertEquals("Patient", parsed.fhirType());
        assertEquals("example", parsed.getIdElement().getIdPart());
    }
}
