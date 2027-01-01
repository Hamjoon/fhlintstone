// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import java.lang.reflect.Constructor;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the manually curated wiring of FHIR resource URIs to JavaPoet {@link TypeName}s in
 * {@link FrameworkTypeLocatorR4#getWiredImplementation(String)}.
 */
public class FrameworkTypeLocatorR4_getWiredImplementation_1_SBTest {

    @Test
    public void testGetWiredImplementation() {

        // The method under test is protected (but visible from this package) and the class under
        // test does not necessarily offer a usable no-arg constructor, therefore an instance is
        // created reflectively and, as a fallback, by a Mockito instance delegating to the real
        // implementation.
        final FrameworkTypeLocatorR4 cut;
        try {
            final Constructor<FrameworkTypeLocatorR4> constructor =
                    FrameworkTypeLocatorR4.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            cut = constructor.newInstance();
        } catch (final ReflectiveOperationException e) {
            cut = Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);
        }

        // ===== HL7 FHIR R4 primitive datatypes =============================================
        final Optional<TypeName> expectedString = Optional.of(ClassName.get(String.class));
        final Optional<TypeName> wiredString =
                cut.getWiredImplementation("http://hl7.org/fhir/StructureDefinition/string");
        assertThat(wiredString, Matchers.equalTo(expectedString));

        // ===== FHIRPath aliases are wired to the very same Java types ======================
        final Optional<TypeName> wiredFhirPathString =
                cut.getWiredImplementation("http://hl7.org/fhirpath/System.String");
        assertThat(wiredFhirPathString, Matchers.equalTo(expectedString));

        // ===== ValueSets bound to an enumeration are wired to Enumeration<X> ===============
        final Optional<TypeName> wiredAdministrativeGender = cut.getWiredImplementation(
                "http://hl7.org/fhir/ValueSet/administrative-gender");
        assertTrue(wiredAdministrativeGender.isPresent());
        assertThat(wiredAdministrativeGender.get().toString(),
                Matchers.containsString("AdministrativeGender"));

        // ===== StructureDefinitions ========================================================
        final Optional<TypeName> wiredBackboneElement = cut.getWiredImplementation(
                "http://hl7.org/fhir/StructureDefinition/BackboneElement");
        assertTrue(wiredBackboneElement.isPresent());
        assertThat(wiredBackboneElement.get().toString(),
                Matchers.containsString("BackboneElement"));

        // ===== everything else is not wired at all =========================================
        final Optional<TypeName> expectedEmpty = Optional.empty();

        final Optional<TypeName> wiredResource =
                cut.getWiredImplementation("http://hl7.org/fhir/StructureDefinition/Patient");
        assertThat(wiredResource, Matchers.equalTo(expectedEmpty));

        final Optional<TypeName> wiredUnknown =
                cut.getWiredImplementation("http://example.org/StructureDefinition/NotMapped");
        assertThat(wiredUnknown, Matchers.equalTo(expectedEmpty));
    }
}
