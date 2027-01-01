/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Property;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Field;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR5_getTypeCode_Test {

    /**
     * Mocked dependency (accessor cache / accessor factory).
     */
    private IAccessorCache cache;

    /**
     * Mocked wrapped object whose behaviour is delegated to.
     */
    private Property property;

    /**
     * The test subject.
     */
    private PropertyAccessorR5 accessor;

    /**
     * Name of the private delegate field inside {@link PropertyAccessorR5}.
     */
    private static final String DELEGATE_FIELD_NAME = "property";

    @BeforeEach
    void setupBeforeEach() {
        // given: initialize the dependencies used by the target class
        cache = mock(IAccessorCache.class);
        property = mock(Property.class);
        // and: create the test subject
        accessor = new PropertyAccessorR5(cache, property);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        property = null;
        cache = null;
    }

    private void verifyNoInteractionsWithCache() {
        verify(cache, times(0)).getAccessor(any(), any());
    }

    /**
     * Helper to avoid an additional static import ambiguity in the test above.
     */
//     private static <T> T any() {
//         return org.mockito.ArgumentMatchers.any(type);
//     }

    private static <T> T any(final Class<T> type) {
        return org.mockito.ArgumentMatchers.any(type);
    }

    /**
     * Creates an additional accessor instance which shares the mocked cache but wraps the given
     * delegate {@link Property}.
     */
    private PropertyAccessorR5 newAccessorFor(final Property delegate) {
        return new PropertyAccessorR5(cache, delegate);
    }

    /**
     * Returns {@code true} if the given throwable's stack trace contains a frame of
     * {@link PropertyAccessorR5#getTypeCode()}.
     */
    private static boolean originatesInFocalMethod(final Throwable throwable) {
        return Arrays.stream(throwable.getStackTrace()).anyMatch(element -> PropertyAccessorR5.class.getName().equals(element.getClassName()) && "getTypeCode".equals(element.getMethodName()));
    }

    @Test
    @DisplayName("getTypeCode() delegates to the wrapped property")
    void testGetTypeCodeDelegatesToWrappedProperty() {
        // given
        final String typeCode = "http://hl7.org/fhir/StructureDefinition/Patient";
        when(property.getTypeCode()).thenReturn(typeCode);
        // when
        final String actual = accessor.getTypeCode();
        // then: the very same value is returned - no transformation takes place
        assertEquals(typeCode, actual);
        verify(property, times(1)).getTypeCode();
    }

    @Test
    @DisplayName("getTypeCode() returns the very same value on repeated invocations")
    void testGetTypeCodeIsStableAcrossInvocations() {
        // given
        when(property.getTypeCode()).thenReturn("http://hl7.org/fhir/StructureDefinition/Patient");
        // when
        final String first = accessor.getTypeCode();
        final String second = accessor.getTypeCode();
        // then
        assertEquals(first, second);
        verify(property, times(2)).getTypeCode();
    }

    @Test
    @DisplayName("getTypeCode() propagates a null type code")
    void testGetTypeCodeReturnsNull() {
        // given
        when(property.getTypeCode()).thenReturn(null);
        // when
        final String actual = accessor.getTypeCode();
        // then
        assertNull(actual);
        verify(property).getTypeCode();
    }

    @Test
    @DisplayName("getTypeCode() handles an empty type code")
    void testGetTypeCodeReturnsEmptyString() {
        // given
        when(property.getTypeCode()).thenReturn("");
        // when
        final String actual = accessor.getTypeCode();
        // then
        assertEquals("", actual);
        verify(property).getTypeCode();
    }

    @Test
    @DisplayName("getTypeCode() requires a non-null wrapped property")
    void testGetTypeCodeWithoutWrappedProperty() {
        // given
        final PropertyAccessorR5 accessorWithoutProperty = new PropertyAccessorR5(cache, null);
        // when / then
        assertThrows(NullPointerException.class, accessorWithoutProperty::getTypeCode);
    }

    @Test
    @DisplayName("getTypeCode() does not interact with the accessor cache")
    void testGetTypeCodeDoesNotUseCache() {
        // given
        when(property.getTypeCode()).thenReturn("value[x]");
        // when
        final String actual = accessor.getTypeCode();
        // then
        assertEquals("value[x]", actual);
        verify(property).getTypeCode();
        verifyNoInteractions(cache);
    }

    /**
     * Sanity check: the returned value is the exact {@link String} instance produced by the
     * delegate (no copy / concatenation / interning side effects).
     */
    @Test
    @DisplayName("getTypeCode() returns the very same String instance produced by the delegate")
    void testGetTypeCodeReturnsIdenticalInstance() {
        // given
        final String expected = "Lorem ipsum";
        when(property.getTypeCode()).thenReturn(expected);
        // when
        final String actual = accessor.getTypeCode();
        // then
        assertSame(expected, actual);
        verify(property).getTypeCode();
    }

    /**
     * A freshly created {@link Property} carries no type code; the accessor must propagate
     * {@code null} instead of throwing or substituting a default value. The same holds for an
     * explicitly {@code null} type code, for the empty {@code String} and for values with trailing
     * blanks ("uri ") - all are returned verbatim.
     */
    @ParameterizedTest(name = "getTypeCode() propagates [{0}]")
    @NullAndEmptySource
    @ValueSource(strings = { "uri " })
    @DisplayName("getTypeCode() propagates null, empty and untrimmed values")
    void testGetTypeCodePropagatesBoundaryValues(final String typeCode) {
        // given
        when(property.getTypeCode()).thenReturn(typeCode);
        // when
        final String actual = accessor.getTypeCode();
        // then
        assertEquals(typeCode, actual);
        verify(property).getTypeCode();
    }

    /**
     * A property whose type code has never been set (mock returns the default {@code null}) must
     * not cause any exception.
     */
    @Test
    @DisplayName("getTypeCode() returns null when the delegate has no type code set at all")
    void testGetTypeCodeReturnsNullWhenTypeCodeNeverSet() {
        // given: no stubbing -> the delegate reports its default value (null)
        // when
        final String actual = accessor.getTypeCode();
        // then
        assertNull(actual);
        verify(property).getTypeCode();
    }

    /**
     * The accessor performs no null-check on the delegate; constructing it with a {@code null}
     * {@link Property} and invoking {@code getTypeCode()} must raise a
     * {@link NullPointerException}.
     */
    @Test
    @DisplayName("getTypeCode() throws NullPointerException when the wrapped property is null")
    void testGetTypeCodeThrowsWhenWrappedPropertyIsNull() {
        // given
        final PropertyAccessorR5 accessorWithoutProperty = newAccessorFor(null);
        // when / then
        final NullPointerException exception = assertThrows(NullPointerException.class, accessorWithoutProperty::getTypeCode);
        assertTrue(originatesInFocalMethod(exception), "the NPE must be raised by the field dereference inside getTypeCode()");
    }

    /**
     * {@code getTypeCode()} is idempotent/stateless: repeated invocations yield the same value and
     * the operation is read-only (neither the delegate nor the accessor's own state is modified).
     */
    @Test
    @DisplayName("getTypeCode() is idempotent and does not mutate the delegate or the accessor")
    void testGetTypeCodeIsIdempotentAndSideEffectFree() {
        // given
        when(property.getTypeCode()).thenReturn("integer");
        // when
        final String first = accessor.getTypeCode();
        final String second = accessor.getTypeCode();
        // then: both invocations return the same value
        assertEquals("integer", first);
        assertEquals("integer", second);
        verify(property, times(2)).getTypeCode();
        // and: the delegate still reports the same value (read-only operation)
        assertEquals("integer", property.getTypeCode());
        // and: the accessor instance is still equal to itself (equals/hashCode unchanged)
        assertEquals(accessor, accessor);
    }

    /**
     * Because the accessor holds a reference to the delegate, changes made through the delegate are
     * immediately visible - proving live delegation instead of a cached copy.
     */
    @Test
    @DisplayName("getTypeCode() reflects live changes of the shared delegate Property")
    void testGetTypeCodeReflectsLiveChangesOfTheDelegate() {
        // given
        when(property.getTypeCode()).thenReturn("date");
        assertEquals("date", accessor.getTypeCode());
        // when: the shared delegate is mutated
        when(property.getTypeCode()).thenReturn("dateTime");
        // then
        assertEquals("dateTime", accessor.getTypeCode());
        verify(property, times(2)).getTypeCode();
    }

    /**
     * {@code getTypeCode()} performs no normalisation whatsoever: casing, whitespace, control
     * characters, punctuation, URLs and non-ASCII content are all forwarded byte-for-byte.
     *
     * <p>
     * Note: the non-ASCII sample is written with Unicode escapes ("st\u00f6ring\u2013base64Binary
     * \u2714") so that the test is independent of the source file encoding.
     */
    @ParameterizedTest(name = "getTypeCode() returns raw value [{0}]")
    @ValueSource(strings = { // upper-case variant, no lower-casing
    // mixed case, differs from the canonical "integer"
    "BOOLEAN", // leading tab / trailing line feed survive
    "Integer", // whitespace only - distinct from "" and null
    "\tinteger\n", // choice-type description with '|'
    "  ", // canonical URL
    "Choice of: Attachment | Reference", // non-ASCII content
    "http://hl7.org/fhir/StructureDefinition/patient-mothersMaidenName", "st\u00f6ring\u2013base64Binary\u2714" })
    @DisplayName("getTypeCode() returns the raw value without any normalisation")
    void testGetTypeCodeReturnsRawValueWithoutNormalisation(final String typeCode) {
        // given
        when(property.getTypeCode()).thenReturn(typeCode);
        // when
        final String actual = accessor.getTypeCode();
        // then
        assertEquals(typeCode, actual);
        verify(property).getTypeCode();
    }

    /**
     * The private final delegate field is replaced with {@code null} after successful construction
     * (via reflection, because the class exposes no setter). {@code getTypeCode()} performs no
     * null-guard, therefore the dereference must raise a {@link NullPointerException} whose top
     * stack frame belongs to the focal method itself.
     */
    @Test
    @DisplayName("getTypeCode() throws NPE when the private delegate field is nullified by reflection")
    void testGetTypeCodeThrowsNpeWhenDelegateFieldIsNullifiedByReflection() throws Exception {
        // given: a valid accessor whose delegate field is forcibly set to null
        final Field delegateField = PropertyAccessorR5.class.getDeclaredField(DELEGATE_FIELD_NAME);
        delegateField.setAccessible(true);
        delegateField.set(accessor, null);
        // when / then
        final NullPointerException exception = assertThrows(NullPointerException.class, accessor::getTypeCode);
        assertTrue(originatesInFocalMethod(exception), "the NPE must originate from the field dereference in PropertyAccessorR5.getTypeCode()");
    }

    /**
     * Instance isolation: a {@code null} delegate only breaks the accessor that holds it - a second
     * accessor with a valid delegate keeps working. This proves the failure is caused by the
     * instance field and not by shared/static state.
     */
    @Test
    @DisplayName("getTypeCode() isolates a broken accessor from a valid one")
    void testGetTypeCodeIsolatesBrokenAndValidAccessors() {
        // given
        final Property validDelegate = mock(Property.class);
        when(validDelegate.getTypeCode()).thenReturn("string");
        final PropertyAccessorR5 valid = newAccessorFor(validDelegate);
        final PropertyAccessorR5 broken = newAccessorFor(null);
        // when / then
        assertEquals("string", valid.getTypeCode());
        assertThrows(NullPointerException.class, broken::getTypeCode);
    }

    /**
     * Repeated invocation against a permanently {@code null} delegate must keep failing with the
     * same exception type - no caching of a previous result and no degradation into another
     * exception type.
     */
    @Test
    @DisplayName("getTypeCode() keeps throwing NPE on repeated invocations with a null delegate")
    void testGetTypeCodeKeepsThrowingNpeOnRepeatedInvocation() {
        // given
        final PropertyAccessorR5 broken = newAccessorFor(null);
        // when / then
        assertThrows(NullPointerException.class, broken::getTypeCode);
        assertThrows(NullPointerException.class, broken::getTypeCode);
    }

    /**
     * An exception raised <em>inside</em> the delegate implementation must not be caught, wrapped or
     * re-thrown as another exception type by the accessor - the very same throwable instance
     * propagates to the caller.
     */
    @Test
    @DisplayName("getTypeCode() does not catch or wrap an exception raised inside the delegate")
    void testGetTypeCodeDoesNotCatchExceptionRaisedInsideTheDelegate() {
        // given
        final NullPointerException npeFromDelegate = new NullPointerException("broken delegate");
        when(property.getTypeCode()).thenThrow(npeFromDelegate);
        // when
        final NullPointerException thrown = assertThrows(NullPointerException.class, accessor::getTypeCode);
        // then: identical instance, no wrapping
        assertSame(npeFromDelegate, thrown);
        verify(property).getTypeCode();
    }
}