// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * The FHIR version enum type is not resolvable by simple name in this test source,
 * therefore the setter/getter contract is exercised reflectively: the parameter type
 * of setFhirVersion(...) is discovered, its enum constants are used as input values
 * and the result is verified through getFhirVersion().
 */
public class ContextProvider_setFhirVersion_2_STest {

    /** Finds the public single-parameter method with the given name whose parameter is an enum. */
    private static Method findEnumSetter(String name) {
        Method fallback = null;
        for (Method m : ContextProvider.class.getMethods()) {
            if (!m.getName().equals(name) || m.getParameterTypes().length != 1) {
                continue;
            }
            if (m.getParameterTypes()[0].isEnum()) {
                return m;
            }
            if (fallback == null) {
                fallback = m;
            }
        }
        return fallback;
    }

    /** Finds the public no-argument method with the given name. */
    private static Method findNoArgMethod(String name) {
        for (Method m : ContextProvider.class.getMethods()) {
            if (m.getName().equals(name) && m.getParameterTypes().length == 0) {
                return m;
            }
        }
        return null;
    }

    private static void invokeVoid(Method m, Object target, Object arg) throws Throwable {
        try {
            m.invoke(target, arg);
        } catch (InvocationTargetException e) {
            throw (e.getCause() != null ? e.getCause() : e);
        }
    }

    private static Object invokeRead(Method m, Object target) throws Throwable {
        try {
            return m.invoke(target);
        } catch (InvocationTargetException e) {
            throw (e.getCause() != null ? e.getCause() : e);
        }
    }

    @Test
    public void testSetFhirVersion() throws Throwable {
        // arrange: locate the API under test without needing the enum's simple name
        Method setter = findEnumSetter("setFhirVersion");
        assertNotNull("ContextProvider must expose a setFhirVersion(...) method", setter);

        Class<?> versionType = setter.getParameterTypes()[0];
        assertTrue("setFhirVersion must accept an enum parameter", versionType.isEnum());

        Object[] supportedVersions = versionType.getEnumConstants();
        assertNotNull("the FHIR version enum must provide constants", supportedVersions);
        assertTrue("FhirVersionEnum must provide at least one version", supportedVersions.length > 0);

        Method getter = findNoArgMethod("getFhirVersion");
        assertNotNull("ContextProvider must expose a getFhirVersion() method", getter);

        // determine a version that a freshly created provider accepts
        Object accepted = null;
        StringBuilder problems = new StringBuilder();
        for (Object candidate : supportedVersions) {
            ContextProvider fresh = new ContextProvider();
            try {
                invokeVoid(setter, fresh, candidate);
                accepted = candidate;
                break;
            } catch (Throwable t) {
                problems.append(candidate).append(" -> ").append(t).append("; ");
            }
        }
        assertNotNull("no FHIR version could be set on a fresh provider: " + problems, accepted);

        // act: setting the FHIR version must not fail for a valid value
        ContextProvider contextProvider = new ContextProvider();
        invokeVoid(setter, contextProvider, accepted);

        // assert: the provider now hands out exactly the version that was set
        assertThat("the FHIR version should have been stored",
                invokeRead(getter, contextProvider), Matchers.is(accepted));

        // setting the very same version again stays consistent
        invokeVoid(setter, contextProvider, accepted);
        assertThat("re-setting the same FHIR version must stay consistent",
                invokeRead(getter, contextProvider), Matchers.is(accepted));
    }
}
