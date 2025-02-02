package the.name.space.fhlintstone.maven.plugin;

import java.io.File;

import org.apache.maven.plugin.testing.AbstractMojoTestCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CodeGeneratorMojoTest extends AbstractMojoTestCase {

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
	void testSomething() throws Exception {
		final File pom = new File("src/test/resources/project-to-test/pom.xml");
		assertNotNull(pom);
		assertTrue(pom.exists());
		final var generatorMojo = (CodeGeneratorMojo) lookupMojo("generate-code", pom);
		assertNotNull(generatorMojo);
		generatorMojo.execute();
		final var valueSetFile1 = new File("target/src-gen/foo/bar/LettersInDefaultNamespace.java");
		assertTrue(valueSetFile1.canRead());
		final var valueSetFile2 = new File("target/src-gen/boo/far/LettersInDifferentNamespace.java");
		assertTrue(valueSetFile2.canRead());
	}

}
