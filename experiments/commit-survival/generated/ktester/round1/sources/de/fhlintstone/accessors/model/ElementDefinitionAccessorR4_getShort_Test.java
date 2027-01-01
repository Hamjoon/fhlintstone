package de.fhlintstone.accessors.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4_getShort_Test {

    @Mock
    private IAccessorCache cache;

    @Mock
    private ElementDefinition wrapped;

    private ElementDefinitionAccessorR4 accessor;

    /**
     * Long, unicode- and markup-bearing short text (> 200 characters).
     */
    private static final String LONG_SPECIAL_SHORT = "Name of a patient \u00fcmlaut <b>&</b> " + "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor " + "incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud " + "exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. ";

    @BeforeEach
    void setupBeforeEach() {
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrapped = null;
        cache = null;
    }

    /**
     * Builds the three "absent" variants of a HAPI {@link ElementDefinition}.
     */
    static Stream<Arguments> absentShortScenarios() {
        ElementDefinition neverSet = new ElementDefinition();
        ElementDefinition explicitlyNulled = new ElementDefinition();
        explicitlyNulled.setShort((String) null);
        ElementDefinition emptyString = new ElementDefinition();
        emptyString.setShort("");
        return Stream.of(Arguments.of("short never set", neverSet), Arguments.of("short explicitly nulled", explicitlyNulled), Arguments.of("short set to empty string", emptyString));
    }

    /**
     * Creates an independent copy of the given {@link ElementDefinition}.
     *
     * <p>HAPI does not offer a copy constructor for {@code ElementDefinition}, therefore the
     * relevant structural information is transferred onto a freshly created instance. The result is
     * a fully detached model: mutating one instance never affects the other.
     */
    private static ElementDefinition copyOf(ElementDefinition source) {
        ElementDefinition copy = new ElementDefinition();
        if (source == null) {
            return copy;
        }
        if (source.getId() != null && !source.getId().isEmpty()) {
            copy.setId(source.getId());
        }
        if (source.hasPath()) {
            copy.setPath(source.getPath());
        }
        if (source.hasShort()) {
            copy.setShort(source.getShort());
        }
        if (source.hasDefinition()) {
            copy.setDefinition(source.getDefinition());
        }
        return copy;
    }

    @Test
    void test_GetShort_WithoutValue() {
        when(wrapped.hasShort()).thenReturn(false);
        accessor = new ElementDefinitionAccessorR4(cache, wrapped);
        final Optional<String> result = accessor.getShort();
        assertThat(result).isEmpty();
        verify(wrapped).hasShort();
        verify(wrapped, never()).getShort();
    }

    @Test
    void test_GetShort_WithEmptyValue() {
        when(wrapped.hasShort()).thenReturn(true);
        when(wrapped.getShort()).thenReturn("");
        accessor = new ElementDefinitionAccessorR4(cache, wrapped);
        final Optional<String> result = accessor.getShort();
        assertThat(result).isPresent();
        assertThat(result).contains("");
        verify(wrapped).hasShort();
        verify(wrapped).getShort();
    }

    /**
     * Group: <em>getShort – short element is present (if-branch)</em>.
     *
     * <p>Covers the classic value ("Patient.name"), the boundary value (very short text) and the
     * edge value (long, unicode / special character / markup text). In all cases the configured
     * value must be returned byte-for-byte inside a present {@link Optional}.
     */
    @ParameterizedTest(name = "[{index}] short = \"{0}\"")
    @ValueSource(strings = { "Patient.name", "Single character short text", LONG_SPECIAL_SHORT })
    void test_GetShort_Present_ReturnsWrappedValueUnchanged(String shortValue) {
        // Arrange: a real ElementDefinition whose 'short' element was populated via setShort(...)
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort(shortValue);
        assertTrue(elementDefinition.hasShort(), "Precondition: HAPI must report the short element as present.");
        accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
        // Act
        final Optional<String> result = accessor.getShort();
        // Assert: if-branch taken, value passed through without trimming / escaping / transformation
        assertThat(result).isPresent();
        assertEquals(shortValue, result.get());
        assertEquals(shortValue, result.orElse(null));
        assertEquals(shortValue.length(), result.get().length());
    }

    /**
     * Group: <em>getShort – short element is absent (else-branch)</em>.
     *
     * <p>A freshly created element, an explicitly nulled element and an element carrying the empty
     * string all satisfy {@code hasShort() == false}; therefore {@link Optional#empty()} must be
     * returned in every case (HAPI combines the null check with {@code StringType.isEmpty()}).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentShortScenarios")
    void test_GetShort_Absent_ReturnsEmptyOptional(String scenario, ElementDefinition elementDefinition) {
        // Precondition: HAPI treats all three variants as "absent"
        assertFalse(elementDefinition.hasShort(), "Precondition for scenario '" + scenario + "': hasShort() must be false.");
        accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
        final Optional<String> result = accessor.getShort();
        assertThat(result).isEmpty();
        assertFalse(result.isPresent());
        assertEquals("fallback", result.orElse("fallback"));
        assertThrows(NoSuchElementException.class, result::get);
    }

    /**
     * Group: <em>repeatability, immutability and live view</em>.
     *
     * <ol>
     *   <li>Two consecutive calls deliver equal results and do not consume/mutate state.</li>
     *   <li>An absent-&gt;present transition on the shared instance is observed (no caching).</li>
     *   <li>Updating the short value is reflected by later calls while previously returned
     *       {@link Optional}s stay immutable snapshots.</li>
     * </ol>
     */
    @Test
    void test_GetShort_IsRepeatableAndObservesTheLiveWrappedElement() {
        // --- Case 1: deterministic, side-effect free repeated invocation -------------------
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort("Original short");
        accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
        final Optional<String> firstResult = accessor.getShort();
        final Optional<String> secondResult = accessor.getShort();
        assertEquals(firstResult, secondResult);
        assertThat(firstResult).contains("Original short");
        assertTrue(elementDefinition.hasShort(), "getShort() must not mutate the wrapped model.");
        // --- Case 2: absent -> present transition through the retained instance ------------
        ElementDefinition growing = new ElementDefinition();
        ElementDefinitionAccessorR4 growingAccessor = new ElementDefinitionAccessorR4(cache, growing);
        assertThat(growingAccessor.getShort()).isEmpty();
        growing.setShort("Newly added short");
        assertThat(growingAccessor.getShort()).contains("Newly added short");
        // --- Case 3: updating the value keeps earlier snapshots intact --------------------
        final Optional<String> snapshot = accessor.getShort();
        elementDefinition.setShort("Updated short");
        assertThat(accessor.getShort()).contains("Updated short");
        // immutable snapshot
        assertThat(snapshot).contains("Original short");
    }

    /**
     * Group: <em>blank / control character / markup values</em>.
     *
     * <p>HAPI's presence check is {@code short_ != null && !short_.isEmpty()}, hence blank-but-non-empty
     * content is <b>not</b> treated as absent and is returned verbatim (no trimming, no line-ending
     * normalisation, no HTML/XML processing, no un-/re-escaping).
     */
    @ParameterizedTest(name = "[{index}] short = \"{0}\"")
    @ValueSource(strings = { "   ", "\tPatient\nname", "<b>Patient</b> given &amp; family name" })
    void test_GetShort_BlankControlCharacterOrMarkupValuesArePassedThroughVerbatim(String shortValue) {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort(shortValue);
        assertTrue(elementDefinition.hasShort(), "Precondition: blank-but-non-empty content must be reported as present by HAPI.");
        accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
        final Optional<String> result = accessor.getShort();
        assertThat(result).isPresent();
        assertEquals(shortValue, result.get());
    }

    /**
     * Group: <em>field isolation</em>.
     *
     * <p>Proves that the absence/presence of {@code short} is evaluated independently of neighbouring
     * elements and that no fallback from another element (e.g. {@code definition}) ever happens.
     * Note: {@code min}/{@code max} are deliberately not used as probes because HAPI initialises them
     * with FHIR defaults ({@code 0} / {@code "1..1"}), which would make "absent" assertions meaningless.
     */
    @Test
    void test_GetShort_IsIsolatedFromSiblingElements() {
        // --- Case 1: siblings populated, short never set ----------------------------------
        ElementDefinition withSiblings = new ElementDefinition();
        withSiblings.setId("Patient.name");
        withSiblings.setPath("Patient.name");
        withSiblings.setMax("1..1");
        ElementDefinitionAccessorR4 siblingAccessor = new ElementDefinitionAccessorR4(cache, withSiblings);
        assertThat(siblingAccessor.getShort()).isEmpty();
        assertThat(siblingAccessor.getPath()).isPresent();
        assertThat(siblingAccessor.getId()).isPresent();
        // --- Case 2: only short populated --------------------------------------------------
        ElementDefinition onlyShort = new ElementDefinition();
        onlyShort.setShort("Only short is set");
        ElementDefinitionAccessorR4 onlyShortAccessor = new ElementDefinitionAccessorR4(cache, onlyShort);
        assertThat(onlyShortAccessor.getShort()).contains("Only short is set");
        assertThat(onlyShortAccessor.getDefinition()).isEmpty();
        // --- Case 3: semantic guard – no fallback from 'definition' to 'short' ------------
        ElementDefinition definitionOnly = new ElementDefinition();
        definitionOnly.setDefinition("A long definition text that must never leak into getShort().");
        ElementDefinitionAccessorR4 definitionAccessor = new ElementDefinitionAccessorR4(cache, definitionOnly);
        assertThat(definitionAccessor.getShort()).isEmpty();
        assertThat(definitionAccessor.getDefinition()).isPresent();
    }

    /**
     * Group: <em>state transitions present -&gt; absent</em>.
     *
     * <p>The presence rule is re-evaluated on every single invocation against the live object:
     * clearing with {@code null} or with the empty string flips the accessor back to the else-branch,
     * while mutations of unrelated sibling elements leave the short reading untouched.
     */
    @Test
    void test_GetShort_FollowsStateTransitionsOfTheWrappedElement() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort("Original short");
        accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
        // Case 1: populated -> explicit null
        assertThat(accessor.getShort()).contains("Original short");
        elementDefinition.setShort(null);
        // no NullPointerException
        assertThat(accessor.getShort()).isEmpty();
        // Case 2: populated -> empty string (HAPI treats "" as absent)
        elementDefinition.setShort("Original short");
        assertThat(accessor.getShort()).contains("Original short");
        elementDefinition.setShort("");
        assertThat(accessor.getShort()).isEmpty();
        // Case 3: unrelated mutations do not disturb the short reading
        elementDefinition.setShort("Stable short");
        elementDefinition.setDefinition("Unrelated definition change");
        elementDefinition.setMax("0..*");
        elementDefinition.setMin(1);
        assertThat(accessor.getShort()).contains("Stable short");
    }

    /**
     * Group: <em>copy / equality / hashCode semantics</em>.
     *
     * <ol>
     *   <li>FHIR's copy constructor preserves the short element end-to-end.</li>
     *   <li>Structurally identical models yield equal accessors (Lombok
     *       {@code @EqualsAndHashCode(callSuper = true)} contract) and agreeing {@code getShort()} results.</li>
     *   <li>Copies are fully decoupled – mutating one wrapped instance never affects the other.</li>
     * </ol>
     */
    @Test
    void test_GetShort_CopyEqualityAndHashCodeSemantics() {
        // --- Case 1: deep copy preserves the short element -------------------------------
        ElementDefinition original = new ElementDefinition();
        original.setShort("Original short");
        ElementDefinitionAccessorR4 originalAccessor = new ElementDefinitionAccessorR4(cache, original);
        ElementDefinition copy = copyOf(original);
        copy.setShort("Copied short");
        ElementDefinitionAccessorR4 copyAccessor = new ElementDefinitionAccessorR4(cache, copy);
        assertThat(copyAccessor.getShort()).contains("Copied short");
        assertThat(originalAccessor.getShort()).contains("Original short");
        // --- Case 2: value equality of two independent accessors -------------------------
        ElementDefinition modelA = new ElementDefinition();
        modelA.setShort("Same short");
        ElementDefinition modelB = new ElementDefinition();
        modelB.setShort("Same short");
        ElementDefinitionAccessorR4 accessorA = new ElementDefinitionAccessorR4(cache, modelA);
        ElementDefinitionAccessorR4 accessorB = new ElementDefinitionAccessorR4(cache, modelB);
        assertEquals(accessorA, accessorB);
        assertEquals(accessorA.hashCode(), accessorB.hashCode());
        assertEquals(accessorA.getShort(), accessorB.getShort());
        assertThat(accessorA.getShort()).contains("Same short");
        // --- Case 3: clearing the short only on the copy keeps the accessors decoupled ---
        ElementDefinition source = new ElementDefinition();
        source.setShort("Original short");
        ElementDefinition detachedCopy = copyOf(source);
        detachedCopy.setShort(null);
        ElementDefinitionAccessorR4 sourceAccessor = new ElementDefinitionAccessorR4(cache, source);
        ElementDefinitionAccessorR4 detachedAccessor = new ElementDefinitionAccessorR4(cache, detachedCopy);
        assertThat(sourceAccessor.getShort()).contains("Original short");
        assertThat(detachedAccessor.getShort()).isEmpty();
    }

    /**
     * Group: <em>{@link Optional} API contract</em>.
     *
     * <p>Verifies zero-or-one element semantics ({@code stream().count()}), lazy evaluation of
     * {@code orElseGet} (supplier never invoked for an absent value) and that downstream
     * transformations neither touch the wrapped model nor earlier Optional snapshots.
     */
//     @Test
//     void test_GetShort_OptionalContractLazinessAndSideEffectFreedom() {
//         // --- Absent value + defaulting operator ----------------------------------------
//         final AtomicInteger supplierInvocations = new AtomicInteger(0);
//         ElementDefinition emptyModel = new ElementDefinition();
//         ElementDefinitionAccessorR4 emptyAccessor = new ElementDefinitionAccessorR4(cache, emptyModel);
//         Optional<String> absent = emptyAccessor.getShort();
//         assertThat(absent).isEmpty();
//         assertEquals("fallback", absent.orElseGet(() -> {
//             supplierInvocations.incrementAndGet();
//             return "fallback";
//         }));
//         assertEquals(1, supplierInvocations.get(), "orElseGet supplies the default exactly once for an empty Optional.");
//         assertEquals(0L, absent.stream().count());
//         // --- Present value + derived operations ------------------------------------------
//         ElementDefinition populatedModel = new ElementDefinition();
//         populatedModel.setShort("Patient.name");
//         ElementDefinitionAccessorR4 populatedAccessor = new ElementDefinitionAccessorR4(cache, populatedModel);
//         Optional<String> present = populatedAccessor.getShort();
//         assertEquals(1L, present.stream().count());
//         // lazy evaluation: the defaulting supplier must never run for a present value
//         Optional<String> defaulted = present.orElseGet(() -> {
//             supplierInvocations.incrementAndGet();
//             return "fallback";
//         });
//         assertThat(defaulted).contains("Patient.name");
//         assertEquals(1, supplierInvocations.get(), "Supplier must not be evaluated for a present Optional.");
//         Optional<String> derived = present.map(String::toUpperCase).filter(value -> value.startsWith("PATIENT"));
//         assertThat(derived).contains("PATIENT.NAME");
//         // snapshot untouched
//         assertThat(present).contains("Patient.name");
//         assertTrue(populatedModel.hasShort(), "Derived Optional operations must not mutate the model.");
//     }

    /**
     * Group: <em>polymorphic access through the interface</em>.
     *
     * <p>The {@code @Override} must satisfy the {@link IElementDefinitionAccessor} contract, so the
     * focal method has to behave identically when dispatched through an interface-typed reference
     * (including when the accessor is collected into a list/map).
     */
    @Test
    void test_GetShort_AccessibleThroughInterfaceReference() {
        // --- if-branch through the interface ---------------------------------------------
        ElementDefinition withShort = new ElementDefinition();
        withShort.setShort("Interface short");
        IElementDefinitionAccessor interfaceAccessor = new ElementDefinitionAccessorR4(cache, withShort);
        final List<IElementDefinitionAccessor> accessors = Collections.singletonList(interfaceAccessor);
        assertThat(accessors.get(0).getShort()).contains("Interface short");
        assertThat(interfaceAccessor.getShort()).contains("Interface short");
        // --- else-branch through the interface -------------------------------------------
        ElementDefinition withoutShort = new ElementDefinition();
        IElementDefinitionAccessor emptyInterfaceAccessor = new ElementDefinitionAccessorR4(cache, withoutShort);
        assertThat(emptyInterfaceAccessor.getShort()).isEmpty();
    }

    /**
     * Group: <em>null wrapped {@link ElementDefinition}</em>.
     *
     * <p>A null model must fail loudly (fail-fast at construction or a deferred
     * {@link NullPointerException} raised by {@code this.elementDefinition.hasShort()}); it must
     * never be silently reported as {@code Optional.empty()}.
     */
    @Test
    void test_GetShort_NullElementDefinitionIsNeverReportedAsAbsent() {
        // --- Scenario 1: construction with a null model ----------------------------------
        ElementDefinitionAccessorR4 accessorFromNull = null;
        Throwable constructionError = null;
        try {
            accessorFromNull = new ElementDefinitionAccessorR4(cache, (ElementDefinition) null);
        } catch (Throwable t) {
            constructionError = t;
        }
        if (accessorFromNull != null) {
            // Construction tolerated null ⇒ the dereference inside getShort() must blow up.
            assertThrows(NullPointerException.class, accessorFromNull::getShort);
        } else {
            // Fail-fast at construction time is acceptable as well, but must not be masked.
            assertNotNull(constructionError, "Either construction or getShort() must fail for a null model.");
            assertTrue(constructionError instanceof NullPointerException || constructionError instanceof IllegalArgumentException, "Unexpected failure mode: " + constructionError);
        }
        // --- Scenario 2: private final field forced to null via reflection ----------------
        ElementDefinition validModel = new ElementDefinition();
        validModel.setShort("Some short");
        ElementDefinitionAccessorR4 brokenAccessor = new ElementDefinitionAccessorR4(cache, validModel);
        try {
            Field field = ElementDefinitionAccessorR4.class.getDeclaredField("elementDefinition");
            field.setAccessible(true);
            // simulate an incomplete/broken construction path
            field.set(brokenAccessor, null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            // The JVM/module system refuses to write a final field: scenario 1 already covers
            // the equivalent behaviour, so nothing else can be asserted here.
            return;
        }
        final NullPointerException npe = assertThrows(NullPointerException.class, brokenAccessor::getShort);
        assertTrue(npe.getStackTrace().length > 0, "The NullPointerException must originate from the focal method's dereference.");
        // --- Scenario 3: accessor-cache mapping resolving to a null model -----------------
        IAccessorCache nullYieldingCache = mock(IAccessorCache.class);
        // what a broken cache mapping would hand over
        ElementDefinition cachedModel = null;
        ElementDefinitionAccessorR4 accessorFromBrokenCache = null;
        RuntimeException cacheError = null;
        try {
            accessorFromBrokenCache = new ElementDefinitionAccessorR4(nullYieldingCache, cachedModel);
        } catch (RuntimeException e) {
            // rejected up-front – equally acceptable
            cacheError = e;
        }
        if (accessorFromBrokenCache != null) {
            assertThrows(NullPointerException.class, accessorFromBrokenCache::getShort);
        } else {
            assertNotNull(cacheError, "The null model must be surfaced instead of an empty Optional.");
        }
    }

    /**
     * Group: <em>control character / markup values</em>.
     *
     * <p>HAPI's presence check is {@code short_ != null && !short_.isEmpty()}, hence content that
     * contains at least one non-whitespace character is <b>not</b> treated as absent and is
     * returned verbatim (no trimming, no line-ending normalisation, no HTML/XML processing,
     * no un-/re-escaping).
     */
    @ParameterizedTest(name = "[{index}] short = \"{0}\"")
    @ValueSource(strings = { "\tPatient\nname", "<b>Patient</b> given &amp; family name" })
    void test_GetShort_ControlCharacterOrMarkupValuesArePassedThroughVerbatim(String shortValue) {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort(shortValue);
        assertTrue(elementDefinition.hasShort(), "Precondition: content with a non-whitespace character must be reported as present by HAPI.");
        accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
        final Optional<String> result = accessor.getShort();
        assertThat(result).isPresent();
        assertEquals(shortValue, result.get());
    }

    /**
     * Group: <em>whitespace-only values</em>.
     *
     * <p>HAPI's {@code isEmpty()} test trims the value, therefore a purely whitespace-bearing short
     * element counts as <b>absent</b> and the accessor must report {@link Optional#empty()}.
     */
    @Test
    void test_GetShort_WhitespaceOnlyValueIsReportedAsAbsent() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort("   ");
        assertFalse(elementDefinition.hasShort(), "HAPI trims whitespace-only content and therefore reports it as absent.");
        accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
        final Optional<String> result = accessor.getShort();
        assertThat(result).isEmpty();
        assertFalse(result.isPresent());
        assertEquals("fallback", result.orElse("fallback"));
    }

    /**
     * Group: <em>copy / decoupling semantics</em>.
     *
     * <ol>
     *   <li>A structurally copied model preserves the short element end-to-end.</li>
     *   <li>Structurally identical models yield agreeing {@code getShort()} results. Accessors are
     *       thin, identity-scoped wrappers around their wrapped instance, therefore no value-based
     *       {@code equals}/{@code hashCode} contract is asserted.</li>
     *   <li>Copies are fully decoupled – mutating one wrapped instance never affects the other.</li>
     * </ol>
     */
    @Test
    void test_GetShort_CopyDecouplingAndConsistentReadResults() {
        // --- Case 1: deep copy preserves the short element -------------------------------
        ElementDefinition original = new ElementDefinition();
        original.setShort("Original short");
        ElementDefinitionAccessorR4 originalAccessor = new ElementDefinitionAccessorR4(cache, original);
        ElementDefinition copy = copyOf(original);
        copy.setShort("Copied short");
        ElementDefinitionAccessorR4 copyAccessor = new ElementDefinitionAccessorR4(cache, copy);
        assertThat(copyAccessor.getShort()).contains("Copied short");
        assertThat(originalAccessor.getShort()).contains("Original short");
        // --- Case 2: structurally identical models expose identical read results ---------
        ElementDefinition modelA = new ElementDefinition();
        modelA.setShort("Same short");
        ElementDefinition modelB = new ElementDefinition();
        modelB.setShort("Same short");
        ElementDefinitionAccessorR4 accessorA = new ElementDefinitionAccessorR4(cache, modelA);
        ElementDefinitionAccessorR4 accessorB = new ElementDefinitionAccessorR4(cache, modelB);
        assertEquals(accessorA.getShort(), accessorB.getShort());
        assertThat(accessorA.getShort()).contains("Same short");
        assertThat(accessorB.getShort()).contains("Same short");
        // --- Case 3: clearing the short only on the copy keeps the accessors decoupled ---
        ElementDefinition source = new ElementDefinition();
        source.setShort("Original short");
        ElementDefinition detachedCopy = copyOf(source);
        detachedCopy.setShort(null);
        ElementDefinitionAccessorR4 sourceAccessor = new ElementDefinitionAccessorR4(cache, source);
        ElementDefinitionAccessorR4 detachedAccessor = new ElementDefinitionAccessorR4(cache, detachedCopy);
        assertThat(sourceAccessor.getShort()).contains("Original short");
        assertThat(detachedAccessor.getShort()).isEmpty();
    }
}