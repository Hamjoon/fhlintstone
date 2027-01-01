package de.fhlintstone.accessors;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// Add other imports if necessary
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class UnsupportedTypeException_forStringConversion_Test {

    /**
     * The exception produced by the factory method under test.
     */
    private static UnsupportedTypeException exceptionUnderTest;

    /**
     * Argument handed over to the factory method.
     */
    private Object sampleObject;

    /**
     * Mock used as an alternative argument (only its runtime type is used).
     */
    @Mock
    private Object mockedObject;

    /**
     * Prefix of the formatted message produced by the factory method.
     */
    private static final String MESSAGE_PREFIX = "An instance of class ";

    /**
     * Suffix of the formatted message produced by the factory method.
     */
    private static final String MESSAGE_SUFFIX = "cannot be converted to a string representation";

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a simple, non-null argument
        sampleObject = new Object();
        // WHEN: the focal method is invoked
        exceptionUnderTest = UnsupportedTypeException.forStringConversion(sampleObject);
    }

    @AfterEach
    void teardownAfterEach() {
        exceptionUnderTest = null;
        sampleObject = null;
    }

    /**
     * Supplies well-known JDK instances together with the class whose canonical name is expected
     * inside the resulting message.
     */
    static Stream<Arguments> wellKnownJdkClassArguments() {
        return // A java.lang.String instance -> canonical name "java.lang.String"
        Stream.// A java.lang.String instance -> canonical name "java.lang.String"
        of(// A boxed primitive wrapper -> canonical name "java.lang.Integer"
        Arguments.of("test", String.class), // A plain java.lang.Object instance -> canonical name "java.lang.Object"
        Arguments.of(Integer.valueOf(42), Integer.class), Arguments.of(new Object(), Object.class));
    }

    /**
     * Builds the message that the focal method is expected to produce for the given type.
     *
     * @param type the class whose canonical name is embedded into the message
     * @return the expected, fully formatted message
     */
    private static String expectedMessageFor(Class<?> type) {
        return MESSAGE_PREFIX + type.getCanonicalName() + " " + MESSAGE_SUFFIX;
    }

    @Test
    void forStringConversionShouldReturnUnsupportedTypeException() {
        // GIVEN
        Object argument = sampleObject;
        // WHEN
        UnsupportedTypeException result = UnsupportedTypeException.forStringConversion(argument);
        // THEN
        assertNotNull(result, "the factory method must never return null");
        assertEquals(UnsupportedTypeException.class, result.getClass());
        assertAll(() -> assertTrue(result instanceof RuntimeException, "UnsupportedTypeException must be a RuntimeException"), () -> assertTrue(result instanceof Exception));
    }

    @Test
    void forStringConversionShouldCreateANewInstanceOnEveryInvocation() {
        // GIVEN
        Object argument = sampleObject;
        // WHEN
        UnsupportedTypeException first = UnsupportedTypeException.forStringConversion(argument);
        UnsupportedTypeException second = UnsupportedTypeException.forStringConversion(argument);
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "each call must deliver a distinct exception instance");
        assertEquals(first.getMessage(), second.getMessage());
    }

    @Test
    void forStringConversionShouldUseCanonicalNameOfTheGivenObject() {
        // GIVEN
        StringBuilder argument = new StringBuilder("value");
        // WHEN
        UnsupportedTypeException result = UnsupportedTypeException.forStringConversion(argument);
        // THEN
        String message = result.getMessage();
        assertNotNull(message, "the exception must carry a message");
        assertTrue(message.startsWith("An instance of class "), "unexpected message prefix: " + message);
        assertTrue(message.contains(StringBuilder.class.getCanonicalName()), "message must contain the canonical name of the argument's class");
        assertTrue(message.endsWith("cannot be converted to a string representation"), "unexpected message suffix: " + message);
    }

    @Test
    void forStringConversionShouldHandleDifferentTypes() {
        // GIVEN / WHEN / THEN
        for (Object argument : new Object[] { Integer.valueOf(42), Boolean.TRUE, 3.14d, 'c' }) {
            UnsupportedTypeException result = UnsupportedTypeException.forStringConversion(argument);
            assertNotNull(result);
            assertNotNull(result.getMessage());
            assertTrue(result.getMessage().contains(argument.getClass().getCanonicalName()));
        }
    }

    @Test
    void forStringConversionShouldWorkWithAMockedArgument() {
        // GIVEN
        Object argument = mockedObject;
        // WHEN
        UnsupportedTypeException result = UnsupportedTypeException.forStringConversion(argument);
        // THEN
        assertNotNull(result);
        assertNotNull(result.getMessage());
        assertTrue(result.getMessage().endsWith("cannot be converted to a string representation"), "unexpected message: " + result.getMessage());
        verifyNoInteractions(mockedObject);
    }

    @Test
    void thrownExceptionShouldBeCatchableAsUnsupportedTypeException() {
        // GIVEN
        Object argument = sampleObject;
        // WHEN / THEN
        UnsupportedTypeException thrown = assertThrows(UnsupportedTypeException.class, () -> {
            throw UnsupportedTypeException.forStringConversion(argument);
        });
        assertNotNull(thrown.getMessage());
    }

    /**
     * Scenario: well-known JDK classes.
     *
     * <p>For each supplied instance the factory method must deliver a non-null
     * {@link UnsupportedTypeException} (which is a {@link RuntimeException}) whose message is
     * exactly {@code "An instance of class <canonical name> cannot be converted to a string
     * representation"}.</p>
     */
    @ParameterizedTest(name = "[{index}] {1} produces the exact expected message")
    @MethodSource("wellKnownJdkClassArguments")
    void forStringConversionShouldBuildExactMessageForWellKnownJdkClasses(Object argument, Class<?> expectedType) {
        // GIVEN a well-known JDK instance and the class expected to be reported
        assertNotNull(argument, "the test data must never be null");
        assertEquals(expectedType, argument.getClass(), "test data sanity check failed");
        // WHEN the focal method is invoked
        UnsupportedTypeException result = UnsupportedTypeException.forStringConversion(argument);
        // THEN a fully specified exception instance is returned
        assertNotNull(result, "the factory method must never return null");
        assertEquals(UnsupportedTypeException.class, result.getClass());
        assertAll(() -> assertTrue(result instanceof RuntimeException, "UnsupportedTypeException must be a RuntimeException"), () -> assertTrue(result instanceof Exception, "UnsupportedTypeException must be an Exception"));
        assertEquals(expectedMessageFor(expectedType), result.getMessage(), "the message must embed the canonical name of the argument's runtime class");
    }

    /**
     * Scenario: the message is derived from the <em>runtime</em> class of the argument and never
     * from its value (i.e. {@code toString()} is irrelevant).
     */
    @Test
    void forStringConversionShouldUseRuntimeTypeInsteadOfTheObjectValue() {
        // GIVEN an argument carrying a meaningful textual value
        StringBuilder argument = new StringBuilder("value");
        // WHEN the focal method is invoked
        UnsupportedTypeException result = UnsupportedTypeException.forStringConversion(argument);
        // THEN the message reports the class, not the content of the object
        assertNotNull(result.getMessage());
        assertTrue(result.getMessage().contains(StringBuilder.class.getCanonicalName()), "message must contain the canonical name of the argument's class");
        assertFalse(result.getMessage().contains("value"), "the object's textual value must not leak into the message");
    }

    /**
     * Scenario: classes without a canonical name (e.g. anonymous classes) are rendered as "null",
     * because {@code Class.getCanonicalName()} returns {@code null} for them.
     */
    @Test
    void forStringConversionShouldRenderNullWhenCanonicalNameIsUnavailable() {
        // GIVEN an anonymous class instance whose canonical name is null
        Object anonymousArgument = new Object() {
        };
        assertNull(anonymousArgument.getClass().getCanonicalName(), "an anonymous class has no canonical name");
        // WHEN the focal method is invoked
        UnsupportedTypeException result = UnsupportedTypeException.forStringConversion(anonymousArgument);
        // THEN the placeholder "null" is embedded into the message
        assertNotNull(result);
        assertEquals(MESSAGE_PREFIX + "null " + MESSAGE_SUFFIX, result.getMessage());
    }

    /**
     * Scenario: a plain {@code null} literal is passed.
     *
     * <p>The factory method performs an unguarded dereference ({@code object.getClass()}), hence a
     * {@link NullPointerException} is thrown and no {@link UnsupportedTypeException} instance is
     * created at all.</p>
     */
    @Test
    void forStringConversionShouldThrowNullPointerExceptionForPlainNullLiteral() {
        // GIVEN / WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> UnsupportedTypeException.forStringConversion(null));
        // AND the failure originates from the dereference itself, not from a wrapped cause
        assertNull(thrown.getCause(), "no cause must be attached to the NullPointerException");
        // NOTE: the reference is widened to Object first, because NullPointerException and
        // UnsupportedTypeException are unrelated types and a direct instanceof check would not
        // compile.
        assertFalse(((Object) thrown) instanceof UnsupportedTypeException, "a null argument must NOT be answered with an UnsupportedTypeException");
    }

    /**
     * Scenario: a statically typed {@code null} reference is passed.
     *
     * <p>Confirms that the failure stems from the runtime dereference and not from any overload
     * resolution or compile-time typing: the caller has to catch {@link NullPointerException}.</p>
     */
    @Test
    void forStringConversionShouldThrowNullPointerExceptionForStaticallyTypedNullReference() {
        // GIVEN a statically typed null reference reaching the method
        Object typedNull = null;
        assertNull(typedNull);
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> UnsupportedTypeException.forStringConversion(typedNull));
        assertNotNull(thrown, "the NullPointerException must be raised by the factory method");
        assertNotSame(exceptionUnderTest, thrown, "the pre-created sample exception must not be reused for a null argument");
    }

    /**
     * Scenario: the exception created in {@code @BeforeEach} is a plain, freshly built exception
     * without a cause but with stack-trace information.
     */
    @Test
    void producedExceptionShouldHaveNoCauseAndCarryStackTraceInformation() {
        // GIVEN / THEN (instance created by the setup method)
        assertNotNull(exceptionUnderTest);
        assertNull(exceptionUnderTest.getCause(), "the factory method must not set a cause");
        assertTrue(exceptionUnderTest.getStackTrace().length > 0, "a newly created throwable should carry stack-trace entries");
    }
}
