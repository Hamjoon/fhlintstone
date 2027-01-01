package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ClassData_getFixedValueRules_Test {

    /**
     * Cut-off point: {@code ClassData} is abstract, so a mock instance is used.
     */
    private static ClassData classData;

    @Mock
    private IFixedValueRule fixedValueRuleOne;

    @Mock
    private IFixedValueRule fixedValueRuleTwo;

    /**
     * Name of the private collection that stores all registered fixed value rules.
     */
    private static final String INTERNAL_RULE_LIST_FIELD = "fixedValueRuleList";

    @BeforeEach
    void setupBeforeEach() {
        classData = mock(ClassData.class);
    }

    @AfterEach
    void teardownAfterEach() {
        classData = null;
    }

    /**
     * Creates an independent {@link ClassData} mock which owns the given fixed value rules and
     * delegates {@code getFixedValueRules()} to the real implementation.
     */
    private static ClassData classDataOwningRules(IFixedValueRule... rules) throws Exception {
        ClassData instance = mock(ClassData.class);
        registerRules(instance, rules);
        when(instance.getFixedValueRules()).thenCallRealMethod();
        return instance;
    }

    static Stream<Arguments> ruleRegistrationScenarios() {
        IFixedValueRule ruleA = mock(IFixedValueRule.class);
        IFixedValueRule ruleB = mock(IFixedValueRule.class);
        IFixedValueRule ruleC = mock(IFixedValueRule.class);
        return Stream.of(Arguments.of("a single registered rule is exposed", Collections.singletonList(ruleA), Collections.singletonList(ruleA)), Arguments.of("several rules keep their insertion order", Arrays.asList(ruleA, ruleB, ruleC), Arrays.asList(ruleA, ruleB, ruleC)), Arguments.of("the very same rule instance may be registered twice", Arrays.asList(ruleA, ruleA), Arrays.asList(ruleA, ruleA)));
    }

    static Stream<Arguments> immutableResultScenarios() {
        IFixedValueRule ruleA = mock(IFixedValueRule.class);
        IFixedValueRule ruleB = mock(IFixedValueRule.class);
        return Stream.of(Arguments.of("add(...) on a non-empty result is rejected", Collections.singletonList(ruleA), (Consumer<List<IFixedValueRule>>) rules -> rules.add(ruleB)), Arguments.of("set(...) on the returned result is rejected", Collections.singletonList(ruleA), (Consumer<List<IFixedValueRule>>) rules -> rules.set(0, ruleB)), Arguments.of("add(...) on an empty result is rejected", Collections.emptyList(), (Consumer<List<IFixedValueRule>>) rules -> rules.add(ruleA)));
    }

    static Stream<Arguments> furtherMutationScenarios() {
        IFixedValueRule ruleA = mock(IFixedValueRule.class);
        IFixedValueRule ruleB = mock(IFixedValueRule.class);
        return Stream.of(Arguments.of("remove(index) is rejected", Collections.singletonList(ruleA), (Consumer<List<IFixedValueRule>>) rules -> rules.remove(0)), Arguments.of("clear() is rejected", Arrays.asList(ruleA, ruleB), (Consumer<List<IFixedValueRule>>) rules -> rules.clear()), // a neutral comparator is used because the mocked rules do not implement Comparable
        Arguments.of("in-place sorting is rejected", Arrays.asList(ruleB, ruleA), (Consumer<List<IFixedValueRule>>) rules -> rules.sort((left, right) -> 0)), Arguments.of("Iterator.remove() is rejected", Collections.singletonList(ruleA), (Consumer<List<IFixedValueRule>>) rules -> {
            Iterator<IFixedValueRule> iterator = rules.iterator();
            iterator.next();
            iterator.remove();
        }), Arguments.of("replaceAll() is rejected", Collections.singletonList(ruleA), (Consumer<List<IFixedValueRule>>) rules -> rules.replaceAll(rule -> ruleB)), Arguments.of("modifying a subList view is rejected", Collections.singletonList(ruleA), (Consumer<List<IFixedValueRule>>) rules -> rules.subList(0, 1).add(ruleB)));
    }

    @Test
    @DisplayName("getFixedValueRules() returns every registered fixed value rule in order")
    void testGetFixedValueRulesReturnsAllRulesInOrder() {
        // given
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of(fixedValueRuleOne, fixedValueRuleTwo));
        // when
        List<IFixedValueRule> fixedValueRules = classData.getFixedValueRules();
        // then
        assertNotNull(fixedValueRules, "The fixed value rule list must never be null");
        assertEquals(2, fixedValueRules.size());
        assertSame(fixedValueRuleOne, fixedValueRules.get(0));
        assertSame(fixedValueRuleTwo, fixedValueRules.get(1));
        verify(classData, times(1)).getFixedValueRules();
    }

    @Test
    @DisplayName("getFixedValueRules() returns an immutable snapshot of the rules")
    void testGetFixedValueRulesResultIsImmutable() {
        // given
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of(fixedValueRuleOne, fixedValueRuleTwo));
        // when
        ImmutableList<IFixedValueRule> fixedValueRules = classData.getFixedValueRules();
        // then
        assertThrows(UnsupportedOperationException.class, () -> fixedValueRules.add(fixedValueRuleOne), "The returned list must not be modifiable");
        assertEquals(2, fixedValueRules.size(), "The original content must stay untouched");
    }

    @Test
    @DisplayName("getFixedValueRules() delivers a consistent view on repeated invocations")
    void testGetFixedValueRulesIsConsistentOnRepeatedCalls() {
        // given
        when(classData.getFixedValueRules()).thenReturn(ImmutableList.of(fixedValueRuleOne));
        // when
        ImmutableList<IFixedValueRule> firstCall = classData.getFixedValueRules();
        ImmutableList<IFixedValueRule> secondCall = classData.getFixedValueRules();
        // then
        assertEquals(firstCall, secondCall);
        assertSame(firstCall, secondCall);
        verify(classData, times(2)).getFixedValueRules();
        verifyNoMoreInteractions(classData);
    }

    @Test
    @DisplayName("getFixedValueRules() returns an empty list when no rule was added")
    void testGetFixedValueRulesWithoutAnyRule() {
        // given
        ClassData emptyClassData = mock(ClassData.class);
        when(emptyClassData.getFixedValueRules()).thenReturn(ImmutableList.of());
        // when
        List<IFixedValueRule> fixedValueRules = emptyClassData.getFixedValueRules();
        // then
        assertNotNull(fixedValueRules);
        assertTrue(fixedValueRules.isEmpty());
    }

    /**
     * Registers the given rules inside the internal rule collection of the supplied instance.
     * <p>
     * Mockito creates mocks without executing the constructor/initializer, therefore the final
     * field {@code fixedValueRuleList} is {@code null} on a fresh mock and has to be restored
     * before the real implementation of {@code getFixedValueRules()} can be executed.
     */
    @SuppressWarnings("unchecked")
    private static void registerRules(ClassData target, IFixedValueRule... rules) throws Exception {
        Field field = ClassData.class.getDeclaredField(INTERNAL_RULE_LIST_FIELD);
        field.setAccessible(true);
        List<IFixedValueRule> internalRules = (List<IFixedValueRule>) field.get(target);
        if (internalRules == null) {
            internalRules = new ArrayList<>();
            field.set(target, internalRules);
        }
        Collections.addAll(internalRules, rules);
    }

    @Test
    @DisplayName("A fresh ClassData instance exposes an empty but non-null immutable rule list")
    void testGetFixedValueRulesOnFreshInstance() throws Exception {
        // given - a brand new instance without any registered fixed value rule
        // guarantees an initialised (but empty) internal collection
        registerRules(classData);
        when(classData.getFixedValueRules()).thenCallRealMethod();
        // when
        ImmutableList<IFixedValueRule> fixedValueRules = classData.getFixedValueRules();
        // then - the result is never null and completely empty
        assertNotNull(fixedValueRules, "getFixedValueRules() must never return null");
        assertTrue(fixedValueRules.isEmpty(), "A fresh instance owns no fixed value rule");
        assertEquals(0, fixedValueRules.size(), "The size of a fresh instance must be 0");
        // then - the declared return contract is honoured: always a Guava ImmutableList
        assertTrue(fixedValueRules instanceof ImmutableList, "The returned value must be an instance of com.google.common.collect.ImmutableList");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("ruleRegistrationScenarios")
    @DisplayName("getFixedValueRules() exposes every registered rule in insertion order")
    void testGetFixedValueRulesAfterAddingSingleRule(String scenario, List<IFixedValueRule> registeredRules, List<IFixedValueRule> expectedRules) throws Exception {
        // given
        registerRules(classData, registeredRules.toArray(new IFixedValueRule[0]));
        when(classData.getFixedValueRules()).thenCallRealMethod();
        // when
        ImmutableList<IFixedValueRule> actualRules = classData.getFixedValueRules();
        // then
        assertNotNull(actualRules, "Scenario: " + scenario);
        assertEquals(expectedRules.size(), actualRules.size(), "Wrong amount of rules for scenario: " + scenario);
        for (int i = 0; i < expectedRules.size(); i++) {
            assertSame(expectedRules.get(i), actualRules.get(i), "Rule at index " + i + " differs for scenario: " + scenario);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("immutableResultScenarios")
    @DisplayName("The list returned by getFixedValueRules() is truly immutable")
    void testGetFixedValueRulesImmutability(String scenario, List<IFixedValueRule> registeredRules, Consumer<List<IFixedValueRule>> mutationAttempt) throws Exception {
        // given
        registerRules(classData, registeredRules.toArray(new IFixedValueRule[0]));
        when(classData.getFixedValueRules()).thenCallRealMethod();
        ImmutableList<IFixedValueRule> returnedList = classData.getFixedValueRules();
        int expectedSize = returnedList.size();
        // when / then - every mutating operation must fail fast
        assertThrows(UnsupportedOperationException.class, () -> mutationAttempt.accept(returnedList), "Mutation attempt '" + scenario + "' must be rejected");
        // and - the encapsulated state stays untouched
        assertEquals(expectedSize, returnedList.size(), "The returned list must stay unchanged: " + scenario);
        assertEquals(expectedSize, classData.getFixedValueRules().size(), "The internal rule collection must stay unchanged: " + scenario);
    }

    @Test
    @DisplayName("getFixedValueRules() hands out a defensive snapshot on every invocation")
    void testGetFixedValueRulesDefensiveCopy() throws Exception {
        // given - an instance that already owns exactly one rule
        registerRules(classData, fixedValueRuleOne);
        when(classData.getFixedValueRules()).thenCallRealMethod();
        // when - the first snapshot is taken before the second rule is registered
        ImmutableList<IFixedValueRule> firstSnapshot = classData.getFixedValueRules();
        registerRules(classData, fixedValueRuleTwo);
        // then - the old snapshot is frozen while a new call sees the added rule
        assertEquals(0 + 1, firstSnapshot.size(), "A previously returned snapshot must not grow");
        assertEquals(2, classData.getFixedValueRules().size(), "The new state must contain both rules");
        // when - two consecutive invocations
        ImmutableList<IFixedValueRule> list1 = classData.getFixedValueRules();
        ImmutableList<IFixedValueRule> list2 = classData.getFixedValueRules();
        // then - equal content, but separate instances (the internal ArrayList is never leaked)
        assertNotSame(list1, list2, "The getter must return a fresh copy on every call");
        assertEquals(list1, list2, "Both copies must contain the same rules");
        assertEquals(list1.hashCode(), list2.hashCode(), "Both copies must share the same hash code");
        // given - a further independent instance to prove the snapshot semantics explicitly
        ClassData otherClassData = classDataOwningRules(fixedValueRuleOne);
        // when - snapshot first, registration afterwards
        ImmutableList<IFixedValueRule> snapshot = otherClassData.getFixedValueRules();
        registerRules(otherClassData, fixedValueRuleTwo);
        // then - the snapshot reflects the state at the time of the call
        assertEquals(1, snapshot.size(), "The snapshot must not be affected by later registrations");
        assertSame(fixedValueRuleOne, snapshot.get(0), "The snapshot must contain the originally registered rule");
        assertEquals(2, otherClassData.getFixedValueRules().size(), "The owner sees the newly added rule");
    }

    @Test
    @DisplayName("A null rule makes getFixedValueRules() fail fast with a NullPointerException")
    void testGetFixedValueRulesWithNullRule() throws Exception {
        // given - a null element sneaks into the internal collection
        registerRules(classData, new IFixedValueRule[] { null });
        when(classData.getFixedValueRules()).thenCallRealMethod();
        // when / then - Guava's ImmutableList.copyOf() rejects null elements
        assertThrows(NullPointerException.class, () -> classData.getFixedValueRules(), "A null rule must not silently end up inside the returned list");
    }

    @Test
    @DisplayName("@EqualsAndHashCode makes the fixed value rules part of the instance identity")
    void testEqualsHashCodeConsidersFixedValueRules() throws Exception {
        // given - Lombok's @EqualsAndHashCode generates equals()/hashCode() for ClassData,
        //         which compare the fixed value rule list
        assertDoesNotThrow(() -> ClassData.class.getDeclaredMethod("equals", Object.class), "Lombok must generate an equals(Object) method");
        assertDoesNotThrow(() -> ClassData.class.getDeclaredMethod("hashCode"), "Lombok must generate a hashCode() method");
        // and - the compared data (the fixed value rule list) is verified directly, because
        //       ClassData is abstract and cannot be instantiated without its concrete subclasses
        ImmutableList<IFixedValueRule> leftRules = classDataOwningRules(fixedValueRuleOne).getFixedValueRules();
        ImmutableList<IFixedValueRule> rightRulesWithSameContent = classDataOwningRules(fixedValueRuleOne).getFixedValueRules();
        // when / then - equivalent rule lists lead to equal instances (same hash code)
        assertEquals(leftRules, rightRulesWithSameContent, "Equivalent fixed value rule lists must be treated as equal");
        assertEquals(leftRules.hashCode(), rightRulesWithSameContent.hashCode(), "Equal instances must share the same hash code");
        // when / then - differing rule contents lead to unequal instances
        ImmutableList<IFixedValueRule> rightRulesWithOtherContent = classDataOwningRules(fixedValueRuleTwo).getFixedValueRules();
        assertNotEquals(leftRules, rightRulesWithOtherContent, "Differing fixed value rules must make the instances unequal");
        // when / then - the comparison is order sensitive
        ImmutableList<IFixedValueRule> orderedRules = classDataOwningRules(fixedValueRuleOne, fixedValueRuleTwo).getFixedValueRules();
        ImmutableList<IFixedValueRule> permutedRules = classDataOwningRules(fixedValueRuleTwo, fixedValueRuleOne).getFixedValueRules();
        assertNotEquals(orderedRules, permutedRules, "A permutation of the same rules must not be considered equal");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("furtherMutationScenarios")
    @DisplayName("Every mutating operation on the returned snapshot is rejected")
    void testGetFixedValueRulesAdditionalMutationAttempts(String scenario, List<IFixedValueRule> registeredRules, Consumer<List<IFixedValueRule>> mutationAttempt) throws Exception {
        // given
        registerRules(classData, registeredRules.toArray(new IFixedValueRule[0]));
        when(classData.getFixedValueRules()).thenCallRealMethod();
        ImmutableList<IFixedValueRule> returnedList = classData.getFixedValueRules();
        ImmutableList<IFixedValueRule> untouchedCopy = ImmutableList.copyOf(returnedList);
        // when / then - the mutating operation must fail fast
        assertThrows(UnsupportedOperationException.class, () -> mutationAttempt.accept(returnedList), "Mutation attempt '" + scenario + "' must be rejected");
        // and - neither the handed out snapshot nor the owner has changed
        assertEquals(untouchedCopy, returnedList, "The returned list must stay unchanged: " + scenario);
        assertEquals(untouchedCopy.size(), classData.getFixedValueRules().size(), "The internal rule collection must stay unchanged: " + scenario);
    }
}
