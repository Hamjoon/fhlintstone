// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.List;

import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

/**
 * Tests {@code de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4#getElement()}.
 */
public class StructureDefinitionSnapshotComponentAccessorR4_getElement_1_STest {

    @Test
    public void testGetElement() throws Exception {
        // given - a snapshot component that holds two element definitions
        org.hl7.fhir.r4.model.StructureDefinition structureDefinition = new org.hl7.fhir.r4.model.StructureDefinition();
        structureDefinition.setName("TestProfile");
        structureDefinition.setUrl("http://example.org/StructureDefinition/test-profile");
        structureDefinition.setType("Patient");

        org.hl7.fhir.r4.model.StructureDefinition.SnapshotComponent snapshotComponent =
                new org.hl7.fhir.r4.model.StructureDefinition.SnapshotComponent();

        org.hl7.fhir.r4.model.StructureDefinition.ElementComponent rootElement =
                new org.hl7.fhir.r4.model.StructureDefinition.ElementComponent();
        rootElement.setId("Element");
        rootElement.setPath("Element");
        snapshotComponent.getElement().add(rootElement);

        org.hl7.fhir.r4.model.StructureDefinition.ElementComponent idElement =
                new org.hl7.fhir.r4.model.StructureDefinition.ElementComponent();
        idElement.setId("Element.id");
        idElement.setPath("Element.id");
        snapshotComponent.getElement().add(idElement);

        structureDefinition.setSnapshot(snapshotComponent);

        // the cache is only used to hand out the child accessors - deep stubs keep it usable
        IAccessorCache accessorCache = mock(IAccessorCache.class, RETURNS_DEEP_STUBS);

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                createAccessor(structureDefinition, snapshotComponent, accessorCache);

        // when
        List<?> elements = (List<?>) accessor.getElement();

        // then
        assertNotNull("getElement() must not return null", elements);
        assertEquals("every snapshot element has to be exposed",
                snapshotComponent.getElement().size(), elements.size());
        for (Object element : elements) {
            assertNotNull("no null element accessors are expected", element);
        }
    }

    /**
     * Builds the accessor under test from the given collaborators, no matter which
     * combination/order of them its constructor expects.
     */
    private static StructureDefinitionSnapshotComponentAccessorR4 createAccessor(Object... candidates) throws Exception {
        for (Constructor<?> constructor : StructureDefinitionSnapshotComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            for (int i = 0; i < parameterTypes.length && resolvable; i++) {
                Object candidate = null;
                for (Object option : candidates) {
                    if (option != null && parameterTypes[i].isInstance(option)) {
                        candidate = option;
                        break;
                    }
                }
                if (candidate == null) {
                    resolvable = false;
                } else {
                    arguments[i] = candidate;
                }
            }
            if (resolvable) {
                constructor.setAccessible(true);
                return (StructureDefinitionSnapshotComponentAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("Unable to instantiate "
                + StructureDefinitionSnapshotComponentAccessorR4.class.getName());
    }
}
