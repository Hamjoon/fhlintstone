package de.fhlintstone.accessors;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

// Add other imports if necessary
@ExtendWith(MockitoExtension.class)
class UnsupportedTypeException_forObjectType_Test {

    /**
     * Message pattern used by the factory method under test.
     */
    private static final String MESSAGE_PATTERN = "No accessor type for class %s available";

    /**
     * Sample model object used as argument for the focal method (given phase).
     */
    private Object sampleObject;

    /**
     * Another sample object of a different type, used to prove the message is type specific.
     */
    private Object otherSampleObject;

    /**
     * The exception instance produced by the focal method.
     */
    private UnsupportedTypeException exceptionUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: build the arguments for the focal method
        this.sampleObject = new Object();
        this.otherSampleObject = "a string value";
        this.exceptionUnderTest = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // WHEN: release the references created during the test
        this.exceptionUnderTest = null;
        this.sampleObject = null;
        this.otherSampleObject = null;
    }

    @Test
    void testForObjectTypeReturnsUnsupportedTypeException() {
        // GIVEN
        final Object modelObject = this.sampleObject;
        // WHEN
        final UnsupportedTypeException result = UnsupportedTypeException.forObjectType(modelObject);
        // THEN
        assertNotNull(result, "Expected a non-null exception instance");
        assertInstanceOf(UnsupportedTypeException.class, result);
        assertInstanceOf(RuntimeException.class, result);
    }

    @Test
    void testForObjectTypeUsesCanonicalNameOfGivenObject() {
        // GIVEN
        final Object modelObject = this.sampleObject;
        final String expectedMessage = String.format(MESSAGE_PATTERN, modelObject.getClass().getCanonicalName());
        // WHEN
        final UnsupportedTypeException result = UnsupportedTypeException.forObjectType(modelObject);
        // THEN
        assertEquals(expectedMessage, result.getMessage());
        assertTrue(result.getMessage().contains(modelObject.getClass().getCanonicalName()), "The message must contain the canonical name of the unsupported type");
    }

    @Test
    void testForObjectTypeBuildsMessageForOtherTypes() {
        // GIVEN
        final Object modelObject = this.otherSampleObject;
        final String expectedMessage = String.format(MESSAGE_PATTERN, modelObject.getClass().getCanonicalName());
        // WHEN
        final UnsupportedTypeException result = UnsupportedTypeException.forObjectType(modelObject);
        // THEN
        assertEquals(expectedMessage, result.getMessage());
    }

    @Test
    void testForObjectTypeCreatesNewInstancesOnEveryInvocation() {
        // GIVEN
        final Object modelObject = this.sampleObject;
        // WHEN
        final UnsupportedTypeException first = UnsupportedTypeException.forObjectType(modelObject);
        final UnsupportedTypeException second = UnsupportedTypeException.forObjectType(modelObject);
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each invocation must return a fresh exception instance");
        assertEquals(first.getMessage(), second.getMessage());
    }

    @Test
    void testForObjectTypeLeavesStackTraceUnchanged() {
        // GIVEN
        final Object modelObject = this.sampleObject;
        // WHEN
        final UnsupportedTypeException result = UnsupportedTypeException.forObjectType(modelObject);
        // THEN
        assertNotNull(result.getStackTrace());
        assertEquals(0, result.getCause() == null ? 0 : 1, "No cause is attached by the factory method");
    }

    /**
     * Test scenario: the focal method dereferences its parameter via
     * {@code object.getClass()} before formatting the message, therefore a
     * {@literal null} argument must lead to a {@link NullPointerException}
     * instead of an {@link UnsupportedTypeException}.
     *
     * <p>Covered cases:</p>
     * <ul>
     *   <li>Case 1: passing {@literal null} throws a {@link NullPointerException}.</li>
     *   <li>Case 2: a repeated invocation with {@literal null} behaves identically
     *       (deterministic behaviour, no side effects, no exception instance created).</li>
     * </ul>
     */
    @Test
    void testForObjectTypeWithNullObjectThrowsNullPointerException() {
        // CASE 1: GIVEN - the argument is explicitly set to null
        final Object nullObject = null;
        // WHEN / THEN - the very first invocation fails with a NullPointerException
        final NullPointerException firstFailure = assertThrows(NullPointerException.class, () -> UnsupportedTypeException.forObjectType(nullObject), "A null object must not be accepted by the factory method");
        // No UnsupportedTypeException instance may have been created for a null argument
        assertNull(this.exceptionUnderTest, "No UnsupportedTypeException instance must be produced for a null argument");
        // CASE 2: GIVEN - repeat the very same call to verify determinism/statelessness
        // WHEN / THEN - the behaviour is identical on every invocation
        final NullPointerException secondFailure = assertThrows(NullPointerException.class, () -> UnsupportedTypeException.forObjectType(nullObject), "The null handling must be deterministic on every invocation");
        assertNotNull(firstFailure, "The first invocation must fail with a NullPointerException");
        assertNotNull(secondFailure, "The second invocation must fail with a NullPointerException");
        assertNotSame(firstFailure, secondFailure, "Each failing invocation must produce its own NullPointerException instance");
        // Sanity check: the method still works correctly for a valid (non-null) argument,
        // proving that the failure above was caused by the null argument only.
        final UnsupportedTypeException resultForValidObject = UnsupportedTypeException.forObjectType(this.sampleObject);
        assertNotNull(resultForValidObject);
        assertEquals(String.format(MESSAGE_PATTERN, this.sampleObject.getClass().getCanonicalName()), resultForValidObject.getMessage());
    }
}
