package the.name.space.fhlintstone.cli.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.junit.jupiter.api.Test;

import picocli.CommandLine;
import the.name.space.fhlintstone.cli.CommandLineFactory;
import the.name.space.fhlintstone.cli.CommandLineProcessor;

class ITGenerator {

	@Test
	void test_GenerateCode() {
		final var app = new CommandLineProcessor();
		final var cmd = new CommandLine(app, new CommandLineFactory());

		final StringWriter sw = new StringWriter();
		cmd.setOut(new PrintWriter(sw));

		final int exitCode = cmd.execute("generate-code", "src/test/resources/Integration/valid_01.xml");
		assertEquals(0, exitCode);

	}

}
