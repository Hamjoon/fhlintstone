// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;

import org.hl7.fhir.r4.model.ValueSet;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

public class ConceptSetComponentAccessorR4_getSystem_4_SBUTest {

    private static final String CODE_SYSTEM = "http://terminology.hl7.org/CodeSystem/data-absent-reason";

    @Test
    public void testGetSystem() throws Exception {
        // --- component carrying a system -------------------------------------
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem(CODE_SYSTEM);

        ConceptSetComponentAccessorR4 accessor = newAccessor(component);
        assertNotNull("the accessor must be created", accessor);

        assertTrue("getSystem() must return a present Optional when the component has a system",
                accessor.getSystem().isPresent());
        assertEquals(CODE_SYSTEM, accessor.getSystem().get());

        // --- component without any system ------------------------------------
        ValueSet.ConceptSetComponent emptyComponent = new ValueSet.ConceptSetComponent();
        ConceptSetComponentAccessorR4 emptyAccessor = newAccessor(emptyComponent);

        assertNotNull(emptyAccessor.getSystem());
        assertFalse("getSystem() must return an empty Optional when the component has no system",
                emptyAccessor.getSystem().isPresent());
    }

    /**
     * Builds the accessor for the given component, supporting both a plain
     * "component only" constructor and a "component + accessor cache" one.
     */
    private static ConceptSetComponentAccessorR4 newAccessor(ValueSet.ConceptSetComponent component) throws Exception {
        Constructor<?> chosen = null;
        int chosenParams = Integer.MAX_VALUE;

        for (Constructor<?> ctor : ConceptSetComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length >= 1 && params.length <= 2 && params[0].isAssignableFrom(component.getClass())) {
                if (params.length < chosenParams) {
                    chosen = ctor;
                    chosenParams = params.length;
                }
            }
        }

        if (chosen == null) {
            throw new IllegalStateException("No suitable constructor found for ConceptSetComponentAccessorR4");
        }

        chosen.setAccessible(true);
        Class<?>[] params = chosen.getParameterTypes();
        if (params.length == 1) {
            return (ConceptSetComponentAccessorR4) chosen.newInstance(component);
        }

        Object cache = IAccessorCache.class.isAssignableFrom(params[1]) ? mock(params[1]) : null;
        return (ConceptSetComponentAccessorR4) chosen.newInstance(component, cache);
    }
}
