// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import static org.hamcrest.Matchers.hasItems;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

/**
 * Tests {@link DependencyResourceVisitorR4#visitElementDefinitionType(
 * org.hl7.fhir.r4.model.ElementDefinition, IDependencyCollector, String)}.
 *
 * The concrete FHIR model types are resolved reflectively (the visitor's parameter type and the
 * element type of {@code ElementDefinition#getType()}) so that this test stays independent of the
 * concrete model implementation that the visitor is bound to. Everything that is handed over to
 * the {@link IDependencyCollector} is inspected afterwards, so no knowledge about the signature of
 * the collector is required either.
 */
public class DependencyResourceVisitorR4_visitElementDefinitionType_3_SBTest {

    private static final String LOCATION = "Patient.name.type";

    private static final String REFERENCE = "Reference";
    private static final String STRING = "string";
    private static final String PROFILE = "http://example.org/StructureDefinition/PatientReference";
    private static final String TARGET_PROFILE_PATIENT = "http://hl7.org/fhir/StructureDefinition/Patient";
    private static final String TARGET_PROFILE_OBSERVATION = "http://example.org/StructureDefinition/ObservationReference";

    @Test
    public void testVisitElementDefinitionType() throws Throwable {
        // given
        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);
        final DependencyResourceVisitorR4 visitor = newVisitor();

        final Method visitElementDefinitionType = findVisitElementDefinitionType();
        final Class<?> elementDefinitionClass = visitElementDefinitionType.getParameterTypes()[0];
        final Object elementDefinition = Mockito.mock(elementDefinitionClass);

        final Method getType = elementDefinitionClass.getMethod("getType");
        final Class<?> typeComponentClass = listElementType(getType.getGenericReturnType());
        assertNotNull("ElementDefinition#getType() is expected to return a List of type components", typeComponentClass);

        // type[0]: a Reference with one profile and two target profiles
        final Object referenceType = newTypeComponent(typeComponentClass, REFERENCE,
                Collections.singletonList(PROFILE),
                Arrays.asList(TARGET_PROFILE_PATIENT, TARGET_PROFILE_OBSERVATION));
        // type[1]: a plain "string" type without profile and target profile
        final Object stringType = newTypeComponent(typeComponentClass, STRING,
                Collections.emptyList(), Collections.emptyList());

        Mockito.when(getType.invoke(elementDefinition)).thenReturn(Arrays.asList(referenceType, stringType));

        // when
        try {
            visitElementDefinitionType.invoke(visitor, elementDefinition, collector, LOCATION);
        } catch (final InvocationTargetException e) {
            throw e.getCause();
        }

        // then: every type.code, type.profile and type.targetProfile has been collected
        final Set<String> collectedValues = new LinkedHashSet<>();
        final Set<String> collectedOrigins = new LinkedHashSet<>();
        for (final Invocation invocation : Mockito.mockingDetails(collector).getInvocations()) {
            for (final Object argument : invocation.getArguments()) {
                harvest(argument, collectedValues, collectedOrigins);
            }
        }

        // the profiles and target profiles are handed over verbatim
        assertThat(collectedValues, hasItems(PROFILE, TARGET_PROFILE_PATIENT, TARGET_PROFILE_OBSERVATION));

        // the type codes are handed over as well - depending on the implementation they may either be
        // kept as the raw code ("Reference", "string") or be resolved into their canonical form
        // ("http://hl7.org/fhir/StructureDefinition/Reference"), therefore only their presence in one
        // of these forms is verified.
        assertTrue("expected the type code '" + REFERENCE + "' (or its canonical form) to be collected, but was: "
                        + collectedValues,
                containsIgnoringCase(collectedValues, REFERENCE));
        assertTrue("expected the type code '" + STRING + "' (or its canonical form) to be collected, but was: "
                        + collectedValues,
                containsIgnoringCase(collectedValues, STRING));

        assertThat(collectedOrigins, hasItems(IDependency.Origin.TYPE_CODE.name(),
                IDependency.Origin.TYPE_PROFILE.name(), IDependency.Origin.TYPE_TARGET_PROFILE.name()));
    }

    private static boolean containsIgnoringCase(final Set<String> values, final String expected) {
        final String needle = expected.toLowerCase();
        for (final String value : values) {
            if (value != null && value.toLowerCase().contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static DependencyResourceVisitorR4 newVisitor() throws Exception {
        try {
            return DependencyResourceVisitorR4.class.getDeclaredConstructor().newInstance();
        } catch (final NoSuchMethodException noDefaultConstructor) {
            for (final Constructor<?> constructor : DependencyResourceVisitorR4.class.getDeclaredConstructors()) {
                constructor.setAccessible(true);
                try {
                    return (DependencyResourceVisitorR4) constructor
                            .newInstance(new Object[constructor.getParameterCount()]);
                } catch (final Exception ignored) {
                    // try the next candidate constructor
                }
            }
            throw new AssertionError("Unable to instantiate " + DependencyResourceVisitorR4.class.getName(),
                    noDefaultConstructor);
        }
    }

    private static Method findVisitElementDefinitionType() {
        for (final Method method : DependencyResourceVisitorR4.class.getMethods()) {
            final Class<?>[] parameters = method.getParameterTypes();
            if ("visitElementDefinitionType".equals(method.getName()) && parameters.length == 3
                    && parameters[1] == IDependencyCollector.class && parameters[2] == String.class) {
                return method;
            }
        }
        throw new AssertionError("visitElementDefinitionType(ElementDefinition, IDependencyCollector, String) "
                + "not found on " + DependencyResourceVisitorR4.class.getName());
    }

    private static Object newTypeComponent(final Class<?> typeComponentClass, final String code,
            final List<String> profiles, final List<String> targetProfiles) throws Exception {
        final Object typeComponent = Mockito.mock(typeComponentClass);

        final Method getCode = typeComponentClass.getMethod("getCode");
        final Method getProfile = typeComponentClass.getMethod("getProfile");
        final Method getTargetProfile = typeComponentClass.getMethod("getTargetProfile");

        stub(typeComponentClass.getMethod("hasCode"), typeComponent, Boolean.TRUE);
        stub(getCode, typeComponent, wrapper(getCode.getReturnType(), code));
        stub(getProfile, typeComponent, values(getProfile, profiles));
        stub(getTargetProfile, typeComponent, values(getTargetProfile, targetProfiles));

        return typeComponent;
    }

    private static void stub(final Method method, final Object mock, final Object value) throws Exception {
        Mockito.when(method.invoke(mock)).thenReturn(value);
    }

    private static List<Object> values(final Method getter, final List<String> values) throws Exception {
        final Class<?> elementType = listElementType(getter.getGenericReturnType());
        final List<Object> result = new ArrayList<>();
        for (final String value : values) {
            result.add(elementType == null || elementType == String.class || elementType == CharSequence.class
                    ? value
                    : wrapper(elementType, value));
        }
        return result;
    }

    private static Object wrapper(final Class<?> type, final String value) throws Exception {
        if (type == String.class || type == CharSequence.class || type == Object.class || type.isPrimitive()) {
            return value;
        }
        final Object instance = Mockito.mock(type);
        try {
            stub(type.getMethod("getValue"), instance, value);
        } catch (final NoSuchMethodException ignored) {
            // the wrapper type does not expose its value via getValue()
        }
        return instance;
    }

    private static Class<?> listElementType(final Type type) {
        if (type instanceof ParameterizedType) {
            final Type[] typeArguments = ((ParameterizedType) type).getActualTypeArguments();
            if (typeArguments.length == 1 && typeArguments[0] instanceof Class) {
                return (Class<?>) typeArguments[0];
            }
        }
        return null;
    }

    private static void harvest(final Object value, final Set<String> values, final Set<String> origins) {
        if (value == null) {
            return;
        }
        values.add(String.valueOf(value));
        addValue(value, values, origins);

        for (final Method method : value.getClass().getMethods()) {
            if (method.getDeclaringClass() == Object.class || method.getParameterCount() != 0
                    || Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            try {
                addValue(method.invoke(value), values, origins);
            } catch (final ReflectiveOperationException | RuntimeException ignored) {
                // ignore accessors which cannot be called
            }
        }

        for (Class<?> type = value.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    addValue(field.get(value), values, origins);
                } catch (final ReflectiveOperationException | RuntimeException ignored) {
                    // ignore fields which cannot be read
                }
            }
        }
    }

    private static void addValue(final Object value, final Set<String> values, final Set<String> origins) {
        if (value instanceof String) {
            values.add((String) value);
        } else if (value instanceof Enum) {
            origins.add(((Enum<?>) value).name());
        }
    }
}
