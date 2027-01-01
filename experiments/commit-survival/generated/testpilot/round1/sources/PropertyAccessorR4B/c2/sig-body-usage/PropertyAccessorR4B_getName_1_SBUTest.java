// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class PropertyAccessorR4B_getName_1_SBUTest {

    /** the name the delegated property is expected to report */
    private static final String EXPECTED_NAME = "Extension.extension:colorAbsent";

    @Test
    public void testGetName() throws Exception {
        // ---------- arrange ---------------------------------------------------------
        // getName() simply delegates to this.property.getName(), therefore a property
        // reporting a known name is required.
        Class<?> propertyType = resolvePropertyType();
        Method propertyGetName = findStringNoArgGetter(propertyType, "getName");
        assertNotNull("the delegated property type must provide a String getName()", propertyGetName);

        Object property = createProperty(propertyType, propertyGetName);

        PropertyAccessorR4B accessor = createAccessor(propertyType, property);
        injectProperty(accessor, property);

        // ---------- act -------------------------------------------------------------
        String actual = accessor.getName();

        // ---------- assert ----------------------------------------------------------
        assertThat(actual, Matchers.equalTo(EXPECTED_NAME));
        assertEquals(EXPECTED_NAME, actual);
        assertNotNull("getName() must not return null", actual);
    }

    // ------------------------------------------------------------------ helpers -----

    /** determines the type of the property that {@code getName()} delegates to */
    private static Class<?> resolvePropertyType() {
        Field field = findField("property");
        if (field != null) {
            return field.getType();
        }
        for (Constructor<?> c : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            for (Class<?> p : c.getParameterTypes()) {
                if (findStringNoArgGetter(p, "getName") != null) {
                    return p;
                }
            }
        }
        throw new AssertionError("unable to determine the type of the delegated property");
    }

    /** looks a declared field up within the whole hierarchy of the class under test */
    private static Field findField(String name) {
        for (Class<?> c = PropertyAccessorR4B.class; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        return null;
    }

    private static Method findStringNoArgGetter(Class<?> type, String name) {
        for (Method m : type.getMethods()) {
            if (name.equals(m.getName())
                    && m.getParameterTypes().length == 0
                    && String.class.equals(m.getReturnType())
                    && !Modifier.isStatic(m.getModifiers())) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    private static Method findStringSetter(Class<?> type) {
        for (Method m : type.getMethods()) {
            if ("setName".equals(m.getName())
                    && m.getParameterTypes().length == 1
                    && String.class.equals(m.getParameterTypes()[0])
                    && !Modifier.isStatic(m.getModifiers())) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    /** creates a property instance reporting {@link #EXPECTED_NAME} (real instance or stub) */
    private static Object createProperty(Class<?> propertyType, Method propertyGetName) throws Exception {
        Method setter = findStringSetter(propertyType);
        if (setter != null) {
            try {
                Constructor<?> c = propertyType.getDeclaredConstructor();
                c.setAccessible(true);
                Object instance = c.newInstance();
                setter.invoke(instance, new Object[]{EXPECTED_NAME});
                if (EXPECTED_NAME.equals(propertyGetName.invoke(instance))) {
                    return instance;
                }
            } catch (Exception ignored) {
                // fall back to a stub below
            }
        }
        Object stub = Mockito.mock(propertyType);
        Object stubbingTarget = Mockito.doReturn(EXPECTED_NAME).when(stub);
        propertyGetName.invoke(stubbingTarget); // records the stubbing
        return stub;
    }

    /** instantiates the accessor under test, handing over the prepared property if possible */
    private static PropertyAccessorR4B createAccessor(Class<?> propertyType, Object property) throws Exception {
        Constructor<?> singleArg = null;
        Constructor<?> multiArg = null;
        Constructor<?> noArg = null;

        for (Constructor<?> c : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 1 && params[0].isAssignableFrom(propertyType)) {
                singleArg = c;
            } else if (params.length == 0) {
                noArg = c;
            } else if (multiArg == null) {
                for (Class<?> p : params) {
                    if (p.isAssignableFrom(propertyType)) {
                        multiArg = c;
                        break;
                    }
                }
            }
        }

        if (singleArg != null) {
            singleArg.setAccessible(true);
            return cast(singleArg.newInstance(property));
        }
        if (multiArg != null) {
            multiArg.setAccessible(true);
            Class<?>[] params = multiArg.getParameterTypes();
            Object[] args = new Object[params.length];
            for (int i = 0; i < params.length; i++) {
                args[i] = params[i].isAssignableFrom(propertyType) ? property : null;
            }
            return cast(multiArg.newInstance(args));
        }
        if (noArg != null) {
            noArg.setAccessible(true);
            return cast(noArg.newInstance());
        }
        throw new AssertionError("no usable constructor found on " + PropertyAccessorR4B.class.getName());
    }

    /** makes sure the delegated field is populated before the method under test is called */
    private static void injectProperty(PropertyAccessorR4B accessor, Object property) {
        Field field = findField("property");
        if (field == null || !field.getType().isInstance(property)) {
            return;
        }
        try {
            field.set(accessor, property);
        } catch (IllegalAccessException ignored) {
            // the accessor was built through a constructor anyway
        }
    }

    private static PropertyAccessorR4B cast(Object instance) {
        assertTrue("expected an instance of PropertyAccessorR4B", instance instanceof PropertyAccessorR4B);
        return (PropertyAccessorR4B) instance;
    }
}
