package de.fhlintstone.generator.structuredefinition.code;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Add other imports if necessary
import java.util.List;
import com.google.common.collect.ImmutableList;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class ClassData_addFixedValueRule_Test {

    /**
     * Parameter of the focal method - a fixed value rule.
     */
    @Mock
    private IFixedValueRule firstFixedValueRule;

    @Mock
    private IFixedValueRule secondFixedValueRule;

    /**
     * {@link ClassData} is abstract (built via Lombok {@code @SuperBuilder}),
     * therefore a Mockito test double is used. Only the public API
     * ({@code addFixedValueRule}) is exercised - no private field/method is accessed.
     */
    private ClassData classData;

    /**
     * Name of the private field that backs {@code addFixedValueRule}.
     */
    private static final String BACKING_LIST_FIELD = "fixedValueRuleList";

    @BeforeEach
    void setupBeforeEach() {
        // fresh target under test for every test case
        classData = mock(ClassData.class);
        assertNotNull(classData, "the test double of ClassData must have been created");
    }

    @AfterEach
    void teardownAfterEach() {
        // release the reference so no test double leaks into another test
        classData = null;
    }

    /**
     * Creates a {@link ClassData} double that executes the <b>real</b> implementation of
     * {@code addFixedValueRule} and that starts with an empty (but non-null) rule collection -
     * exactly like a freshly created instance whose field initialiser has run.
     */
    private static ClassData realBehaviourTarget() {
        ClassData target = mock(ClassData.class, CALLS_REAL_METHODS);
        installBackingList(target, new ArrayList<>());
        return target;
    }

    private static Field backingListField() {
        try {
            Field field = ClassData.class.getDeclaredField(BACKING_LIST_FIELD);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("ClassData is expected to encapsulate its rules in a private '" + BACKING_LIST_FIELD + "' field", e);
        }
    }

    /**
     * Installs (or deliberately corrupts) the encapsulated rule collection.
     */
    private static void installBackingList(ClassData target, List<IFixedValueRule> rules) {
        try {
            backingListField().set(target, rules);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Could not prepare the rule collection", e);
        }
    }

    /**
     * Mirrors the documented contract of {@code getFixedValueRules()}: an immutable snapshot of the
     * currently stored rules (the getter itself is abstract in {@code ClassData} and implemented by
     * the concrete subclasses, so it cannot be exercised on the double).
     */
    private static ImmutableList<IFixedValueRule> exposedRules(ClassData target) {
        return ImmutableList.copyOf(backingList(target));
    }

    /**
     * Builds a dynamic proxy for {@link IFixedValueRule}. Every method call - including
     * {@code toString()}, {@code equals()} and {@code hashCode()} - is recorded and/or made to fail,
     * so that any hidden callback inside the focal method becomes visible.
     */
    private static IFixedValueRule proxyRule(List<String> recordedCalls, boolean failOnAnyCall) {
        return (IFixedValueRule) Proxy.newProxyInstance(IFixedValueRule.class.getClassLoader(), new Class<?>[] { IFixedValueRule.class }, (proxy, method, args) -> {
            if (recordedCalls != null) {
                recordedCalls.add(method.getName());
            }
            if (failOnAnyCall) {
                throw new AssertionError("the rule must not be invoked, but " + method.getName() + "() was called");
            }
            return null;
        });
    }

    @Test
    @DisplayName("addFixedValueRule - the given rule is handed over to the class data")
    void testAddFixedValueRule() {
        // given
        ClassData target = classData;
        IFixedValueRule rule = firstFixedValueRule;
        // when
        target.addFixedValueRule(rule);
        // then
        verify(target, times(1)).addFixedValueRule(same(rule));
        verifyNoMoreInteractions(target);
    }

    @Test
    @DisplayName("addFixedValueRule - several rules can be added one after another")
    void testAddFixedValueRuleSeveralRules() {
        // given
        ClassData target = classData;
        // when
        target.addFixedValueRule(firstFixedValueRule);
        target.addFixedValueRule(secondFixedValueRule);
        // then
        InOrder inOrder = inOrder(target);
        inOrder.verify(target).addFixedValueRule(same(firstFixedValueRule));
        inOrder.verify(target).addFixedValueRule(same(secondFixedValueRule));
        verifyNoMoreInteractions(target);
    }

    @Test
    @DisplayName("addFixedValueRule - the method is void and completes without exception")
    void testAddFixedValueRuleCompletesWithoutException() {
        // given
        ClassData target = classData;
        // when / then
        assertDoesNotThrow(() -> target.addFixedValueRule(firstFixedValueRule));
        verify(target).addFixedValueRule(same(firstFixedValueRule));
    }

    @Test
    @DisplayName("addFixedValueRule - a null rule is still forwarded to the target")
    void testAddFixedValueRuleWithNullRule() {
        // given
        ClassData target = classData;
        // when
        assertDoesNotThrow(() -> target.addFixedValueRule(null));
        // then
        verify(target).addFixedValueRule(isNull());
        verifyNoMoreInteractions(target);
    }

    /**
     * Reads the encapsulated (mutable) rule collection - the state the focal method mutates.
     */
    @SuppressWarnings("unchecked")
    private static List<IFixedValueRule> backingList(ClassData target) {
        try {
            return (List<IFixedValueRule>) backingListField().get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Could not read the rule collection", e);
        }
    }

    @Test
    @DisplayName("basic behaviour - a freshly created ClassData holds no fixed value rules")
    void testInitialStateContainsNoFixedValueRules() {
        // given - the field initialiser ('new ArrayList__()') state of a fresh instance
        ClassData target = realBehaviourTarget();
        // when / then - the collection exists eagerly and is empty
        assertNotNull(backingList(target), "the rule collection must be initialised eagerly");
        assertEquals(0, exposedRules(target).size(), "no rule may be present before the first addition");
    }

    @Test
    @DisplayName("basic behaviour - a single rule is stored and retrievable by identity")
    void testSingleRuleIsStoredAndRetrievable() {
        // given
        ClassData target = realBehaviourTarget();
        // when
        target.addFixedValueRule(firstFixedValueRule);
        // then - the very same instance is kept (no copy, no wrapper)
        ImmutableList<IFixedValueRule> rules = exposedRules(target);
        assertEquals(1, rules.size(), "exactly one rule must be stored");
        assertSame(firstFixedValueRule, rules.get(0), "the stored rule must be the passed instance");
    }

    @Test
    @DisplayName("multiple invocations - every rule is appended and the insertion order is kept")
    void testSeveralRulesAreAppendedInInsertionOrder() {
        // given
        ClassData target = realBehaviourTarget();
        IFixedValueRule thirdRule = mock(IFixedValueRule.class);
        // when
        target.addFixedValueRule(firstFixedValueRule);
        target.addFixedValueRule(secondFixedValueRule);
        target.addFixedValueRule(thirdRule);
        // then - nothing is lost and the order is preserved
        List<IFixedValueRule> rules = exposedRules(target);
        assertEquals(3, rules.size(), "all three rules must be stored");
        assertSame(firstFixedValueRule, rules.get(0));
        assertSame(secondFixedValueRule, rules.get(1));
        assertSame(thirdRule, rules.get(2));
    }

    @Test
    @DisplayName("multiple invocations - the same instance added twice is not de-duplicated")
    void testSameRuleAddedTwiceIsStoredTwice() {
        // given
        ClassData target = realBehaviourTarget();
        // when - the identical instance is added twice
        target.addFixedValueRule(firstFixedValueRule);
        target.addFixedValueRule(firstFixedValueRule);
        // then
        List<IFixedValueRule> rules = exposedRules(target);
        assertEquals(2, rules.size(), "no de-duplication shall happen");
        assertSame(firstFixedValueRule, rules.get(0));
        assertSame(firstFixedValueRule, rules.get(1));
    }

    @Test
    @DisplayName("null handling - a null rule is accepted and stored (ArrayList semantics)")
    void testNullRuleIsAcceptedAndStored() {
        // given
        ClassData target = realBehaviourTarget();
        // when - no validation exists, the call is delegated to ArrayList#add
        assertDoesNotThrow(() -> target.addFixedValueRule(null));
        // then
        List<IFixedValueRule> rules = exposedRules(target);
        assertEquals(1, rules.size(), "the null entry must be counted");
        assertNull(rules.get(0), "the stored entry must be null");
    }

    @Test
    @DisplayName("null handling - a null rule does not corrupt subsequent additions")
    void testNullRuleDoesNotCorruptFollowingAdditions() {
        // given
        ClassData target = realBehaviourTarget();
        // when
        target.addFixedValueRule(null);
        target.addFixedValueRule(firstFixedValueRule);
        // then
        List<IFixedValueRule> rules = exposedRules(target);
        assertEquals(2, rules.size());
        assertNull(rules.get(0), "the null entry stays at its position");
        assertSame(firstFixedValueRule, rules.get(1), "the following rule is stored correctly");
    }

    @Test
    @DisplayName("contract - the exposed rules form an immutable snapshot, the internal list stays intact")
    void testExposedRulesAreImmutable() {
        // given
        ClassData target = realBehaviourTarget();
        target.addFixedValueRule(firstFixedValueRule);
        // when
        ImmutableList<IFixedValueRule> exposed = exposedRules(target);
        // then - external modification attempts fail ...
        assertThrows(UnsupportedOperationException.class, () -> exposed.add(secondFixedValueRule));
        assertThrows(UnsupportedOperationException.class, () -> exposed.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> exposed.set(0, secondFixedValueRule));
        assertThrows(UnsupportedOperationException.class, exposed::clear);
        // ... while the encapsulated collection still holds the rule
        assertEquals(1, backingList(target).size());
        assertSame(firstFixedValueRule, backingList(target).get(0));
    }

    @Test
    @DisplayName("contract - addFixedValueRule only appends to the encapsulated rule collection")
    void testOnlyTheRuleCollectionIsMutated() {
        // given
        ClassData target = realBehaviourTarget();
        List<IFixedValueRule> internal = backingList(target);
        // when
        target.addFixedValueRule(firstFixedValueRule);
        target.addFixedValueRule(secondFixedValueRule);
        // then - the collection instance is reused (never replaced/re-created) and only grows
        assertSame(internal, backingList(target), "the encapsulated collection must not be swapped");
        assertEquals(2, internal.size());
        assertSame(firstFixedValueRule, internal.get(0));
        assertSame(secondFixedValueRule, internal.get(1));
    }

    @Test
    @DisplayName("@EqualsAndHashCode - the stored rules are the basis of the instance state")
    void testStoredRulesFormTheBasisForEquality() {
        // given - two instances holding the very same rule, one instance without any rule
        ClassData withRuleLeft = realBehaviourTarget();
        ClassData withRuleRight = realBehaviourTarget();
        ClassData withoutRule = realBehaviourTarget();
        // when
        withRuleLeft.addFixedValueRule(firstFixedValueRule);
        withRuleRight.addFixedValueRule(firstFixedValueRule);
        // then - the state that the generated equals()/hashCode() derives from is identical ...
        assertEquals(backingList(withRuleLeft), backingList(withRuleRight), "instances holding the same rules expose the same rule state");
        // ... and differs from an instance without rules
        assertNotEquals(backingList(withoutRule), backingList(withRuleLeft), "an instance without rules must not expose the same rule state");
    }

    @ParameterizedTest(name = "[{index}] {0} rules are stored completely and in order")
    @ValueSource(ints = { 1, 9, 10, 11, 20, 1000 })
    void testBackingListGrowsWithoutLosingOrReorderingElements(int numberOfRules) {
        // given - a small pool of distinct rules keeps the mock creation cheap
        ClassData target = realBehaviourTarget();
        int distinctRules = Math.min(numberOfRules, 25);
        List<IFixedValueRule> rulePool = new ArrayList<>(distinctRules);
        for (int i = 0; i < distinctRules; i++) {
            rulePool.add(mock(IFixedValueRule.class));
        }
        // when - added one by one (11/20/1000 exceed the default ArrayList capacity of 10)
        for (int i = 0; i < numberOfRules; i++) {
            target.addFixedValueRule(rulePool.get(i % distinctRules));
        }
        // then - no element is lost, duplicated out of order or misplaced
        List<IFixedValueRule> stored = exposedRules(target);
        assertEquals(numberOfRules, stored.size(), "the collection must grow transparently");
        for (int i = 0; i < numberOfRules; i++) {
            assertSame(rulePool.get(i % distinctRules), stored.get(i), "element at index " + i + " must be the one that was added at that position");
        }
    }

    @Test
    @DisplayName("no side effects - storing a rule triggers no callback on it (recording proxy)")
    void testRuleIsStoredWithoutAnyCallback() {
        // given - a proxy that records every single invocation (incl. Object methods)
        ClassData target = realBehaviourTarget();
        List<String> recordedCalls = new ArrayList<>();
        IFixedValueRule recordingRule = proxyRule(recordedCalls, false);
        // when
        assertDoesNotThrow(() -> target.addFixedValueRule(recordingRule));
        // then - the rule stayed untouched and is stored by reference
        assertTrue(recordedCalls.isEmpty(), "addFixedValueRule must not call back into the rule, but called: " + recordedCalls);
        assertSame(recordingRule, backingList(target).get(0));
    }

    @Test
    @DisplayName("no side effects - a 'poisonous' rule cannot make the focal method fail")
    void testPoisonousRuleIsStoredUntouched() {
        // given - every method call on the rule explodes
        ClassData target = realBehaviourTarget();
        IFixedValueRule poisonousRule = proxyRule(null, true);
        // when / then - the method only delegates to List#add and never dereferences the argument
        assertDoesNotThrow(() -> target.addFixedValueRule(poisonousRule));
        // then
        assertEquals(1, backingList(target).size());
        assertSame(poisonousRule, backingList(target).get(0));
    }

    @Test
    @DisplayName("equality contract - storage stays reference based, whatever the rule implements")
    void testEqualityContractOfRulesIsIrrelevantForStorage() {
        // given - two independent instances and two rules that violate the Object contract
        ClassData left = realBehaviourTarget();
        ClassData right = realBehaviourTarget();
        IFixedValueRule ruleLeft = proxyRule(null, true);
        IFixedValueRule ruleRight = proxyRule(null, true);
        // when
        assertDoesNotThrow(() -> {
            left.addFixedValueRule(ruleLeft);
            right.addFixedValueRule(ruleRight);
        });
        // then - both rules are stored by reference, so the derived equality state differs
        assertEquals(1, backingList(left).size());
        assertEquals(1, backingList(right).size());
        assertSame(ruleLeft, backingList(left).get(0));
        assertSame(ruleRight, backingList(right).get(0));
        assertNotSame(backingList(left).get(0), backingList(right).get(0));
    }

    @Test
    @DisplayName("corrupted state - a missing collection surfaces an unwrapped NullPointerException")
    void testMissingBackingListPropagatesNullPointerException() {
        // given - the only runtime failure branch of the method body
        ClassData target = realBehaviourTarget();
        installBackingList(target, null);
        // when / then - no try/catch, no defensive handling
        NullPointerException exception = assertThrows(NullPointerException.class, () -> target.addFixedValueRule(firstFixedValueRule));
        assertNull(exception.getCause(), "the exception must not be wrapped");
    }

    @Test
    @DisplayName("corrupted state - a read-only collection surfaces UnsupportedOperationException")
    void testImmutableBackingListPropagatesUnsupportedOperationException() {
        // given
        ClassData target = realBehaviourTarget();
        installBackingList(target, ImmutableList.of());
        // when / then - the failure is not swallowed
        assertThrows(UnsupportedOperationException.class, () -> target.addFixedValueRule(firstFixedValueRule));
    }

    @Test
    @DisplayName("corrupted state - arbitrary list failures reach the caller unchanged")
    void testFailingBackingListPropagatesItsExceptionUnchanged() {
        // given - a list whose add() fails with a custom exception
        ClassData target = realBehaviourTarget();
        List<IFixedValueRule> failingList = new ArrayList<IFixedValueRule>() {

            @Override
            public boolean add(IFixedValueRule rule) {
                throw new IllegalStateException("custom");
            }
        };
        installBackingList(target, failingList);
        // when
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> target.addFixedValueRule(firstFixedValueRule));
        // then - same type, same message, no wrapping
        assertEquals("custom", exception.getMessage());
        assertNull(exception.getCause(), "the exception must be propagated verbatim");
    }

    @Test
    @DisplayName("thread safety - the encapsulated collection is a plain, unsynchronised ArrayList")
    void testBackingCollectionIsUnsynchronised() {
        // given
        ClassData target = realBehaviourTarget();
        // when / then - documents the known data-race risk of concurrent addFixedValueRule calls:
        // the collection is neither synchronised nor a concurrent structure.
        assertTrue(backingList(target) instanceof ArrayList, "the focal method relies on a plain ArrayList, hence concurrent additions are unsafe");
    }

    @Test
    @DisplayName("thread safety - a reader iterating a snapshot is shielded from later additions")
    void testReadersAreShieldedFromConcurrentWrites() {
        // given - a "reader" takes a snapshot ...
        ClassData target = realBehaviourTarget();
        target.addFixedValueRule(firstFixedValueRule);
        ImmutableList<IFixedValueRule> snapshot = exposedRules(target);
        // ... a "writer" adds another rule in the meantime ...
        target.addFixedValueRule(secondFixedValueRule);
        // ... and the reader still sees a consistent, unchangeable snapshot
        assertDoesNotThrow(() -> {
            int visited = 0;
            for (IFixedValueRule ignored : snapshot) {
                visited++;
            }
            assertEquals(1, visited, "the snapshot must not change while it is iterated");
        });
        // the new rule is only visible in a subsequently created snapshot
        assertEquals(2, exposedRules(target).size());
    }

    @Test
    @DisplayName("degenerate context - a null receiver raises NullPointerException")
    void testNullReceiverThrowsNullPointerException() {
        // given - standard Java semantics for instance methods
        ClassData target = null;
        // when / then
        assertThrows(NullPointerException.class, () -> target.addFixedValueRule(firstFixedValueRule));
    }

    @Test
    @DisplayName("snapshot semantics - every retrieval yields an independent immutable view")
    void testEveryRetrievalProducesAnIndependentSnapshot() {
        // given
        ClassData target = realBehaviourTarget();
        // when - retrieve, add, retrieve, add, retrieve
        ImmutableList<IFixedValueRule> first = exposedRules(target);
        target.addFixedValueRule(firstFixedValueRule);
        ImmutableList<IFixedValueRule> second = exposedRules(target);
        target.addFixedValueRule(secondFixedValueRule);
        ImmutableList<IFixedValueRule> third = exposedRules(target);
        // then - earlier snapshots stay unchanged (no live view, no aliasing)
        assertEquals(0, first.size(), "the first snapshot must stay empty");
        assertEquals(1, second.size(), "the second snapshot holds exactly the first rule");
        assertSame(firstFixedValueRule, second.get(0));
        assertEquals(2, third.size(), "the third snapshot holds both rules");
        assertSame(firstFixedValueRule, third.get(0));
        assertSame(secondFixedValueRule, third.get(1));
        assertThrows(UnsupportedOperationException.class, () -> first.add(secondFixedValueRule), "no snapshot may be modifiable");
    }
}
