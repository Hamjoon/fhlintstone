// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionDifferentialComponentAccessorR4_getElement_1_STest {

    @Test
    public void testGetElement() {
        // given a StructureDefinition whose differential carries two element definitions
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("StructureDefinition/accessor-test");
        structureDefinition.setName("AccessorTest");
        structureDefinition.setFhirVersion("4.0.1");
        structureDefinition.setType("Patient");
        structureDefinition.setKind("logical");
        structureDefinition.setAbstract(false);
        structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Resource");

        StructureDefinition.DifferentialComponent differential = new StructureDefinition.DifferentialComponent();

        ElementDefinition firstElement = new ElementDefinition();
        firstElement.setId("ElementDefinition-0");
        firstElement.setPath("AccessionNumber");
        differential.addElement(firstElement);

        ElementDefinition secondElement = new ElementDefinition();
        secondElement.setId("ElementDefinition-1");
        secondElement.setPath("AccessionNumber.comment");
        differential.addElement(secondElement);

        structureDefinition.setDifferential(differential);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(structureDefinition.getDifferential(), cache);

        // when
        List<IElementDefinitionAccessor> elements = accessor.getElement();

        // then one accessor is delivered for every element of the differential, in order
        assertThat("one accessor per differential element", elements, Matchers.hasSize(2));
        assertThat("first element accessor is created", elements.get(0), Matchers.notNullValue());
        assertThat("second element accessor is created", elements.get(1), Matchers.notNullValue());
        assertThat("the accessors are distinct instances",
                elements.get(0), Matchers.not(Matchers.<IElementDefinitionAccessor>sameInstance(elements.get(1))));

        // the result is an immutable list, therefore it cannot be modified
        try {
            elements.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("getElement() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected: ImmutableList rejects modification
        }

        // repeated invocations keep delivering the same content
        assertThat("getElement() is repeatable", accessor.getElement(), Matchers.hasSize(2));
    }
}
