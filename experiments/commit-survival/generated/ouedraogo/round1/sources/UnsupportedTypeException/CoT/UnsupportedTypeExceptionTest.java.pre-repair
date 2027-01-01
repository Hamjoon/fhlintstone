package de.fhlintstone.accessors;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.io.Serializable;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link UnsupportedTypeException}.
 *
 * <p>The only constructor of the class under test is private, therefore every instance is
 * created through the public factory methods {@code forObjectType(Object)} and
 * {@code forStringConversion(Object)}.
 */
public class UnsupportedTypeExceptionTest {

    private static final String EXCEPTION_CLASS_NAME = "de.fhlintstone.accessors.UnsupportedTypeException";

    private static final String NO_ACCESSOR_PREFIX = "No accessor type for class ";
    private static final String NO_ACCESSOR_SUFFIX = " available";

    private static final String CONVERSION_PREFIX = "An instance of class ";
    private static final String CONVERSION_SUFFIX = " cannot be converted to a string representation";

    /** Private static nested class - used to verify fully qualified canonical names. */
    private static final class Payload {
        // intentionally empty
    }

    /** Enum constant - handled like any other object reference. */
    private enum Flavor {
        VANILLA
    }

    // -----------------------------------------------------------------------------------------
    // Basic functionality: forObjectType(Object)
    // -----------------------------------------------------------------------------------------

    @Test
    public void forObjectTypeReturnsNonNullUnsupportedTypeException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Object());

        assertNotNull("forObjectType() must never return null", exception);
        assertEquals(UnsupportedTypeException.class, exception.getClass());
    }

    @Test
    public void forObjectTypeBuildsExpectedMessageForString() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType("some value");

        assertEquals("No accessor type for class java.lang.String available", exception.getMessage());
    }

    @Test
    public void forObjectTypeBuildsExpectedMessageForObject() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Object());

        assertEquals("No accessor type for class java.lang.Object available", exception.getMessage());
    }

    // -----------------------------------------------------------------------------------------
    // Basic functionality: forStringConversion(Object)
    // -----------------------------------------------------------------------------------------

    @Test
    public void forStringConversionReturnsNonNullUnsupportedTypeException() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new Object());

        assertNotNull("forStringConversion() must never return null", exception);
        assertEquals(UnsupportedTypeException.class, exception.getClass());
    }

    @Test
    public void forStringConversionBuildsExpectedMessageForString() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion("some value");

        assertEquals(
                "An instance of class java.lang.String cannot be converted to a string representation",
                exception.getMessage());
    }

    @Test
    public void forStringConversionBuildsExpectedMessageForObject() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new Object());

        assertEquals(
                "An instance of class java.lang.Object cannot be converted to a string representation",
                exception.getMessage());
    }

    // -----------------------------------------------------------------------------------------
    // Unchecked exception contract / usage
    // -----------------------------------------------------------------------------------------

    @Test
    public void bothFactoriesProduceUncheckedRuntimeExceptions() {
        assertTrue(UnsupportedTypeException.forObjectType(new Object()) instanceof RuntimeException);
        assertTrue(UnsupportedTypeException.forStringConversion(new Object()) instanceof RuntimeException);
        assertTrue(RuntimeException.class.isAssignableFrom(UnsupportedTypeException.class));
    }

    @Test
    public void exceptionCanBeThrownAndCaughtWithoutDeclaringIt() {
        try {
            throwUnsupportedObjectType();
            fail("UnsupportedTypeException should have been thrown");
        } catch (RuntimeException caught) {
            assertTrue(caught instanceof UnsupportedTypeException);
            assertEquals("No accessor type for class java.lang.Integer available", caught.getMessage());
        }
    }

    @Test
    public void exceptionCanBeThrownFromForStringConversion() {
        try {
            throw UnsupportedTypeException.forStringConversion(new Date());
            fail("UnsupportedTypeException should have been thrown");
        } catch (UnsupportedTypeException caught) {
            assertEquals(
                    "An instance of class java.util.Date cannot be converted to a string representation",
                    caught.getMessage());
        }
    }

    @Test
    public void exceptionCanBeUsedAsCauseOfAnotherThrowable() {
        UnsupportedTypeException cause = UnsupportedTypeException.forStringConversion(new Date());
        RuntimeException wrapper = new RuntimeException("wrapper message", cause);

        assertSame(cause, wrapper.getCause());
        assertEquals("wrapper message", wrapper.getMessage());
    }

    // -----------------------------------------------------------------------------------------
    // Throwable contract (message / cause / suppressed / stack trace / printing)
    // -----------------------------------------------------------------------------------------

    @Test
    public void exceptionHasNoCauseAndNoSuppressedExceptionsByDefault() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Date());

        assertNull(exception.getCause());
        assertArrayEquals(new Throwable[0], exception.getSuppressed());
    }

    @Test
    public void suppressedExceptionsCanBeAttachedWithoutChangingMessage() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Date());
        IllegalStateException suppressed = new IllegalStateException("secondary failure");

        exception.addSuppressed(suppressed);

        assertArrayEquals(new Throwable[] {suppressed}, exception.getSuppressed());
        assertEquals("No accessor type for class java.util.Date available", exception.getMessage());
    }

    @Test
    public void exceptionRecordsNonEmptyStackTrace() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Date());
        StackTraceElement[] trace = exception.getStackTrace();

        assertNotNull(trace);
        assertTrue("stack trace must not be empty", trace.length > 0);
        for (StackTraceElement element : trace) {
            assertNotNull("every stack trace frame must carry a class name", element.getClassName());
        }
    }

    @Test
    public void toStringContainsFullyQualifiedClassNameAndMessage() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(new Date());

        String printed = exception.toString();
        assertTrue("toString() must start with the class name but was: " + printed,
                printed.startsWith(EXCEPTION_CLASS_NAME));
        assertTrue("toString() must contain the message", printed.contains(exception.getMessage()));
    }

    @Test
    public void printStackTraceWritesClassNameAndMessage() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Date());

        StringWriter buffer = new StringWriter();
        exception.printStackTrace(new PrintWriter(buffer));
        buffer.flush();

        String output = buffer.toString();
        assertTrue("output must contain the class name but was: " + output,
                output.contains(EXCEPTION_CLASS_NAME));
        assertTrue("output must contain the message but was: " + output,
                output.contains("No accessor type for class java.util.Date available"));
    }

    @Test
    public void exceptionSurvivesSerializationRoundTrip() throws Exception {
        UnsupportedTypeException original = UnsupportedTypeException.forObjectType(new Date());
        assertTrue("UnsupportedTypeException must be serializable", original instanceof Serializable);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ObjectOutputStream out = new ObjectOutputStream(bytes);
        out.writeObject(original);
        out.flush();
        out.close();

        ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()));
        UnsupportedTypeException restored = (UnsupportedTypeException) in.readObject();
        in.close();

        assertEquals(original.getMessage(), restored.getMessage());
    }

    // -----------------------------------------------------------------------------------------
    // Factory semantics: freshness, independence, statelessness
    // -----------------------------------------------------------------------------------------

    @Test
    public void factoryMethodsCreateFreshInstancesOnEveryInvocation() {
        Object subject = new Date();

        UnsupportedTypeException first = UnsupportedTypeException.forObjectType(subject);
        UnsupportedTypeException second = UnsupportedTypeException.forObjectType(subject);

        assertNotSame("each call must return a new instance", first, second);
        assertEquals("equal inputs must lead to equal messages", first.getMessage(), second.getMessage());
    }

    @Test
    public void bothFactoriesProduceDistinctMessagesForTheSameObject() {
        Object subject = new Date();

        UnsupportedTypeException objectTypeException = UnsupportedTypeException.forObjectType(subject);
        UnsupportedTypeException conversionException = UnsupportedTypeException.forStringConversion(subject);

        assertNotSame(objectTypeException, conversionException);
        assertFalse(objectTypeException.getMessage().equals(conversionException.getMessage()));
        assertTrue(objectTypeException.getMessage().startsWith(NO_ACCESSOR_PREFIX));
        assertTrue(conversionException.getMessage().startsWith(CONVERSION_PREFIX));
    }

    @Test
    public void messageDoesNotLeakTheObjectsOwnStringValue() {
        String uniqueMarker = "unique-marker-value-4711";

        String objectTypeMessage = UnsupportedTypeException.forObjectType(uniqueMarker).getMessage();
        String conversionMessage = UnsupportedTypeException.forStringConversion(uniqueMarker).getMessage();

        assertFalse("message must not contain the object value", objectTypeMessage.contains(uniqueMarker));
        assertFalse("message must not contain the object value", conversionMessage.contains(uniqueMarker));
    }

    @Test
    public void messagesAreAlwaysPopulatedAndFullyFormatted() {
        Object[] subjects = new Object[] {
                new Object(), "text", Integer.valueOf(1), Boolean.FALSE, new Date(), new String[0]
        };

        for (Object subject : subjects) {
            String objectTypeMessage = UnsupportedTypeException.forObjectType(subject).getMessage();
            String conversionMessage = UnsupportedTypeException.forStringConversion(subject).getMessage();

            assertNotNull(objectTypeMessage);
            assertNotNull(conversionMessage);
            assertFalse(objectTypeMessage.isEmpty());
            assertFalse(conversionMessage.isEmpty());

            assertTrue(objectTypeMessage.startsWith(NO_ACCESSOR_PREFIX));
            assertTrue(objectTypeMessage.endsWith(NO_ACCESSOR_SUFFIX));
            assertTrue(conversionMessage.startsWith(CONVERSION_PREFIX));
            assertTrue(conversionMessage.endsWith(CONVERSION_SUFFIX));

            assertFalse("placeholder must be substituted", objectTypeMessage.contains("%s"));
            assertFalse("placeholder must be substituted", conversionMessage.contains("%s"));
        }
    }

    // -----------------------------------------------------------------------------------------
    // Edge cases: type representations used in the message
    // -----------------------------------------------------------------------------------------

    @Test
    public void forObjectTypeReportsQualifiedNameOfNestedClass() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new Payload());

        assertEquals(
                "No accessor type for class "
                        + "de.fhlintstone.accessors.UnsupportedTypeExceptionTest$Payload available",
                exception.getMessage());
    }

    @Test
    public void forStringConversionReportsQualifiedNameOfEnumConstant() {
        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(Flavor.VANILLA);

        assertEquals(
                "An instance of class "
                        + "de.fhlintstone.accessors.UnsupportedTypeExceptionTest$Flavor cannot be converted "
                        + "to a string representation",
                exception.getMessage());
    }

    @Test
    public void forObjectTypeHandlesObjectArrayType() {
        UnsupportedTypeException exception = UnsupportedTypeException.forObjectType(new String[] {"a", "b"});

        assertEquals("No accessor type for class java.lang.String[] available", exception.getMessage());
    }

    @Test
    public void forStringConversionReportsRuntimeTypeInsteadOfDeclaredGenericType() {
        List<String> declared = new ArrayList<String>();

        UnsupportedTypeException exception = UnsupportedTypeException.forStringConversion(declared);

        assertEquals(
                "An instance of class java.util.ArrayList cannot be converted to a string representation",
                exception.getMessage());
    }

    @Test
    public void boxedPrimitivesAreReportedAsWrapperClasses() {
        assertEquals("No accessor type for class java.lang.Integer available",
                UnsupportedTypeException.forObjectType(Integer.valueOf(7)).getMessage());
        assertEquals("No accessor type for class java.lang.Boolean available",
                UnsupportedTypeException.forObjectType(Boolean.TRUE).getMessage());
        assertEquals("No accessor type for class java.lang.Character available",
                UnsupportedTypeException.forObjectType('x').getMessage());

        assertEquals("An instance of class java.lang.Integer cannot be converted to a string representation",
                UnsupportedTypeException.forStringConversion(Integer.valueOf(7)).getMessage());
    }

    @Test
    public void exceptionInstanceIsHandledLikeAnyOtherObject() {
        UnsupportedTypeException inner = UnsupportedTypeException.forObjectType(new Object());
        UnsupportedTypeException outer = UnsupportedTypeException.forObjectType(inner);

        assertEquals("No accessor type for class " + EXCEPTION_CLASS_NAME + " available", outer.getMessage());
        assertNotSame(inner, outer);
    }

    // -----------------------------------------------------------------------------------------
    // Edge cases: null / unnamed types
    // -----------------------------------------------------------------------------------------

    @Test
    public void forObjectTypeRejectsNullObjectWithNullPointerException() {
        try {
            UnsupportedTypeException.forObjectType(null);
            fail("expected NullPointerException for a null object");
        } catch (NullPointerException expected) {
            // documented behaviour: the factory dereferences the object without a null check
        }
    }

    @Test
    public void forStringConversionRejectsNullObjectWithNullPointerException() {
        try {
            UnsupportedTypeException.forStringConversion(null);
            fail("expected NullPointerException for a null object");
        } catch (NullPointerException expected) {
            // documented behaviour: the factory dereferences the object without a null check
        }
    }

    @Test
    public void anonymousClassesAreReportedAsNull() {
        Object anonymous = new Object() {
        };
        assertNull("anonymous classes have no canonical name", anonymous.getClass().getCanonicalName());

        assertEquals("No accessor type for class null available",
                UnsupportedTypeException.forObjectType(anonymous).getMessage());
        assertEquals("An instance of class null cannot be converted to a string representation",
                UnsupportedTypeException.forStringConversion(anonymous).getMessage());
    }

    @Test
    public void localClassesAreReportedAsNull() {
        final class LocalPayload {
        }
        LocalPayload local = new LocalPayload();
        assertNull("local classes have no canonical name", local.getClass().getCanonicalName());

        assertEquals("No accessor type for class null available",
                UnsupportedTypeException.forObjectType(local).getMessage());
        assertEquals("An instance of class null cannot be converted to a string representation",
                UnsupportedTypeException.forStringConversion(local).getMessage());
    }

    @Test
    public void primitiveArraysHaveNoCanonicalNameAndAreReportedAsNull() {
        assertNull(new int[0].getClass().getCanonicalName());

        assertEquals("No accessor type for class null available",
                UnsupportedTypeException.forObjectType(new int[0]).getMessage());
        assertEquals("An instance of class null cannot be converted to a string representation",
                UnsupportedTypeException.forStringConversion(new double[0][0]).getMessage());
    }

    // -----------------------------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------------------------

    private static void throwUnsupportedObjectType() {
        throw UnsupportedTypeException.forObjectType(Integer.valueOf(42));
    }
}
