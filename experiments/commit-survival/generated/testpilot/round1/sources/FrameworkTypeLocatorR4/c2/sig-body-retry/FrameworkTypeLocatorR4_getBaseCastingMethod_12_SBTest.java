// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

public class FrameworkTypeLocatorR4_getBaseCastingMethod_12_SBTest {

    @Test
    public void testGetBaseCastingMethod() throws Exception {
        FrameworkTypeLocatorR4 typeLocator = newTypeLocator();

        // primitive / simple datatypes
        assertCastingMethod(typeLocator, "BASE64_BINARY_TYPE", "castToBase64Binary");
        assertCastingMethod(typeLocator, "BOOLEAN_TYPE", "castToBoolean");
        assertCastingMethod(typeLocator, "CANONICAL_TYPE", "castToCanonical");
        assertCastingMethod(typeLocator, "CODE_TYPE", "castToCode");
        assertCastingMethod(typeLocator, "DATE_TIME_TYPE", "castToDateTime");
        assertCastingMethod(typeLocator, "DATE_TYPE", "castToDate");
        assertCastingMethod(typeLocator, "DECIMAL_TYPE", "castToDecimal");
        assertCastingMethod(typeLocator, "DURATION", "castToDuration");
        assertCastingMethod(typeLocator, "ID_TYPE", "castToId");
        assertCastingMethod(typeLocator, "INSTANT_TYPE", "castToInstant");
        assertCastingMethod(typeLocator, "INTEGER_TYPE", "castToInteger");
        assertCastingMethod(typeLocator, "MARKDOWN_TYPE", "castToMarkdown");
        assertCastingMethod(typeLocator, "OID_TYPE", "castToOid");
        assertCastingMethod(typeLocator, "POSITIVE_INT_TYPE", "castToPositiveInt");
        assertCastingMethod(typeLocator, "STRING_TYPE", "castToString");
        assertCastingMethod(typeLocator, "TIME_TYPE", "castToTime");
        assertCastingMethod(typeLocator, "UNSIGNED_INT_TYPE", "castToUnsignedInt");
        assertCastingMethod(typeLocator, "URI_TYPE", "castToUri");
        assertCastingMethod(typeLocator, "URL_TYPE", "castToUrl");

        // complex datatypes
        assertCastingMethod(typeLocator, "ADDRESS", "castToAddress");
        assertCastingMethod(typeLocator, "ANNOTATION", "castToAnnotation");
        assertCastingMethod(typeLocator, "ATTACHMENT", "castToAttachment");
        assertCastingMethod(typeLocator, "CODEABLE_CONCEPT", "castToCodeableConcept");
        assertCastingMethod(typeLocator, "CODING", "castToCoding");
        assertCastingMethod(typeLocator, "EXTENSION", "castToExtension");
        assertCastingMethod(typeLocator, "HUMAN_NAME", "castToHumanName");
        assertCastingMethod(typeLocator, "IDENTIFIER", "castToIdentifier");
        assertCastingMethod(typeLocator, "META", "castToMeta");
        assertCastingMethod(typeLocator, "MONEY", "castToMoney");
        assertCastingMethod(typeLocator, "NARRATIVE", "castToNarrative");
        assertCastingMethod(typeLocator, "PERIOD", "castToPeriod");
        assertCastingMethod(typeLocator, "QUANTITY", "castToQuantity");
        assertCastingMethod(typeLocator, "RANGE", "castToRange");
        assertCastingMethod(typeLocator, "RATIO", "castToRatio");
        assertCastingMethod(typeLocator, "REFERENCE", "castToReference");
        assertCastingMethod(typeLocator, "SAMPLED_DATA", "castToSampledData");
        assertCastingMethod(typeLocator, "SIGNATURE", "castToSignature");
        assertCastingMethod(typeLocator, "SIMPLE_QUANTITY", "castToSimpleQuantity");
        assertCastingMethod(typeLocator, "SUBSTANCE_AMOUNT", "castToSubstanceAmount");
        assertCastingMethod(typeLocator, "TIMING", "castToTiming");
        assertCastingMethod(typeLocator, "USAGE_CONTEXT", "castToUsageContext");

        // special cases: STRING is mapped to the xhtml casting method, XHTML_NODE to the xhtml node method
        assertCastingMethod(typeLocator, "STRING", "castToXhtmlString");
        assertCastingMethod(typeLocator, "XHTML_NODE", "castToXhtml");

        // generic framework types
        assertCastingMethod(typeLocator, "ELEMENT_DEFINITION", "castToElementDefinition");
        assertCastingMethod(typeLocator, "RESOURCE", "castToResource");
        assertCastingMethod(typeLocator, "TYPE", "castToType");
    }

    /**
     * Reads the (possibly private) type constant reflectively and asserts the expected casting method name.
     */
    private void assertCastingMethod(FrameworkTypeLocatorR4 typeLocator, String constantName, String expected)
            throws Exception {
        Object typeName = typeConstant(typeLocator, constantName);
        assertThat(typeLocator.getBaseCastingMethod(typeName), is(Optional.of(expected)));
    }

    /**
     * Returns the value of the given type constant without requiring it to be visible from this test class.
     */
    private static Object typeConstant(FrameworkTypeLocatorR4 typeLocator, String constantName) throws Exception {
        NoSuchFieldException lastError = null;
        for (Class<?> current = FrameworkTypeLocatorR4.class; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(constantName);
                field.setAccessible(true);
                if (Modifier.isStatic(field.getModifiers())) {
                    return field.get(null);
                }
                return field.get(typeLocator);
            } catch (NoSuchFieldException e) {
                lastError = e;
            }
        }
        fail("Unable to resolve type constant '" + constantName + "' of "
                + FrameworkTypeLocatorR4.class.getName());
        throw lastError == null ? new IllegalStateException(constantName) : lastError;
    }

    /**
     * Creates an instance of the class under test without depending on a concrete constructor signature,
     * since {@code getBaseCastingMethod(TypeName)} only evaluates the passed in type name.
     */
    private static FrameworkTypeLocatorR4 newTypeLocator() throws Exception {
        for (Constructor<?> constructor : FrameworkTypeLocatorR4.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            try {
                return (FrameworkTypeLocatorR4) constructor.newInstance(constructorArguments(constructor));
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next declared constructor
            }
        }
        fail("Unable to create an instance of " + FrameworkTypeLocatorR4.class.getName());
        return null;
    }

    private static Object[] constructorArguments(Constructor<?> constructor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = constructorArgument(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object constructorArgument(Class<?> parameterType) {
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == char.class) {
            return Character.valueOf('\0');
        }
        if (parameterType == int.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class) {
            return Float.valueOf(0F);
        }
        if (parameterType == double.class) {
            return Double.valueOf(0D);
        }
        if (parameterType == String.class) {
            return "";
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (parameterType.isEnum()) {
            return parameterType.getEnumConstants()[0];
        }
        return Mockito.mock(parameterType);
    }
}
