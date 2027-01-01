// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.ContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.instance.model.api.IParser;
import org.hl7.fhir.instance.model.api.IParserParser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ContextProvider_newJsonParser_3_SBUTest {

    @Test
    public void testNewJsonParser() {
        final ContextProvider provider = new ContextProvider();

        // exercise the method under test
        final IParser parser = provider.newJsonParser();

        // a parser instance must be handed out ...
        assertNotNull("newJsonParser() must not return null", parser);

        // ... and it must be the JSON flavour of the parser (only the JSON parser
        // implements IParserParser, the XML parser does not)
        assertThat(
                "newJsonParser() must return a JSON parser",
                parser,
                Matchers.instanceOf(IParserParser.class));

        // the returned parser must be usable and configurable
        parser.setPrettyPrint(true);

        final IBaseResource parsed =
                parser.parseResource("{\"resourceType\":\"Patient\",\"id\":\"example\"}");

        assertNotNull("the JSON parser must be able to parse a resource", parsed);
        assertEquals("Patient", parsed.fhirType());
        assertEquals("example", parsed.getIdElement().getIdPart());
    }
}
