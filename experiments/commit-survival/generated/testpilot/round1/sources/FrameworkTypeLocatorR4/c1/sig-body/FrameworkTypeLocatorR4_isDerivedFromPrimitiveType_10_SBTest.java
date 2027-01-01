// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.eclipse.jdt.core.dom.TypeName;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public boolean isDerivedFromPrimitiveType(TypeName typeName)
// @Override
//     public boolean isDerivedFromPrimitiveType(TypeName typeName) {
//         logger.entry(typeName);
//         if (typeName instanceof final ClassName className) {
//             try {
//                 final Class<?> actualClass = Class.forName(className.canonicalName());
//                 return logger.exit(PrimitiveType.class.isAssignableFrom(actualClass));
//             } catch (final ClassNotFoundException e) {
//                 logger.error("Unable to resolve class {}", className.canonicalName());
//                 return logger.exit(false);
//             }
//         }
//         return logger.exit(false);
//     }
public class FrameworkTypeLocatorR4_isDerivedFromPrimitiveType_10_SBTest {

    /**
     * Canonical name of the framework primitive type which is checked when it is available
     * on the classpath.
     */
    private static final String PRIMITIVE_TYPE_CANONICAL_NAME = "org.hl7.fhir.r4.model.PrimitiveType";

    @Test
    public void testIsDerivedFromPrimitiveType() {
        final FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4();

        // 1) A TypeName which is not a ClassName (here: a parsed primitive type name) is never
        //    derived from a primitive type.
        final TypeName primitiveTypeName = TypeName.parse("int");
        assertFalse("A non ClassName TypeName must not be reported as primitive derived.",
                typeLocator.isDerivedFromPrimitiveType(primitiveTypeName));

        // 2) An arbitrary mocked TypeName (no ClassName) must also be rejected.
        final TypeName mockedTypeName = Mockito.mock(TypeName.class);
        assertFalse("A mocked, non ClassName TypeName must not be reported as primitive derived.",
                typeLocator.isDerivedFromPrimitiveType(mockedTypeName));

        // 3) A ClassName which cannot be resolved results in false (and must not throw).
        final TypeName unresolvableClassName =
                TypeName.parse("de.fhlintstone.accessors.implementations.ThisClassDoesNotExist");
        assertFalse("An unresolvable ClassName must not be reported as primitive derived.",
                typeLocator.isDerivedFromPrimitiveType(unresolvableClassName));

        // 4) A resolvable ClassName which does not derive from the framework primitive type
        //    results in false.
        final TypeName stringClassName = TypeName.parse("java.lang.String");
        assertFalse("java.lang.String must not be reported as primitive derived.",
                typeLocator.isDerivedFromPrimitiveType(stringClassName));

        // 5) A resolvable ClassName of the framework primitive type itself is derived from it.
        try {
            final Class<?> primitiveTypeClass = Class.forName(PRIMITIVE_TYPE_CANONICAL_NAME);
            final TypeName primitiveTypeClassName = TypeName.parse(primitiveTypeClass.getCanonicalName());
            assertTrue("The framework primitive type itself must be reported as primitive derived.",
                    typeLocator.isDerivedFromPrimitiveType(primitiveTypeClassName));
        } catch (final ClassNotFoundException notOnClasspath) {
            // The framework primitive type is not available on the classpath, therefore this
            // positive case cannot be verified here.
        }
    }
}
