// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

public class FrameworkTypeLocatorR4_getBaseCastingMethod_12_SBTest {

    @Test
    public void testGetBaseCastingMethod() throws Exception {
        FrameworkTypeLocatorR4 typeLocator = newTypeLocator();

        // primitive / simple datatypes
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.BASE64_BINARY_TYPE), is(Optional.of("castToBase64Binary")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.BOOLEAN_TYPE), is(Optional.of("castToBoolean")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.CANONICAL_TYPE), is(Optional.of("castToCanonical")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.CODE_TYPE), is(Optional.of("castToCode")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.DATE_TIME_TYPE), is(Optional.of("castToDateTime")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.DATE_TYPE), is(Optional.of("castToDate")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.DECIMAL_TYPE), is(Optional.of("castToDecimal")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.DURATION), is(Optional.of("castToDuration")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.ID_TYPE), is(Optional.of("castToId")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.INSTANT_TYPE), is(Optional.of("castToInstant")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.INTEGER_TYPE), is(Optional.of("castToInteger")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.MARKDOWN_TYPE), is(Optional.of("castToMarkdown")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.OID_TYPE), is(Optional.of("castToOid")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.POSITIVE_INT_TYPE), is(Optional.of("castToPositiveInt")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.STRING_TYPE), is(Optional.of("castToString")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.TIME_TYPE), is(Optional.of("castToTime")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.UNSIGNED_INT_TYPE), is(Optional.of("castToUnsignedInt")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.URI_TYPE), is(Optional.of("castToUri")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.URL_TYPE), is(Optional.of("castToUrl")));

        // complex datatypes
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.ADDRESS), is(Optional.of("castToAddress")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.ANNOTATION), is(Optional.of("castToAnnotation")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.ATTACHMENT), is(Optional.of("castToAttachment")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.CODEABLE_CONCEPT), is(Optional.of("castToCodeableConcept")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.CODING), is(Optional.of("castToCoding")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.EXTENSION), is(Optional.of("castToExtension")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.HUMAN_NAME), is(Optional.of("castToHumanName")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.IDENTIFIER), is(Optional.of("castToIdentifier")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.META), is(Optional.of("castToMeta")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.MONEY), is(Optional.of("castToMoney")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.NARRATIVE), is(Optional.of("castToNarrative")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.PERIOD), is(Optional.of("castToPeriod")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.QUANTITY), is(Optional.of("castToQuantity")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.RANGE), is(Optional.of("castToRange")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.RATIO), is(Optional.of("castToRatio")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.REFERENCE), is(Optional.of("castToReference")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.SAMPLED_DATA), is(Optional.of("castToSampledData")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.SIGNATURE), is(Optional.of("castToSignature")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.SIMPLE_QUANTITY), is(Optional.of("castToSimpleQuantity")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.SUBSTANCE_AMOUNT), is(Optional.of("castToSubstanceAmount")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.TIMING), is(Optional.of("castToTiming")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.USAGE_CONTEXT), is(Optional.of("castToUsageContext")));

        // special cases: STRING is mapped to the xhtml casting method, XHTML_NODE to the xhtml node method
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.STRING), is(Optional.of("castToXhtmlString")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.XHTML_NODE), is(Optional.of("castToXhtml")));

        // generic framework types
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.ELEMENT_DEFINITION), is(Optional.of("castToElementDefinition")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.RESOURCE), is(Optional.of("castToResource")));
        assertThat(typeLocator.getBaseCastingMethod(FrameworkTypeLocatorR4.TYPE), is(Optional.of("castToType")));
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
