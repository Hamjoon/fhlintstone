// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.StructureDefinitionIntrospector;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

public class StructureDefinitionIntrospector_getClassAnnotation_3_SBTest {

    private static final String STRUCTURE_DEFINITION_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    @Test
    public void testGetClassAnnotation() throws Exception {
        // given a framework type locator that resolves the structure definition's URL to
        // the framework's BackboneElement type
        final IFrameworkTypeLocator frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        final Class<?> backboneElementType = BackboneElement.class;
        Mockito.doReturn(backboneElementType).when(frameworkTypeLocator).getBackboneElementType();
        Mockito.doReturn(Optional.of(backboneElementType)).when(frameworkTypeLocator).determineType(Mockito.any());

        final StructureDefinitionIntrospector introspector = newIntrospector(frameworkTypeLocator);
        final IStructureDefinitionAccessor structureDefinition = newStructureDefinition(STRUCTURE_DEFINITION_URL);

        // when
        final Optional<ClassAnnotation> classAnnotation = introspector.getClassAnnotation(structureDefinition);

        // then a class annotation is determined for the structure definition and, because the
        // traced back framework type is the BackboneElement type, it is the block annotation
        assertThat(classAnnotation, Matchers.equalTo(Optional.of(ClassAnnotation.BLOCK)));
    }

    /**
     * Stand-in for the framework type that corresponds to FHIR's {@code BackboneElement}.
     */
    private static class BackboneElement {
    }

    /**
     * Creates the introspector under test. All collaborators required by its constructor are
     * mocked; afterwards the framework type locator is replaced by the one provided by the
     * test so that its behaviour can be controlled.
     */
    private static StructureDefinitionIntrospector newIntrospector(final IFrameworkTypeLocator frameworkTypeLocator)
            throws Exception {
        Exception lastFailure = null;
        for (final Constructor<?> constructor : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            try {
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
                final StructureDefinitionIntrospector introspector =
                        (StructureDefinitionIntrospector) constructor.newInstance(arguments);
                setFrameworkTypeLocator(introspector, frameworkTypeLocator);
                return introspector;
            } catch (final Exception e) {
                lastFailure = e;
            }
        }
        throw new IllegalStateException("Unable to instantiate " + StructureDefinitionIntrospector.class.getName(),
                lastFailure);
    }

    private static void setFrameworkTypeLocator(final StructureDefinitionIntrospector introspector,
            final IFrameworkTypeLocator frameworkTypeLocator) throws Exception {
        for (Class<?> type = introspector.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                final Field field = type.getDeclaredField("frameworkTypeLocator");
                field.setAccessible(true);
                field.set(introspector, frameworkTypeLocator);
                return;
            } catch (final NoSuchFieldException e) {
                // continue with the next class of the hierarchy
            }
        }
    }

    /**
     * Creates a structure definition accessor that reports the given URL. Enumerated
     * properties default to a meaningful constant instead of {@code null} so that the
     * introspector can classify the structure definition.
     */
    private static IStructureDefinitionAccessor newStructureDefinition(final String url) {
        final IStructureDefinitionAccessor structureDefinition = Mockito.mock(IStructureDefinitionAccessor.class,
                invocation -> {
                    final Class<?> returnType = invocation.getMethod().getReturnType();
                    if (returnType.isEnum()) {
                        return complexExtensionTypeOf(returnType);
                    }
                    if (returnType == String.class) {
                        return "";
                    }
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                });
        Mockito.doReturn(Optional.of(url)).when(structureDefinition).getUrl();
        return structureDefinition;
    }

    private static Object complexExtensionTypeOf(final Class<?> enumType) {
        final Object[] constants = enumType.getEnumConstants();
        if (constants == null || constants.length == 0) {
            return null;
        }
        for (final Object constant : constants) {
            if ("COMPLEX".equals(((Enum<?>) constant).name())) {
                return constant;
            }
        }
        return constants[0];
    }

}
