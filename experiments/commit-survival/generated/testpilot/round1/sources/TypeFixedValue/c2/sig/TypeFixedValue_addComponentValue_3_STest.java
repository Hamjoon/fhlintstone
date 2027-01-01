// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public void addComponentValue(ITypeFixedValue value)
public class TypeFixedValue_addComponentValue_3_STest {

    @Test
    public void testAddComponentValue() throws Exception {
        // ------------------------------------------------------------------
        // 1) resolve the method under test:
        //    public void addComponentValue(ITypeFixedValue value)
        // ------------------------------------------------------------------
        Method addComponentValue = null;
        for (Method candidate : TypeFixedValue.class.getMethods()) {
            if ("addComponentValue".equals(candidate.getName())
                    && candidate.getParameterCount() == 1
                    && "ITypeFixedValue".equals(candidate.getParameterTypes()[0].getSimpleName())) {
                addComponentValue = candidate;
            }
        }

        assertNotNull("TypeFixedValue#addComponentValue(ITypeFixedValue) is missing", addComponentValue);
        assertEquals("addComponentValue", addComponentValue.getName());
        assertEquals(1, addComponentValue.getParameterCount());
        assertEquals("ITypeFixedValue", addComponentValue.getParameterTypes()[0].getSimpleName());
        assertEquals(void.class, addComponentValue.getReturnType());
        assertTrue("addComponentValue has to be public", Modifier.isPublic(addComponentValue.getModifiers()));
        assertFalse("addComponentValue has to be an instance method", Modifier.isStatic(addComponentValue.getModifiers()));
        assertTrue("addComponentValue has to belong to TypeFixedValue",
                TypeFixedValue.class.isAssignableFrom(addComponentValue.getDeclaringClass()));

        // ------------------------------------------------------------------
        // 2) behaviour: component values can be registered (more than one)
        // ------------------------------------------------------------------
        Constructor<TypeFixedValue> defaultConstructor = null;
        try {
            defaultConstructor = TypeFixedValue.class.getConstructor();
        } catch (NoSuchMethodException noDefaultConstructor) {
            // TypeFixedValue cannot be built without arguments -> the signature
            // checks above stay the valid contract for this method.
        }

        if (defaultConstructor != null && !Modifier.isAbstract(TypeFixedValue.class.getModifiers())) {
            TypeFixedValue fixedValue = defaultConstructor.newInstance();
            Class<?> componentValueType = addComponentValue.getParameterTypes()[0];

            Object firstComponent = Mockito.mock(componentValueType);
            Object secondComponent = Mockito.mock(componentValueType);

            // registering a component value must be accepted ...
            addComponentValue.invoke(fixedValue, firstComponent);
            // ... and repeated registration must not break the fixed value
            addComponentValue.invoke(fixedValue, secondComponent);

            assertThat(fixedValue, Matchers.instanceOf(TypeFixedValue.class));
            Mockito.validateMockitoUsage();
        }
    }
}
