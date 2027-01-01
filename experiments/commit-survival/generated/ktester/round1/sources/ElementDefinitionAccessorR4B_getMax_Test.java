package de.fhlintstone.accessors.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4B_getMax_Test {

    @Mock
    private IAccessorCache cache;

    @Mock
    private ElementDefinition wrapped;

    private ElementDefinitionAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        // The accessor under test wraps the mocked ElementDefinition and uses the
        // (mocked) accessor cache only for delegating to nested accessors.
        accessor = new ElementDefinitionAccessorR4B(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    private static void assertThat(final Optional<String> actual) {
        org.assertj.core.api.Assertions.assertThat(actual);
    }

    /**
     * Forces the private final field {@code elementDefinition} of the accessor to {@code null}
     * (reflection is used because the field is intentionally not accessible publicly).
     */
    private static void nullifyBackingElementDefinition(final ElementDefinitionAccessorR4B target) throws NoSuchFieldException, IllegalAccessException {
        final Field field = ElementDefinitionAccessorR4B.class.getDeclaredField("elementDefinition");
        field.setAccessible(true);
        field.set(target, null);
    }

//     @Test
//     void test_GetMax_WithoutValue() {
//         // given
//         when(wrapped.hasMax()).thenReturn(false);
//         // when
//         final Optional<String> result = accessor.getMax();
//         // then
//         assertThat(result).isEmpty();
//         verify(wrapped).hasMax();
//         verify(wrapped, never()).getMax();
//     }

//     @Test
//     void test_GetMax_WithValue() {
//         // given
//         when(wrapped.hasMax()).thenReturn(true);
//         when(wrapped.getMax()).thenReturn("1..1");
//         // when
//         final Optional<String> result = accessor.getMax();
//         // then
//         assertThat(result).contains("1..1");
//         verify(wrapped).hasMax();
//         verify(wrapped).getMax();
//     }

//     @Test
//     void test_GetMax_WithNullValue() {
//         // given
//         when(wrapped.hasMax()).thenReturn(true);
//         when(wrapped.getMax()).thenReturn(null);
//         // when
//         final Optional<String> result = accessor.getMax();
//         // then
//         assertThat(result).isEmpty();
//         verify(wrapped).hasMax();
//         verify(wrapped).getMax();
//     }

    /**
     * FALSE branch through the mock: {@code hasMax()} reports absence, therefore
     * {@code getMax()} must never touch the raw value and has to return an empty Optional.
     */
    @Test
    void test_GetMax_WithoutValue_ReturnsEmptyOptional() {
        // given
        when(wrapped.hasMax()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getMax();
        // then
        assertNotNull(result, "The accessor must always return a non-null Optional wrapper");
        assertFalse(result.isPresent(), "A missing max cardinality must map to Optional.empty()");
        verify(wrapped).hasMax();
        verify(wrapped, never()).getMax();
    }

    /**
     * TRUE branch through the mock: the concrete cardinality is propagated verbatim.
     */
    @Test
    void test_GetMax_WithValue_ReturnsPresentOptional() {
        // given
        when(wrapped.hasMax()).thenReturn(true);
        when(wrapped.getMax()).thenReturn("1..1");
        // when
        final Optional<String> result = accessor.getMax();
        // then
        assertTrue(result.isPresent());
        assertEquals("1..1", result.get());
        // the presence flag is evaluated before reading the value
        final InOrder inOrder = inOrder(wrapped);
        inOrder.verify(wrapped).hasMax();
        inOrder.verify(wrapped).getMax();
    }

    /**
     * Contract detail: because the TRUE branch uses {@code Optional.of(...)} (not
     * {@code Optional.ofNullable(...)}), an inconsistent delegate that claims
     * {@code hasMax() == true} while returning {@code null} results in a
     * {@link NullPointerException} instead of a silently empty Optional.
     */
    @Test
    void test_GetMax_HasMaxTrueButNullValue_ThrowsNullPointerException() {
        // given
        when(wrapped.hasMax()).thenReturn(true);
        when(wrapped.getMax()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> accessor.getMax(), "Optional.of(null) must surface as NullPointerException - no defensive handling exists");
    }

    /**
     * Covers the {@code if (this.elementDefinition.hasMax())} TRUE branch for a large set of
     * legal, degenerate, malformed, whitespace padded, special character and non ASCII values.
     * The accessor treats the value as an opaque String: no trimming, parsing, validation,
     * escaping or truncation is applied.
     */
    @ParameterizedTest(name = "max=\"{0}\" is reported as present and returned verbatim")
    @ValueSource(strings = { // classic optional cardinality
    "0..1", // unbounded marker
    "*", // mandatory cardinality
    "1..1", // blank string (HAPI only rejects null/"")
    " ", // legal but degenerate range
    "0..0", // numeric upper boundary, no int conversion
    "0..4294967295", // malformed negative bound, no validation
    "-1..1", // non numeric garbage, no pattern matching
    "a..b", // non ASCII infinity, byte-for-byte preserved
    "0..\u221E", // leading/trailing spaces are not trimmed
    " 1..1 ", // markup / quote characters stay intact
    "0..*\"<>&'" })
    void test_GetMax_PropagatesAnyNonEmptyCardinalityVerbatim(final String max) {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition().setMax(max);
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<String> result = underTest.getMax();
        // then
        assertTrue(result.isPresent(), "\"" + max + "\" must be treated as present");
        assertEquals(max, result.get(), "The raw cardinality string must be returned unchanged");
        assertEquals(max.length(), result.get().length());
    }

    /**
     * Length boundary: a 1000 character max value must be returned in full - there is no hidden
     * size restriction or buffering limit inside the accessor.
     */
    @Test
    void test_GetMax_VeryLongValueIsReturnedInFull() {
        // given
        final String thousandStars = IntStream.range(0, 1000).mapToObj(i -> "*").collect(Collectors.joining(""));
        final ElementDefinition elementDefinition = new ElementDefinition().setMax(thousandStars);
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<String> result = underTest.getMax();
        // then
        assertTrue(result.isPresent());
        assertEquals(1000, result.get().length(), "No truncation may occur");
        assertEquals(thousandStars, result.get());
    }

    /**
     * A freshly created ElementDefinition never had {@code setMax()} called, so {@code hasMax()}
     * is false and an empty Optional (without any exception) must be returned.
     */
    @Test
    void test_GetMax_FreshElementDefinition_ReturnsEmptyOptional() {
        // given
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, new ElementDefinition());
        // when
        final Optional<String> result = underTest.getMax();
        // then
        assertNotNull(result);
        assertFalse(result.isPresent());
        assertNull(result.orElse(null));
    }

    /**
     * Explicit {@code null} assignment: HAPI's {@code hasMax()} rejects null, hence the FALSE
     * branch is taken and no NullPointerException escapes.
     */
    @Test
    void test_GetMax_ExplicitNullMax_ReturnsEmptyOptional() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition().setMax(null);
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<String> result = underTest.getMax();
        // then
        assertFalse(result.isPresent());
    }

    /**
     * Empty string assignment: an empty max value counts as absent.
     */
    @Test
    void test_GetMax_EmptyStringMax_ReturnsEmptyOptional() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition().setMax("");
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<String> result = underTest.getMax();
        // then
        assertFalse(result.isPresent());
    }

    /**
     * Populating unrelated properties must not accidentally flip {@code hasMax()} to true;
     * the other accessors keep working independently.
     */
    @Test
    void test_GetMax_OnlyUnrelatedPropertiesPopulated_ReturnsEmptyOptional() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition().setPath("Patient.name").setMin(0);
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<String> result = underTest.getMax();
        // then
        assertFalse(result.isPresent(), "Other content must not make the max cardinality appear present");
        assertTrue(underTest.getPath().isPresent());
        assertEquals("Patient.name", underTest.getPath().get());
        assertTrue(underTest.getMin().isPresent());
        assertEquals(0, underTest.getMin().get().intValue());
    }

    /**
     * Repeated invocations are stateless/idempotent and always yield a non-null, equal Optional
     * for the present case.
     */
    @Test
    void test_GetMax_IsIdempotent_WhenValuePresent() {
        // given
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, new ElementDefinition().setMax("0..*"));
        // when
        final Optional<String> first = underTest.getMax();
        final Optional<String> second = underTest.getMax();
        // then
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first, second);
        assertTrue(first.isPresent());
        assertEquals("0..*", first.get());
        assertEquals("0..*", second.get());
    }

    /**
     * Idempotency for the absent case: two evaluations return two equal empty Optionals and
     * neither mutates the wrapped ElementDefinition.
     */
    @Test
    void test_GetMax_IsIdempotent_WhenValueAbsent() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<String> first = underTest.getMax();
        final Optional<String> second = underTest.getMax();
        // then
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first, second);
        assertFalse(first.isPresent());
        assertFalse(elementDefinition.hasMax(), "Repeated evaluation must not mutate the delegate");
    }

    /**
     * Read-only accessor semantics: calling getMax() must neither change the stored value nor
     * the presence flag of the underlying ElementDefinition.
     */
    @Test
    void test_GetMax_DoesNotModifyUnderlyingElementDefinition() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition().setMax("1..2");
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<String> result = underTest.getMax();
        // then
        assertTrue(result.isPresent());
        assertEquals("1..2", result.get());
        assertEquals("1..2", elementDefinition.getMax(), "The backing value must stay untouched");
        assertTrue(elementDefinition.hasMax(), "The backing presence flag must stay untouched");
    }

    /**
     * Null argument scenario: the focal method dereferences the private final field without a
     * guard, therefore a null delegate must surface as a NullPointerException - either the
     * constructor rejects it eagerly or the failure happens at call time. An empty Optional is
     * never acceptable.
     */
    @Test
    void test_GetMax_NullElementDefinitionArgument_FailsFastOrAtCallTime() {
        // given
        final ElementDefinitionAccessorR4B nullAwareAccessor;
        try {
            nullAwareAccessor = new ElementDefinitionAccessorR4B(cache, null);
        } catch (final NullPointerException | IllegalArgumentException ex) {
            // Fail-fast behaviour at construction time is equally acceptable.
            return;
        }
        // when / then
        assertThrows(NullPointerException.class, nullAwareAccessor::getMax, "A null delegate must raise a NullPointerException, not Optional.empty()");
    }

    /**
     * Post-construction invalidation: nulling the private final backing field via reflection
     * proves that the dereference happens inside getMax() at call time.
     */
    @Test
    void test_GetMax_AfterBackingFieldNulledViaReflection_ThrowsNullPointerException() throws Exception {
        // given
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, new ElementDefinition().setMax("0..1"));
        assertTrue(underTest.getMax().isPresent(), "Pre-condition: the accessor is initially valid");
        // given (invalidation)
        nullifyBackingElementDefinition(underTest);
        // when / then
        assertThrows(NullPointerException.class, underTest::getMax);
    }

    /**
     * State transition: the first call succeeds, losing the reference between the calls makes the
     * second call fail with a NullPointerException instead of returning a stale/empty result.
     */
    @Test
    void test_GetMax_ValidThenNulled_SecondInvocationThrowsNullPointerException() throws Exception {
        // given
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, new ElementDefinition().setMax("1..1"));
        // when
        final Optional<String> first = underTest.getMax();
        // then
        assertTrue(first.isPresent());
        assertEquals("1..1", first.get());
        // when (invalidate the backing field)
        nullifyBackingElementDefinition(underTest);
        // then
        assertThrows(NullPointerException.class, underTest::getMax);
    }

    /**
     * Control case for the null scenarios above: a non-null but completely un-stubbed delegate
     * takes the FALSE branch cleanly, proving that any observed NullPointerException is caused by
     * the null reference and not by the mocking framework.
     */
    @Test
    void test_GetMax_UnstubbedMockDelegate_ReturnsEmptyOptional() {
        // given
        final ElementDefinition unstubbed = mock(ElementDefinition.class);
        final ElementDefinitionAccessorR4B underTest = new ElementDefinitionAccessorR4B(cache, unstubbed);
        // when
        final Optional<String> result = assertDoesNotThrow(underTest::getMax);
        // then
        assertNotNull(result);
        assertFalse(result.isPresent());
        verify(unstubbed).hasMax();
        verify(unstubbed, never()).getMax();
    }
}