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
	void test_GenerateCode_ForValueSets() {
		final var app = new CommandLineProcessor();
		final var cmd = new CommandLine(app, new CommandLineFactory());

		final StringWriter sw = new StringWriter();
		cmd.setOut(new PrintWriter(sw));

		final int exitCode = cmd.execute("generate-code", "src/test/resources/Integration/ValueSets01.xml");
		assertEquals(0, exitCode);

		final var valueSetFile1 = new File("target/src-gen/ValueSets01/foo/bar/LettersInDefaultNamespace.java");
		assertTrue(valueSetFile1.canRead());
		final var valueSetFile2 = new File("target/src-gen/ValueSets01/boo/far/LettersInDifferentNamespace.java");
		assertTrue(valueSetFile2.canRead());
	}

	@Test
	void test_GenerateCode_ForLogicalModel() {
		final var app = new CommandLineProcessor();
		final var cmd = new CommandLine(app, new CommandLineFactory());

		final StringWriter sw = new StringWriter();
		cmd.setOut(new PrintWriter(sw));

		final int exitCode = cmd.execute("generate-code", "src/test/resources/Integration/StructureDefinition01.xml");
		assertEquals(0, exitCode);

		// TODO re-enable this once the generator is working
		//		final var valueSetFile1 = new File("target/src-gen/foo/bar/LettersInDefaultNamespace.java");
		//		assertTrue(valueSetFile1.canRead());
		//		final var valueSetFile2 = new File("target/src-gen/boo/far/LettersInDifferentNamespace.java");
		//		assertTrue(valueSetFile2.canRead());
	}

	@Test
	void test_GenerateCode_ForPatientProfile() {
		final var app = new CommandLineProcessor();
		final var cmd = new CommandLine(app, new CommandLineFactory());

		final StringWriter sw = new StringWriter();
		cmd.setOut(new PrintWriter(sw));

		final int exitCode = cmd.execute("generate-code", "src/test/resources/Integration/StructureDefinition02.xml");
		assertEquals(0, exitCode);

		// TODO re-enable this once the generator is working
		//		final var valueSetFile1 = new File("target/src-gen/foo/bar/LettersInDefaultNamespace.java");
		//		assertTrue(valueSetFile1.canRead());
		//		final var valueSetFile2 = new File("target/src-gen/boo/far/LettersInDifferentNamespace.java");
		//		assertTrue(valueSetFile2.canRead());
	}

	@Test
	void test_GenerateCode_ForSimpleExtensions() {
		final var app = new CommandLineProcessor();
		final var cmd = new CommandLine(app, new CommandLineFactory());

		final StringWriter sw = new StringWriter();
		cmd.setOut(new PrintWriter(sw));

		final int exitCode = cmd.execute("generate-code", "src/test/resources/Integration/StructureDefinition03.xml");
		assertEquals(0, exitCode);

		// TODO re-enable this once the generator is working
		//		final var valueSetFile1 = new File("target/src-gen/foo/bar/LettersInDefaultNamespace.java");
		//		assertTrue(valueSetFile1.canRead());
		//		final var valueSetFile2 = new File("target/src-gen/boo/far/LettersInDifferentNamespace.java");
		//		assertTrue(valueSetFile2.canRead());
	}

	@Test
	void test_GenerateCode_ForComplexExtensions() {
		final var app = new CommandLineProcessor();
		final var cmd = new CommandLine(app, new CommandLineFactory());

		final StringWriter sw = new StringWriter();
		cmd.setOut(new PrintWriter(sw));

		final int exitCode = cmd.execute("generate-code", "src/test/resources/Integration/StructureDefinition04.xml");
		assertEquals(0, exitCode);

		// TODO re-enable this once the generator is working
		//		final var valueSetFile1 = new File("target/src-gen/foo/bar/LettersInDefaultNamespace.java");
		//		assertTrue(valueSetFile1.canRead());
		//		final var valueSetFile2 = new File("target/src-gen/boo/far/LettersInDifferentNamespace.java");
		//		assertTrue(valueSetFile2.canRead());
	}

}
