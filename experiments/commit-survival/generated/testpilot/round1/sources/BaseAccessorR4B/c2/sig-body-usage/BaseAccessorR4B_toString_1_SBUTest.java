// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import de.fhlintstone.accessors.model.BaseAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR4B
// public String toString()
//     @Override
//     public String toString() {
//         return this.base.toString();
//     }
public class BaseAccessorR4B_toString_1_SBUTest {

    @Test
    public void testToString() throws Exception {
        // BaseAccessorR4B#toString() delegates completely to the wrapped base object,
        // so the test installs a known base object and verifies that the very same
        // textual representation is returned.

        // 1) locate the 'base' member the implementation delegates to
        Field baseField = null;
        for (Class<?> owner = BaseAccessorR4B.class; owner != null && baseField == null; owner = owner.getSuperclass()) {
            try {
                baseField = owner.getDeclaredField("base");
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        assertNotNull("BaseAccessorR4B is expected to delegate to a 'base' member", baseField);
        baseField.setAccessible(true);

        // 2) build a stand-in for the wrapped base object
        Class<?> baseType = baseField.getType();
        Object base;
        try {
            Constructor<?> baseConstructor = baseType.getDeclaredConstructor();
            baseConstructor.setAccessible(true);
            base = baseConstructor.newInstance();
        } catch (ReflectiveOperationException notInstantiable) {
            base = Mockito.mock(baseType);
        }

        // 3) create the accessor under test (without relying on a concrete signature)
        BaseAccessorR4B accessor = null;
        for (Constructor<?> constructor : BaseAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isAssignableFrom(base.getClass())) {
                try {
                    constructor.setAccessible(true);
                    accessor = (BaseAccessorR4B) constructor.newInstance(base);
                    break;
                } catch (ReflectiveOperationException rejected) {
                    // try the next candidate constructor
                }
            }
        }
        if (accessor == null) {
            accessor = Mockito.mock(BaseAccessorR4B.class,
                    Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
        }

        // 4) make sure the accessor really wraps the object created above
        baseField.set(accessor, base);

        // 5) toString() must return the toString() of the wrapped base object
        assertThat(accessor.toString(), Matchers.equalTo(String.valueOf(base)));
    }
}
