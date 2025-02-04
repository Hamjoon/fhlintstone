package the.name.space.fhlintstone.maven.plugin;

import java.io.File;

import org.apache.maven.plugin.testing.AbstractMojoTestCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ITCodeGeneratorMojo extends AbstractMojoTestCase {

	@Override
	@BeforeEach
	public void setUp() throws Exception {
		super.setUp();
	}

	@Override
	@AfterEach
	protected void tearDown() throws Exception {
		super.tearDown();
	}

	@Test
	void test_GenerateCode_ForValueSets() throws Exception {
		final File pom = new File("src/test/resources/ValueSets01/pom.xml");
		assertNotNull(pom);
		assertTrue(pom.exists());
		final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
		assertNotNull(generatorMojo);
		generatorMojo.execute();
		final var valueSetFile1 = new File("target/src-gen/ValueSets01/foo/bar/LettersInDefaultNamespace.java");
		assertTrue(valueSetFile1.canRead());
		final var valueSetFile2 = new File("target/src-gen/ValueSets01/boo/far/LettersInDifferentNamespace.java");
		assertTrue(valueSetFile2.canRead());
	}

	@Test
	void test_GenerateCode_ForLogicalModel() throws Exception {
		final File pom = new File("src/test/resources/StructureDefinition01/pom.xml");
		assertNotNull(pom);
		assertTrue(pom.exists());
		final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
		assertNotNull(generatorMojo);
		generatorMojo.execute();
		// TODO re-enable this once the generator is working
		//		final var valueSetFile1 = new File("target/src-gen/foo/bar/LettersInDefaultNamespace.java");
		//		assertTrue(valueSetFile1.canRead());
		//		final var valueSetFile2 = new File("target/src-gen/boo/far/LettersInDifferentNamespace.java");
		//		assertTrue(valueSetFile2.canRead());
	}

	@Test
	void test_GenerateCode_ForPatientProfile() throws Exception {
		final File pom = new File("src/test/resources/StructureDefinition02/pom.xml");
		assertNotNull(pom);
		assertTrue(pom.exists());
		final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
		assertNotNull(generatorMojo);
		generatorMojo.execute();
		// TODO re-enable this once the generator is working
		//		final var valueSetFile1 = new File("target/src-gen/foo/bar/LettersInDefaultNamespace.java");
		//		assertTrue(valueSetFile1.canRead());
		//		final var valueSetFile2 = new File("target/src-gen/boo/far/LettersInDifferentNamespace.java");
		//		assertTrue(valueSetFile2.canRead());
	}

	@Test
	void test_GenerateCode_ForSimpleExtensions() throws Exception {
		final File pom = new File("src/test/resources/StructureDefinition03/pom.xml");
		assertNotNull(pom);
		assertTrue(pom.exists());
		final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
		assertNotNull(generatorMojo);
		generatorMojo.execute();
		// TODO re-enable this once the generator is working
		//		final var valueSetFile1 = new File("target/src-gen/foo/bar/LettersInDefaultNamespace.java");
		//		assertTrue(valueSetFile1.canRead());
		//		final var valueSetFile2 = new File("target/src-gen/boo/far/LettersInDifferentNamespace.java");
		//		assertTrue(valueSetFile2.canRead());
	}

	@Test
	void test_GenerateCode_ForComplexExtensions() throws Exception {
		final File pom = new File("src/test/resources/StructureDefinition04/pom.xml");
		assertNotNull(pom);
		assertTrue(pom.exists());
		final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
		assertNotNull(generatorMojo);
		generatorMojo.execute();
		// TODO re-enable this once the generator is working
		//		final var valueSetFile1 = new File("target/src-gen/foo/bar/LettersInDefaultNamespace.java");
		//		assertTrue(valueSetFile1.canRead());
		//		final var valueSetFile2 = new File("target/src-gen/boo/far/LettersInDifferentNamespace.java");
		//		assertTrue(valueSetFile2.canRead());
	}

}
