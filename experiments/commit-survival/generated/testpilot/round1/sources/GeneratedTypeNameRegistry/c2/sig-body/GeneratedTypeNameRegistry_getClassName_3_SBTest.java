// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import org.junit.Test;

import java.net.URI;

import static org.junit.Assert.*;

// de.fhlintstone.generator.GeneratedTypeNameRegistry
// public Optional<ClassName> getClassName(URI structureDefinitionURI)
public class GeneratedTypeNameRegistry_getClassName_3_SBTest {

    @Test
    public void testGetClassName() {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // A freshly created registry holds no registered class names, therefore
        // every queried structure definition URI must be reported as "not found".
        final URI structureDefinitionURI =
                URI.create("http://hl7.org/fhir/StructureDefinition/test-structure-definition");

        assertFalse("Result of getClassName must never be null.",
                registry.getClassName(structureDefinitionURI) == null);
        assertFalse("An unregistered structure definition URI must not yield a class name.",
                registry.getClassName(structureDefinitionURI).isPresent());

        // A different, equally unregistered URI behaves the same way.
        final URI otherURI =
                URI.create("http://hl7.org/fhir/StructureDefinition/other-structure-definition");
        assertFalse(registry.getClassName(otherURI).isPresent());

        // The lookup is repeatable and side effect free.
        assertFalse(registry.getClassName(structureDefinitionURI).isPresent());
    }
}
