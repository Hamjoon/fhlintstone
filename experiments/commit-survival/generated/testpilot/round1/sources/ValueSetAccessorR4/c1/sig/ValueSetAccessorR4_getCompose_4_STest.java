// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<IValueSetComposeComponentAccessor> getCompose()
public class ValueSetAccessorR4_getCompose_4_STest {

    @Test
    public void testGetCompose() {
        // given: a value set that carries a compose element
        ValueSet valueSet = new ValueSet();
        valueSet.addCompose()
                .addComponent()
                .setSystem("http://snomed.info/sct")
                .setCode("732934007")
                .setVersion("2020-01-01");

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(valueSet);

        // when
        Optional<IValueSetComposeComponentAccessor> compose = accessor.getCompose();

        // then: the compose element is wrapped into an accessor
        assertTrue("getCompose() must return a value for a value set with a compose element",
                compose.isPresent());
        assertNotNull("the compose accessor must not be null", compose.get());

        // and: a value set without a compose element results in an empty optional
        ValueSet valueSetWithoutCompose = new ValueSet();
        Optional<IValueSetComposeComponentAccessor> emptyCompose =
                new ValueSetAccessorR4(valueSetWithoutCompose).getCompose();

        assertFalse("getCompose() must be empty when the value set has no compose element",
                emptyCompose.isPresent());
    }
}
