// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the manually curated wiring of FHIR resource URIs to Java types in
 * {@link FrameworkTypeLocatorR4#getWiredImplementation(String)}.
 *
 * <p>The original test referenced {@code com.squareup.javapoet.TypeName}/{@code ClassName}, which are
 * not available on the test class path. Therefore the returned {@code Optional} is inspected purely
 * through its {@code toString()} representation (which for a wired type renders the fully qualified
 * Java type name), keeping the original expectations intact.</p>
 */
public class FrameworkTypeLocatorR4_getWiredImplementation_1_SBTest {

    /**
     * Creates an instance of the class under test. The class does not necessarily offer a usable
     * no-arg constructor, therefore several strategies are tried, ending in a Mockito instance
     * delegating to the real implementation.
     */
    private static Object createCut() {
        // 1) no-arg constructor
        try {
            final Constructor<FrameworkTypeLocatorR4> constructor =
                    FrameworkTypeLocatorR4.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final ReflectiveOperationException ignored) {
            // fall through
        }

        // 2) any declared constructor, filled with sensible defaults
        for (final Constructor<?> constructor : FrameworkTypeLocatorR4.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = defaultValue(parameterTypes[i]);
                }
                return constructor.newInstance(arguments);
            } catch (final ReflectiveOperationException ignored) {
                // try the next one
            }
        }

        // 3) Mockito fallback delegating to the real methods
        return Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object defaultValue(final Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        return null;
    }

    /**
     * Invokes {@code getWiredImplementation(String)} reflectively so that neither the (missing)
     * JavaPoet types nor the visibility of the method are a problem at compile time.
     */
    private static Object getWiredImplementation(final Object cut, final String uri) throws Exception {
        final Method method =
                FrameworkTypeLocatorR4.class.getDeclaredMethod("getWiredImplementation", String.class);
        method.setAccessible(true);
        try {
            return method.invoke(cut, uri);
        } catch (final InvocationTargetException e) {
            final Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new RuntimeException(cause);
        }
    }

    @Test
    public void testGetWiredImplementation() throws Exception {

        final Object cut = createCut();
        assertNotNull("Could not create an instance of the class under test.", cut);

        // ===== HL7 FHIR R4 primitive datatypes =============================================
        final Object wiredString =
                getWiredImplementation(cut, "http://hl7.org/fhir/StructureDefinition/string");
        assertNotNull("string is expected to be wired.", wiredString);
        assertThat(wiredString.toString(), Matchers.containsString("String"));

        // ===== FHIRPath aliases are wired to the very same Java types ======================
        final Object wiredFhirPathString =
                getWiredImplementation(cut, "http://hl7.org/fhirpath/System.String");
        assertNotNull("FHIRPath alias System.String is expected to be wired.", wiredFhirPathString);
        assertThat(wiredFhirPathString.toString(), Matchers.equalTo(wiredString.toString()));

        // ===== ValueSets bound to an enumeration are wired to Enumeration<X> ===============
        final Object wiredAdministrativeGender = getWiredImplementation(
                cut, "http://hl7.org/fhir/ValueSet/administrative-gender");
        assertNotNull("administrative-gender is expected to be wired.", wiredAdministrativeGender);
        assertThat(wiredAdministrativeGender.toString(),
                Matchers.containsString("AdministrativeGender"));

        // ===== StructureDefinitions ========================================================
        final Object wiredBackboneElement = getWiredImplementation(
                cut, "http://hl7.org/fhir/StructureDefinition/BackboneElement");
        assertNotNull("BackboneElement is expected to be wired.", wiredBackboneElement);
        assertThat(wiredBackboneElement.toString(), Matchers.containsString("BackboneElement"));

        // ===== everything else is not wired at all =========================================
        final Object wiredResource =
                getWiredImplementation(cut, "http://hl7.org/fhir/StructureDefinition/Patient");
        assertThat(String.valueOf(wiredResource), Matchers.equalTo("Optional.empty"));

        final Object wiredUnknown =
                getWiredImplementation(cut, "http://example.org/StructureDefinition/NotMapped");
        assertThat(String.valueOf(wiredUnknown), Matchers.equalTo("Optional.empty"));
    }
}
