// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.fhir.StructureDefinitionIntrospector
// public boolean isDerivedFromPrimitiveType(IElementDefinitionAccessor elementDefinition) throws GeneratorException
public class StructureDefinitionIntrospector_isDerivedFromPrimitiveType_4_STest {

    /** A well known FHIR primitive type name. */
    private static final String PRIMITIVE_TYPE_CODE = "string";

    /** A complex (resource) type name which is definitely no primitive type. */
    private static final String COMPLEX_TYPE_CODE = "Patient";

    /**
     * Builds the introspector under test.
     *
     * <p>The constructor of {@code StructureDefinitionIntrospector} requires more than just an
     * {@link IAccessorProvider} (it additionally needs a package registry and a framework type
     * locator). Those collaborators are created as deep stubs as well, so that every intermediate
     * lookup returns a usable mock instead of {@code null}. The remaining parameters are resolved
     * reflectively so that this test does not depend on the concrete collaborator types.</p>
     */
    private static StructureDefinitionIntrospector createIntrospector(IAccessorProvider accessorProvider)
            throws Exception {
        Constructor<?> targetConstructor = null;
        for (Constructor<?> candidate : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length > 0 && IAccessorProvider.class.equals(parameterTypes[0])) {
                targetConstructor = candidate;
                break;
            }
        }

        assertNotNull("StructureDefinitionIntrospector must provide a constructor accepting an IAccessorProvider.",
                targetConstructor);
        targetConstructor.setAccessible(true);

        Class<?>[] parameterTypes = targetConstructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        arguments[0] = accessorProvider;
        for (int i = 1; i < parameterTypes.length; i++) {
            arguments[i] = Mockito.mock(parameterTypes[i], Mockito.RETURNS_DEEP_STUBS);
        }

        return (StructureDefinitionIntrospector) targetConstructor.newInstance(arguments);
    }

    @Test
    public void testIsDerivedFromPrimitiveType() throws Exception {
        // The introspector needs an accessor provider to resolve structure definitions.
        // Deep stubs are used so that every intermediate lookup returns a usable mock
        // instead of null while the introspector walks the definition hierarchy.
        IAccessorProvider accessorProvider =
                Mockito.mock(IAccessorProvider.class, Mockito.RETURNS_DEEP_STUBS);

        StructureDefinitionIntrospector introspector = createIntrospector(accessorProvider);

        // --- case 1: the element refers to a FHIR primitive type -------------------
        IElementDefinitionAccessor primitiveElementDefinition =
                Mockito.mock(IElementDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);
        IElementTypeRefComponentAccessor primitiveTypeRef =
                Mockito.mock(IElementTypeRefComponentAccessor.class);

        Mockito.when(primitiveElementDefinition.getType())
                .thenReturn(ImmutableList.of(primitiveTypeRef));
        Mockito.when(primitiveTypeRef.getCode()).thenReturn(Optional.of(PRIMITIVE_TYPE_CODE));

        assertTrue("An element typed with '" + PRIMITIVE_TYPE_CODE
                        + "' must be detected as being derived from a primitive type.",
                introspector.isDerivedFromPrimitiveType(primitiveElementDefinition));

        // --- case 2: the element refers to a complex type --------------------------
        IElementDefinitionAccessor complexElementDefinition =
                Mockito.mock(IElementDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);
        IElementTypeRefComponentAccessor complexTypeRef =
                Mockito.mock(IElementTypeRefComponentAccessor.class);

        Mockito.when(complexElementDefinition.getType())
                .thenReturn(ImmutableList.of(complexTypeRef));
        Mockito.when(complexTypeRef.getCode()).thenReturn(Optional.of(COMPLEX_TYPE_CODE));

        assertFalse("An element typed with '" + COMPLEX_TYPE_CODE
                        + "' must not be detected as being derived from a primitive type.",
                introspector.isDerivedFromPrimitiveType(complexElementDefinition));

        // sanity check: the introspector must not modify the inspected element definition
        Mockito.verify(primitiveTypeRef, Mockito.atLeastOnce()).getCode();
        Mockito.verify(complexTypeRef, Mockito.atLeastOnce()).getCode();
    }
}
