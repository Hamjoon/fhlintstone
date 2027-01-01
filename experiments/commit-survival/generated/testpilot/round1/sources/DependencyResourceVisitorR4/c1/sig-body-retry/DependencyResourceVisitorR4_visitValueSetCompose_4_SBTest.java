package de.fhlintstone.accessors.dependencies;

// Use this package and copy the imports your test needs.
import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.IParser;
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DependencyResourceVisitorR4_visitValueSetCompose_4_SBTest {

    private static final FhirContext FHIR_CONTEXT = FhirContext.forR4();

    private static ValueSet parseValueSet(final String json) {
        final IParser parser = FHIR_CONTEXT.newJsonParser();
        return (ValueSet) parser.parseResource(json);
    }

    @Test
    public void testVisitValueSetCompose() throws DependencyException {
        // --- a value set that contains both an include and an exclude component ---
        // The compose structure of the R4 model is built from its JSON representation,
        // so that no concrete (internally named) backbone component classes have to be referenced.
        final String composedValueSetJson = "{"
                + "  \"resourceType\": \"ValueSet\","
                + "  \"id\": \"ValueSet/test-value-set\","
                + "  \"compose\": {"
                + "    \"include\": ["
                + "      {"
                + "        \"system\": \"http://terminology.hl7.org/CodeSystem/test-code-system\","
                + "        \"concept\": ["
                + "          {"
                + "            \"code\": \"included-code\","
                + "            \"display\": \"Included Code\""
                + "          }"
                + "        ]"
                + "      }"
                + "    ],"
                + "    \"exclude\": ["
                + "      {"
                + "        \"system\": \"http://terminology.hl7.org/CodeSystem/test-code-system\","
                + "        \"concept\": ["
                + "          {"
                + "            \"code\": \"excluded-code\","
                + "            \"display\": \"Excluded Code\""
                + "          }"
                + "        ],"
                + "        \"valueSet\": \"ValueSet/referenced-value-set\""
                + "      }"
                + "    ]"
                + "  }"
                + "}";

        final ValueSet valueSet = parseValueSet(composedValueSetJson);

        assertNotNull("The value set should have been parsed.", valueSet);
        assertNotNull("The value set should contain a compose element.", valueSet.getCompose());

        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);
        final var visitor = new DependencyResourceVisitorR4();

        visitor.visitValueSetCompose(valueSet, collector);

        final var invocations = Mockito.mockingDetails(collector).getInvocations();
        assertThat("The collector should have been notified about the compose components.",
                invocations, Matchers.not(Matchers.empty()));

        // --- a value set whose compose contains neither include nor exclude ---
        final String emptyValueSetJson = "{"
                + "  \"resourceType\": \"ValueSet\","
                + "  \"id\": \"ValueSet/empty-value-set\","
                + "  \"compose\": {}"
                + "}";

        final ValueSet emptyValueSet = parseValueSet(emptyValueSetJson);

        final IDependencyCollector emptyCollector = Mockito.mock(IDependencyCollector.class);

        visitor.visitValueSetCompose(emptyValueSet, emptyCollector);

        assertTrue("No dependency should be collected for an empty compose.",
                Mockito.mockingDetails(emptyCollector).getInvocations().isEmpty());
    }
}
