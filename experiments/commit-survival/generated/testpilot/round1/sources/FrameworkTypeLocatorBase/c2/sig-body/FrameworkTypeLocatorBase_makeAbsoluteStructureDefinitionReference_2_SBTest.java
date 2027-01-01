// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;

import static org.junit.Assert.*;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException
public class FrameworkTypeLocatorBase_makeAbsoluteStructureDefinitionReference_2_SBTest {

    @Test
    public void testMakeAbsoluteStructureDefinitionReference() throws Exception {
        FrameworkTypeLocatorBase locator = createLocator();

        // 1) an already absolute reference must be returned unchanged
        URI absolute = locator.makeAbsoluteStructureDefinitionReference(
                "http://hl7.org/fhir/StructureDefinition/Patient");
        assertNotNull("an absolute reference must not be null", absolute);
        assertTrue("the result must be absolute", absolute.isAbsolute());
        assertEquals(new URI("http://hl7.org/fhir/StructureDefinition/Patient"), absolute);

        URI otherAbsolute = locator.makeAbsoluteStructureDefinitionReference(
                "https://example.org/fhir/StructureDefinition/Observation");
        assertNotNull(otherAbsolute);
        assertTrue(otherAbsolute.isAbsolute());
        assertEquals(new URI("https://example.org/fhir/StructureDefinition/Observation"), otherAbsolute);

        // 2) a relative reference must be completed with the HL7 structure definition prefix
        URI relative = locator.makeAbsoluteStructureDefinitionReference("Patient");
        assertNotNull("a relative reference must not be null", relative);
        assertTrue("a relative reference must become absolute, but was: " + relative,
                relative.isAbsolute());
        assertTrue("the reference must be kept at the end, but was: " + relative,
                relative.toString().endsWith("Patient"));
        assertNotEquals("the plain reference must not be returned unchanged",
                "Patient", relative.toString());

        URI relative2 = locator.makeAbsoluteStructureDefinitionReference("Observation/blood-pressure");
        assertNotNull(relative2);
        assertTrue("a relative reference must become absolute, but was: " + relative2,
                relative2.isAbsolute());
        assertTrue("the reference must be kept at the end, but was: " + relative2,
                relative2.toString().endsWith("Observation/blood-pressure"));

        // 3) all relative references share exactly the same prefix
        String prefix = relative.toString().substring(0, relative.toString().lastIndexOf("Patient"));
        assertFalse("the prefix must not be empty", prefix.isEmpty());
        assertTrue("both relative references must use the same prefix, but '"
                        + relative2 + "' does not start with '" + prefix + "'",
                relative2.toString().startsWith(prefix));
    }

    /**
     * Creates an instance of the class under test. If the class cannot be instantiated
     * directly (e.g. it is abstract) a mock which delegates to the real implementation
     * is used instead.
     */
    private FrameworkTypeLocatorBase createLocator() {
        try {
            Constructor<FrameworkTypeLocatorBase> constructor =
                    FrameworkTypeLocatorBase.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            FrameworkTypeLocatorBase locator = constructor.newInstance();
            ensureLoggerIsInitialized(locator);
            return locator;
        } catch (Throwable ignored) {
            // fall back to a mock that calls the real methods
        }
        FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);
        ensureLoggerIsInitialized(locator);
        return locator;
    }

    /**
     * Makes sure that the (possibly not initialized by a constructor) logger field is usable.
     */
    private void ensureLoggerIsInitialized(FrameworkTypeLocatorBase locator) {
        for (Class<?> type = FrameworkTypeLocatorBase.class; type != null; type = type.getSuperclass()) {
            Field field;
            try {
                field = type.getDeclaredField("logger");
            } catch (NoSuchFieldException e) {
                continue;
            }
            try {
                field.setAccessible(true);
                Object owner = Modifier.isStatic(field.getModifiers()) ? null : locator;
                if (field.get(owner) == null) {
                    field.set(owner, newLogger(field.getType()));
                }
            } catch (Throwable ignored) {
                // keep whatever value the field already has
            }
            return;
        }
    }

    private Object newLogger(Class<?> loggerType) {
        Object logger = invokeStaticFactory("org.slf4j.LoggerFactory", "getLogger",
                Class.class, FrameworkTypeLocatorBase.class);
        if (loggerType.isInstance(logger)) {
            return logger;
        }
        logger = invokeStaticFactory("java.util.logging.Logger", "getLogger",
                String.class, "de.fhlintstone.accessors.implementations");
        if (loggerType.isInstance(logger)) {
            return logger;
        }
        try {
            Constructor<?> constructor = loggerType.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private Object invokeStaticFactory(String className, String methodName,
                                       Class<?> parameterType, Object argument) {
        try {
            Class<?> factory = Class.forName(className);
            Method method = factory.getMethod(methodName, parameterType);
            return method.invoke(null, argument);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
