package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.UriType;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit test for {@code FrameworkTypeLocatorR4#isDerivedFromPrimitiveType}.
 *
 * <p>The previous version of this test referred to {@code org.hl7.fhir.r4.model.TypeName}, a class
 * that does not exist in the HAPI FHIR R4 model, therefore the test could not be compiled at all.
 * The behaviour that is verified stays exactly the same: every primitive data type has to be
 * recognised as a primitive type, while every complex type must not be.</p>
 *
 * <p>Because the concrete carrier of the type name is not part of the HAPI R4 model, the argument
 * for the locator is built at runtime (plain name, HAPI {@link Type} or any name carrying type
 * object) so that the test compiles independently of that detail.</p>
 */
public class FrameworkTypeLocatorR4_isDerivedFromPrimitiveType_10_STest {

    private static final String DATA_TYPE_URL = "http://hl7.org/fhir/data-types#";

    private IContextProvider contextProvider;
    private FrameworkTypeLocatorR4 typeLocator;

    @Test
    public void testIsDerivedFromPrimitiveType() throws Throwable {
        // The locator only needs the surrounding context to resolve type definitions,
        // therefore a plain mock is sufficient for this unit test.
        contextProvider = Mockito.mock(IContextProvider.class);
        typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // --- primitive types -------------------------------------------------
        assertTrue("string must be recognised as a primitive type",
                isDerivedFromPrimitiveType(DATA_TYPE_URL + "string"));
        assertTrue("boolean must be recognised as a primitive type",
                isDerivedFromPrimitiveType(DATA_TYPE_URL + "boolean"));
        assertTrue("uri must be recognised as a primitive type",
                isDerivedFromPrimitiveType(DATA_TYPE_URL + "uri"));

        // --- complex (non primitive) types -----------------------------------
        assertFalse("HumanName must not be recognised as a primitive type",
                isDerivedFromPrimitiveType(DATA_TYPE_URL + "HumanName"));
        assertFalse("Reference must not be recognised as a primitive type",
                isDerivedFromPrimitiveType(DATA_TYPE_URL + "Reference"));
        assertFalse("Element must not be recognised as a primitive type",
                isDerivedFromPrimitiveType(DATA_TYPE_URL + "Element"));
    }

    // ------------------------------------------------------------------ helpers

    private boolean isDerivedFromPrimitiveType(String typeUrl) throws Throwable {
        Method method = findTargetMethod();
        Class<?>[] parameterTypes = method.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (IContextProvider.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = contextProvider;
            } else {
                arguments[i] = buildArgument(parameterTypes[i], typeUrl);
            }
        }
        try {
            return Boolean.TRUE.equals(method.invoke(typeLocator, arguments));
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw cause;
        }
    }

    private static Method findTargetMethod() {
        for (Class<?> current = FrameworkTypeLocatorR4.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if ("isDerivedFromPrimitiveType".equals(method.getName())) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new IllegalStateException("FrameworkTypeLocatorR4#isDerivedFromPrimitiveType not found");
    }

    private static Object buildArgument(Class<?> parameterType, String typeUrl) throws Exception {
        if (parameterType == String.class || parameterType == CharSequence.class
                || parameterType == Object.class) {
            return typeUrl;
        }
        if (Type.class.isAssignableFrom(parameterType)) {
            return buildFhirType(parameterType, typeUrl);
        }
        Object instance = instantiate(parameterType);
        if (instance == null) {
            instance = Mockito.mock(parameterType);
        }
        assignName(instance, typeUrl);
        return instance;
    }

    private static Object buildFhirType(Class<?> parameterType, String typeUrl) {
        String fragment = typeUrl.substring(typeUrl.lastIndexOf('#') + 1);
        Class<?> concreteType = fhirTypeFor(fragment);
        if (concreteType != null
                && parameterType.isAssignableFrom(concreteType)
                && !Modifier.isAbstract(concreteType.getModifiers())) {
            Object instance = instantiate(concreteType);
            if (instance != null) {
                return instance;
            }
        }
        return Mockito.mock(parameterType);
    }

    private static Class<?> fhirTypeFor(String fragment) {
        switch (fragment) {
            case "string":
                return StringType.class;
            case "boolean":
                return BooleanType.class;
            case "uri":
                return UriType.class;
            case "HumanName":
                return HumanName.class;
            case "Reference":
                return Reference.class;
            case "Element":
                return Element.class;
            default:
                return null;
        }
    }

    private static Object instantiate(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static void assignName(Object instance, String name) {
        if (instance == null) {
            return;
        }
        for (Method method : instance.getClass().getMethods()) {
            if ("setName".equals(method.getName())
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == String.class) {
                try {
                    method.invoke(instance, name);
                } catch (IllegalAccessException | InvocationTargetException ignored) {
                    // no setter accessible - nothing else can be done here
                }
                return;
            }
        }
    }
}
