package the.name.space.fhlintstone.maven.plugin;


import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.apache.maven.plugin.testing.MojoRule;
import org.junit.Rule;
import org.junit.Test;

public class CodeGeneratorMojoTest
{
	@Rule
	public MojoRule rule = new MojoRule()
	{
		@Override
		protected void before() throws Throwable
		{
		}

		@Override
		protected void after()
		{
		}
	};

	/**
	 * @throws Exception if any
	 */
	@Test
	public void testSomething() throws Exception
	{
		final File pom = new File("target/test-classes/project-to-test/");
		assertNotNull(pom);
		assertTrue(pom.exists());
		final CodeGeneratorMojo generatorMojo = (CodeGeneratorMojo) this.rule.lookupConfiguredMojo(pom, "generate-code");
		assertNotNull(generatorMojo);
		generatorMojo.execute();
	}

}

