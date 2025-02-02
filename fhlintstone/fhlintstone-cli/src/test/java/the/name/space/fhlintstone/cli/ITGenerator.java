package the.name.space.fhlintstone.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;

import org.junit.jupiter.api.Test;

import picocli.CommandLine;

class ITGenerator {

	@Test
	void test_GenerateCode() {
		final var app = new CommandLineProcessor();
		final var cmd = new CommandLine(app, new CommandLineFactory());

		final StringWriter sw = new StringWriter();
		cmd.setOut(new PrintWriter(sw));

		final int exitCode = cmd.execute("generate-code", "src/test/resources/Integration/valid_01.xml");
		assertEquals(0, exitCode);

		final var valueSetFile1 = new File("target/src-gen/foo/bar/LettersInDefaultNamespace.java");
		assertTrue(valueSetFile1.canRead());
		final var valueSetFile2 = new File("target/src-gen/boo/far/LettersInDifferentNamespace.java");
		assertTrue(valueSetFile2.canRead());
	}

}
