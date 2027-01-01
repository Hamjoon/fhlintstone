// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@link StructureDefinitionAccessorR4B#getDifferential()}.
 */
public class StructureDefinitionAccessorR4B_getDifferential_7_SBTest {

    /**
     * Looks up a no-argument method somewhere in the hierarchy (super classes first,
     * then the interfaces implemented by the type itself).
     */
    private static Method findNoArgMethod(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name);
            } catch (NoSuchMethodException notDeclaredHere) {
                // look at the next level of the hierarchy
            }
        }
        for (Class<?> iface : type.getInterfaces()) {
            try {
                return iface.getMethod(name);
            } catch (NoSuchMethodException notDeclaredHere) {
                // try the next interface
            }
        }
        return null;
    }

    @Test
    public void testGetDifferential() throws Exception {
        // the wrapped structure definition type - needed to build a value of the correct type
        Field structureDefinitionField = null;
        for (Class<?> type = StructureDefinitionAccessorR4B.class;
                type != null && structureDefinitionField == null;
                type = type.getSuperclass()) {
            try {
                structureDefinitionField = type.getDeclaredField("structureDefinition");
            } catch (NoSuchFieldException notDeclaredHere) {
                // look at the next level of the hierarchy
            }
        }
        assertNotNull("StructureDefinitionAccessorR4B holds no 'structureDefinition'", structureDefinitionField);
        structureDefinitionField.setAccessible(true);

        Class<?> structureDefinitionType = structureDefinitionField.getType();

        // the raw differential element held by the wrapped structure definition ...
        // ... it has to be of the very type the model method returns, otherwise Mockito
        // refuses to hand it out ("Default answer returned a result with the wrong type")
        Method getDifferentialOnModel = findNoArgMethod(structureDefinitionType, "getDifferential");
        assertNotNull("the structure definition has no 'getDifferential()'", getDifferentialOnModel);
        Class<?> differentialType = getDifferentialOnModel.getReturnType();

        Object differentialElement;
        try {
            differentialElement = Mockito.mock(differentialType);
        } catch (Throwable notMockable) {
            differentialElement = differentialType.newInstance();
        }
        assertNotNull("could not create a differential element", differentialElement);

        // ... and the accessor the cache hands out for it
        final Object cachedDifferentialAccessor = new Object();

        final boolean[] hasDifferential = new boolean[] { false };
        final List<Object[]> getAccessorCalls = new ArrayList<Object[]>();

        // the cache always hands out the very same accessor for the differential component
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, invocation -> {
            if ("getAccessor".equals(invocation.getMethod().getName())) {
                getAccessorCalls.add(invocation.getArguments());
                return cachedDifferentialAccessor;
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });

        // the accessor under test - only its own logic is executed, the cache comes from the mock
        StructureDefinitionAccessorR4B accessor = Mockito.mock(StructureDefinitionAccessorR4B.class,
                invocation -> "getCache".equals(invocation.getMethod().getName())
                        ? cache
                        : Mockito.CALLS_REAL_METHODS.answer(invocation));

        Object structureDefinition = Mockito.mock(structureDefinitionType, invocation -> {
            String methodName = invocation.getMethod().getName();
            if ("hasDifferential".equals(methodName)) {
                return Boolean.valueOf(hasDifferential[0]);
            }
            if ("getDifferential".equals(methodName)) {
                return differentialElement;
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
        structureDefinitionField.set(accessor, structureDefinition);

        // 1) the structure definition has no differential -> Optional.empty()
        hasDifferential[0] = false;
        Optional<?> differential = accessor.getDifferential();
        assertNotNull("getDifferential() must never return null", differential);
        assertFalse("getDifferential() must be empty without a differential", differential.isPresent());
        assertEquals("the cache must not be asked for an accessor", 0, getAccessorCalls.size());

        // 2) the structure definition has a differential -> the accessor is taken from the cache
        hasDifferential[0] = true;
        differential = accessor.getDifferential();
        assertNotNull("getDifferential() must never return null", differential);
        assertTrue("getDifferential() must be present with a differential", differential.isPresent());
        assertSame("the cached accessor must be returned", cachedDifferentialAccessor, differential.get());
        assertEquals("the cache must be asked exactly once", 1, getAccessorCalls.size());
        assertSame("the differential of the structure definition must be looked up",
                differentialElement, getAccessorCalls.get(0)[0]);
    }
}
