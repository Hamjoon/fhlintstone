package the.name.space.fhlintstone.cli.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import ca.uhn.fhir.context.FhirVersionEnum;
import jakarta.xml.bind.JAXBException;

class ConfigurationParserTest {

	@Test
	void test_Parse_MustAcceptValidFile01() throws JAXBException {
		final var configFile = new File("src/test/resources/ConfigurationParser/valid_01.xml");
		final var parser = new ConfigurationParser();
		final var config = parser.parseGeneratorConfiguration(configFile);
		assertEquals(FhirVersionEnum.R4, config.getFhirVersion());
	}

	@ParameterizedTest
	@CsvSource({ "invalid_01.xml", "invalid_02.xml", "invalid_03.xml" })
	void test_Parse_MustFailOnInvalidFile(String fileName) {
		final var configFile = new File(String.format("src/test/resources/ConfigurationParser/%s", fileName));
		final var parser = new ConfigurationParser();
		assertThrows(Exception.class, () -> {
			parser.parseGeneratorConfiguration(configFile);
		});
	}

	@Test
	void test_Parse_MustFailOnNonexistentFile() {
		final var configFile = new File("src/test/resources/ConfigurationParser/THIS_FILE_DOES_NOT_EXIST");
		final var parser = new ConfigurationParser();
		assertThrows(Exception.class, () -> {
			parser.parseGeneratorConfiguration(configFile);
		});
	}

	@Test
	void test_Parse_MustFailOnDirectory() {
		final var configFile = new File("src/test/resources/ConfigurationParser/");
		final var parser = new ConfigurationParser();
		assertThrows(Exception.class, () -> {
			parser.parseGeneratorConfiguration(configFile);
		});
	}

}
