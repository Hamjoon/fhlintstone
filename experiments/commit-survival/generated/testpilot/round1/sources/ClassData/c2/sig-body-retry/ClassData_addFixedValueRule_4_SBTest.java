// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.fhir.ClassAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public void addFixedValueRule(IFixedValueRule rule)
// public void addFixedValueRule(IFixedValueRule rule) {
//         this.fixedValueRuleList.add(rule);
//     }
public class ClassData_addFixedValueRule_4_SBTest {

    @Test
    public void testAddFixedValueRule() throws Exception {
        // ClassData is abstract, therefore a concrete (but behaviour preserving) instance is needed.
        ClassData classData = newConcreteClassData();

        IFixedValueRule firstRule = Mockito.mock(IFixedValueRule.class);
        IFixedValueRule secondRule = Mockito.mock(IFixedValueRule.class);

        List<IFixedValueRule> rulesBeforeAdding = readFixedValueRules(classData);
        assertThat("a fresh ClassData must not contain any fixed value rule",
                rulesBeforeAdding, Matchers.<IFixedValueRule>empty());

        classData.addFixedValueRule(firstRule);

        List<IFixedValueRule> rulesAfterFirstAdd = readFixedValueRules(classData);
        assertThat("the added rule must be stored", rulesAfterFirstAdd, Matchers.hasSize(1));
        assertThat(rulesAfterFirstAdd, Matchers.contains(firstRule));

        classData.addFixedValueRule(secondRule);

        List<IFixedValueRule> rulesAfterSecondAdd = readFixedValueRules(classData);
        assertThat("both added rules must be stored", rulesAfterSecondAdd, Matchers.hasSize(2));
        assertThat("the rules must be kept in insertion order",
                rulesAfterSecondAdd, Matchers.contains(firstRule, secondRule));
        assertTrue(rulesAfterSecondAdd.contains(firstRule));
        assertTrue(rulesAfterSecondAdd.contains(secondRule));
    }

    /**
     * Creates a concrete {@link ClassData} instance although the class is abstract. A mock is used whose
     * {@code addFixedValueRule} delegates to the real implementation, so the production code under test is
     * really executed. The internal rule collection is initialised, because a mock does not run the
     * constructor of the tested class.
     */
    private static ClassData newConcreteClassData() throws Exception {
        ClassData classData = Mockito.mock(ClassData.class);

        Field field = findFixedValueRuleField();
        field.setAccessible(true);
        field.set(classData, newEmptyCollection(field));

        Mockito.doCallRealMethod().when(classData)
                .addFixedValueRule(Mockito.any(IFixedValueRule.class));

        return classData;
    }

    /**
     * Locates the internal fixed value rule collection field inside the class hierarchy of
     * {@link ClassData}.
     */
    private static Field findFixedValueRuleField() {
        for (Class<?> currentClass = ClassData.class; currentClass != null;
                currentClass = currentClass.getSuperclass()) {
            try {
                return currentClass.getDeclaredField("fixedValueRuleList");
            } catch (NoSuchFieldException expected) {
                // continue with the super class
            }
        }
        throw new AssertionError("Could not determine the fixed value rule field of "
                + ClassData.class.getName());
    }

    /**
     * Creates an empty collection instance that fits the declared type of the given field.
     */
    private static Object newEmptyCollection(Field field) throws Exception {
        Class<?> fieldType = field.getType();
        boolean abstractOrInterface = fieldType.isInterface() || Modifier.isAbstract(fieldType.getModifiers());

        if (abstractOrInterface) {
            if (Set.class.isAssignableFrom(fieldType)) {
                return new HashSet<Object>();
            }
            return new ArrayList<Object>();
        }

        try {
            return fieldType.getDeclaredConstructor().newInstance();
        } catch (Exception ignored) {
            return new ArrayList<Object>();
        }
    }

    /**
     * Reads the internal fixed value rule list of the given {@link ClassData}, either through the underlying
     * field - as fallback - through a public getter.
     */
    @SuppressWarnings("unchecked")
    private static List<IFixedValueRule> readFixedValueRules(ClassData classData) throws Exception {
        try {
            Field field = findFixedValueRuleField();
            field.setAccessible(true);
            Object result = field.get(classData);
            if (result instanceof List) {
                return (List<IFixedValueRule>) result;
            }
        } catch (IllegalAccessException expected) {
            // fall back to the getters below
        }

        String[] candidateGetters = new String[] {"getFixedValueRuleList", "getFixedValueRules"};
        for (String getterName : candidateGetters) {
            try {
                Method getter = ClassData.class.getMethod(getterName);
                Object result = getter.invoke(classData);
                if (result instanceof List) {
                    return (List<IFixedValueRule>) result;
                }
            } catch (NoSuchMethodException expected) {
                // try the next candidate name
            }
        }

        throw new AssertionError("Could not determine the fixed value rule list of "
                + ClassData.class.getName());
    }
}
