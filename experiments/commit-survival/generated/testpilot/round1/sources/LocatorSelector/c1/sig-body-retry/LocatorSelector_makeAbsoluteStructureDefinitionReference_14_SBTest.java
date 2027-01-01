package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Method;
import java.net.URI;
import java.util.Locale;
import java.util.Optional;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class LocatorSelector_makeAbsoluteStructureDefinitionReference_14_SBTest {

    private static final String TEST_REFERENCE = "StructureDefinition/test-profile";
    private static final String TEST_BASE_URL = "http://example.org/fhir";
    private static final String TEST_FHIR_VERSION = "4.0.1";

    @Test
    public void testMakeAbsoluteStructureDefinitionReference() throws Exception {
        // The selector resolves the locator that has to be used from the given context.
        // Therefore the context is mocked in a very generic way: every requested context
        // value that looks like a FHIR version delivers a supported version, every other
        // context value that looks like a base/url delivers a base url.
        //
        // Important: the decision is made on the *method name* as well as on the arguments,
        // because context accessors like getFhirVersion() are called without any argument.
        // Furthermore the delivered value has to fit the declared return type - the context
        // delivers optionals (the selector calls Optional.orElseThrow() on them), so a plain
        // String would not be accepted there.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class, new ContextAnswer());

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        URI absoluteReference = locatorSelector.makeAbsoluteStructureDefinitionReference(TEST_REFERENCE);

        // The selector must not build the reference itself, it has to hand the call over
        // to the locator it selected, which delivers a usable (non null) URI.
        assertNotNull("LocatorSelector did not delegate the reference creation to a locator.",
                absoluteReference);

        // The handed over reference must stay recognizable in the resulting absolute reference.
        assertThat(absoluteReference.toString(), Matchers.containsString("test-profile"));

        // The delegation is stable, a repeated call delivers the same result.
        assertThat(locatorSelector.makeAbsoluteStructureDefinitionReference(TEST_REFERENCE),
                Matchers.equalTo(absoluteReference));
    }

    /**
     * Generic context answer: derives the requested value from method name and arguments and
     * adapts it to the declared return type of the invoked context method.
     */
    private static final class ContextAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            String methodName = method.getName();

            if ("toString".equals(methodName)) {
                return "IContextProviderMock";
            }
            if ("hashCode".equals(methodName)) {
                return System.identityHashCode(invocation.getMock());
            }
            if ("equals".equals(methodName)) {
                Object[] arguments = invocation.getArguments();
                return arguments.length == 1 && arguments[0] == invocation.getMock();
            }

            Class<?> returnType = method.getReturnType();
            if (returnType == void.class || returnType == Void.class) {
                return null;
            }
            if (returnType.isPrimitive()) {
                return primitiveDefault(returnType);
            }

            String value = resolveValue(methodName, invocation.getArguments());
            return adaptToReturnType(returnType, value);
        }

        private String resolveValue(String methodName, Object[] arguments) {
            String key = buildKey(methodName, arguments);

            if (key.contains("version")) {
                return TEST_FHIR_VERSION;
            }
            if (key.contains("url") || key.contains("uri") || key.contains("base")
                    || key.contains("host") || key.contains("server") || key.contains("endpoint")
                    || key.contains("path") || key.contains("schema") || key.contains("port")) {
                return TEST_BASE_URL;
            }
            return null;
        }

        private String buildKey(String methodName, Object[] arguments) {
            StringBuilder builder = new StringBuilder(methodName == null ? "" : methodName);
            if (arguments != null) {
                for (Object argument : arguments) {
                    if (argument != null) {
                        builder.append(' ').append(argument);
                    }
                }
            }
            return builder.toString().toLowerCase(Locale.ROOT);
        }

        private Object adaptToReturnType(Class<?> returnType, String value) {
            if (Optional.class.isAssignableFrom(returnType)) {
                return value == null ? Optional.empty() : Optional.of(value);
            }
            if (value == null) {
                return null;
            }
            if (returnType.isInstance(value)) {
                return value;
            }
            return null;
        }

        private Object primitiveDefault(Class<?> returnType) {
            if (boolean.class.equals(returnType)) {
                return Boolean.FALSE;
            }
            if (byte.class.equals(returnType)) {
                return (byte) 0;
            }
            if (short.class.equals(returnType)) {
                return (short) 0;
            }
            if (int.class.equals(returnType)) {
                return 0;
            }
            if (long.class.equals(returnType)) {
                return 0L;
            }
            if (float.class.equals(returnType)) {
                return 0.0f;
            }
            if (double.class.equals(returnType)) {
                return 0.0d;
            }
            if (char.class.equals(returnType)) {
                return (char) 0;
            }
            return null;
        }
    }
}
