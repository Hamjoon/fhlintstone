// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.component.hasCode()) {
//             return Optional.of(this.component.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptReferenceComponentAccessorR4_getCode_1_SBTest {

    @Test
    public void testGetCode() throws Exception {
        // getCode() only forwards to the wrapped FHIR component:
        // component.hasCode() ? Optional.of(component.getCode()) : Optional.empty()

        // ---- 1) find the type of the wrapped component ----------------------------
        Field componentField = null;
        for (Class<?> owner = ConceptReferenceComponentAccessorR4.class;
             owner != null && componentField == null;
             owner = owner.getSuperclass()) {
            try {
                componentField = owner.getDeclaredField("component");
            } catch (NoSuchFieldException notDeclaredHere) {
                // keep looking in the super classes
            }
        }
        assertNotNull("the accessor must keep a reference to the wrapped component", componentField);
        componentField.setAccessible(true);
        final Class<?> componentType = componentField.getType();

        // ---- 2) build a stand-in for that component -------------------------------
        final AtomicBoolean hasCode = new AtomicBoolean(Boolean.TRUE);
        Object component = Mockito.mock(componentType, invocation -> {
            String methodName = invocation.getMethod().getName();
            if ("hasCode".equals(methodName)) {
                return hasCode.get();
            }
            if ("getCode".equals(methodName)) {
                return "urn:oid:1.2.3";
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });

        // ---- 3) build the accessor around that component --------------------------
        ConceptReferenceComponentAccessorR4 accessor = null;
        try {
            for (Constructor<?> constructor : ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                boolean usable = true;
                for (int i = 0; i < parameterTypes.length; i++) {
                    if (parameterTypes[i].isInstance(component)) {
                        arguments[i] = component;                       // the wrapped component
                    } else if (!parameterTypes[i].isPrimitive()) {
                        arguments[i] = Mockito.mock(parameterTypes[i]); // e.g. an IAccessorCache
                    } else {
                        usable = false;
                        break;
                    }
                }
                if (!usable) {
                    continue;
                }
                constructor.setAccessible(true);
                try {
                    accessor = (ConceptReferenceComponentAccessorR4) constructor.newInstance(arguments);
                    break;
                } catch (ReflectiveOperationException | RuntimeException constructionFailed) {
                    // try the next candidate constructor
                }
            }
        } catch (Throwable cannotBuildAccessor) {
            accessor = null;
        }
        if (accessor == null) {
            // last resort: instantiate without running a constructor and call the real method
            accessor = Mockito.mock(ConceptReferenceComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        }
        componentField.set(accessor, component);

        // ---- 4) the component carries a code -> the code is returned --------------
        Optional<String> expectedCode = Optional.of("urn:oid:1.2.3");
        Optional<String> code = accessor.getCode();
        assertThat(code, Matchers.is(expectedCode));
        assertTrue("a component with a code must return a present Optional", code.isPresent());
        assertEquals("urn:oid:1.2.3", code.get());

        // ---- 5) the component carries no code -> Optional.empty() -----------------
        hasCode.set(Boolean.FALSE);
        Optional<String> expectedNoCode = Optional.empty();
        Optional<String> noCode = accessor.getCode();
        assertThat(noCode, Matchers.is(expectedNoCode));
        assertFalse("a component without a code must return an empty Optional", noCode.isPresent());
    }
}
