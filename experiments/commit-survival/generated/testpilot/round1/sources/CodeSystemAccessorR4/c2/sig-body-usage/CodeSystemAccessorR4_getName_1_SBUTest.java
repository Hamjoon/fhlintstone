package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

public class CodeSystemAccessorR4_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // --- case 1: the underlying CodeSystem carries a name -------------------
        CodeSystem namedCodeSystem = new CodeSystem();
        namedCodeSystem.setName("http://loinc.org");

        CodeSystemAccessorR4 accessor = instantiate(namedCodeSystem);
        assertNotNull("the accessor under test must be created", accessor);

        Optional<String> name = accessor.getName();
        assertNotNull("getName() must never return null", name);
        assertTrue("getName() must be present for a named CodeSystem", name.isPresent());
        assertEquals("http://loinc.org", name.get());

        // --- case 2: the underlying CodeSystem has no name ----------------------
        CodeSystem unnamedCodeSystem = new CodeSystem();
        assertFalse("precondition: the CodeSystem must not have a name",
                unnamedCodeSystem.hasName());

        CodeSystemAccessorR4 accessorWithoutName = instantiate(unnamedCodeSystem);
        Optional<String> emptyName = accessorWithoutName.getName();
        assertNotNull("getName() must never return null", emptyName);
        assertFalse("getName() must be empty for a CodeSystem without name", emptyName.isPresent());
        assertEquals(Optional.empty(), emptyName);
    }

    /**
     * Creates the accessor for the given CodeSystem resource. The constructor is resolved
     * reflectively so that the resource itself and (if required) an accessor cache are
     * injected into the available constructor.
     */
    private static CodeSystemAccessorR4 instantiate(CodeSystem codeSystem) throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Constructor<?> chosen = null;
        Object[] chosenArgs = null;

        for (Constructor<?> candidate : CodeSystemAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            Object[] args = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isAssignableFrom(codeSystem.getClass())) {
                    args[i] = codeSystem;
                } else if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    args[i] = cache;
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable && (chosen == null || parameterTypes.length > chosen.getParameterCount())) {
                chosen = candidate;
                chosenArgs = args;
            }
        }

        if (chosen == null) {
            throw new IllegalStateException(
                    "No usable constructor found for " + CodeSystemAccessorR4.class.getName());
        }

        chosen.setAccessible(true);
        return (CodeSystemAccessorR4) chosen.newInstance(chosenArgs);
    }
}
