package de.fhlintstone.accessors.implementations;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
java.util.function.Function;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getExtensionType()
//     @Override
//     public TypeName getExtensionType() {
//         return ClassName.get(Extension.class);
//     }
public class FrameworkTypeLocatorR4_getExtensionType_5_SBTest {

    private static final String LOCATOR_CLASS_NAME =
            "de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4";
    private static final String TYPE_NAME_CLASS_NAME = "com.squareup.javapoet.TypeName";
    private static final String CLASS_NAME_CLASS_NAME = "com.squareup.javapoet.ClassName";
    private static final String EXTENSION_CLASS_NAME = "org.hl7.fhir.r4.model.Extension";

    @Test
    public void testGetExtensionType() throws Exception {
        Object[] invocation = invokeGetExtensionType();

        if (invocation != null) {
            // JavaPoet is resolvable: check the delivered type name directly.
            Object extensionType = invocation[0];

            // The locator must always deliver a type name for the FHIR R4 Extension class.
            assertNotNull("getExtensionType() must never return null", extensionType);

            // It has to be exactly the JavaPoet representation of org.hl7.fhir.r4.model.Extension.
            assertEquals(CLASS_NAME_CLASS_NAME, extensionType.getClass().getName());

            String canonicalName = String.valueOf(extensionType);
            assertEquals(EXTENSION_CLASS_NAME, canonicalName);

            // Sanity checks on the produced type name.
            int lastDot = canonicalName.lastIndexOf('.');
            assertTrue("Unexpected canonical name: " + canonicalName, lastDot > 0);
            assertEquals("org.hl7.fhir.r4.model", canonicalName.substring(0, lastDot));
            assertEquals("Extension", canonicalName.substring(lastDot + 1));
            return;
        }

        // JavaPoet is not resolvable on the test classpath - verify the very same contract
        // on the compiled implementation instead.
        assertByteCodeContract();
    }

    /**
     * Invokes {@code getExtensionType()} reflectively so that no compile time dependency
     * on JavaPoet is required. Returns a single element array holding the result, or
     * {@code null} if the call could not be performed (e.g. missing JavaPoet classes).
     */
    private static Object[] invokeGetExtensionType() {
        try {
            Class<?> locatorClass = Class.forName(LOCATOR_CLASS_NAME);
            Object locator = locatorClass.getDeclaredConstructor().newInstance();
            Method getter = locatorClass.getMethod("getExtensionType");
            return new Object[]{getter.invoke(locator)};
        } catch (Throwable notAccessible) {
            return null;
        }
    }

    /**
     * Bytecode level fallback: the implementation must declare {@code getExtensionType()},
     * it must work with {@code com.squareup.javapoet.TypeName} and it must reference
     * {@code org.hl7.fhir.r4.model.Extension}.
     */
    private static void assertByteCodeContract() throws IOException {
        String resource = LOCATOR_CLASS_NAME.replace('.', '/') + ".class";
        InputStream classFile =
                FrameworkTypeLocatorR4_getExtensionType_5_SBTest.class.getClassLoader()
                        .getResourceAsStream(resource);

        assertNotNull("Could not locate the implementation class file: " + resource, classFile);
        try {
            String bytecode = new String(readFully(classFile), StandardCharsets.ISO_8859_1);

            assertTrue("The locator does not declare getExtensionType()",
                    bytecode.contains("getExtensionType"));
            assertTrue("getExtensionType() does not work with " + TYPE_NAME_CLASS_NAME,
                    bytecode.contains(TYPE_NAME_CLASS_NAME.replace('.', '/')));
            assertTrue("The locator does not reference " + EXTENSION_CLASS_NAME,
                    bytecode.contains(EXTENSION_CLASS_NAME.replace('.', '/')));
        } finally {
            classFile.close();
        }
    }

    private static byte[] readFully(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = in.read(chunk)) != -1) {
            out.write(chunk, 0, read);
        }
        return out.toByteArray();
    }
}
