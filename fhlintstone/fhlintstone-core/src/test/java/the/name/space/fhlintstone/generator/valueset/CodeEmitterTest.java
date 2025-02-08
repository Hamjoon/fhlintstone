package the.name.space.fhlintstone.generator.valueset;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

import org.hl7.fhir.r4.model.Coding;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;

import the.name.space.fhlintstone.generator.GeneratorException;

class CodeEmitterTest {

	private JavaCompiler compiler;
	private StandardJavaFileManager fileManager;

	@BeforeEach
	public void setup() {
		this.compiler = ToolProvider.getSystemJavaCompiler();
		this.fileManager = this.compiler.getStandardFileManager(null, null, null);

	}

	@AfterEach
	public void tearDown() throws IOException {
		this.fileManager.close();
	}

	@Test
	void test_Generate_WithDescriptions() throws GeneratorException, IOException {

		final var enumConstant1 = mock(EnumConstant.class);
		when(enumConstant1.getConstantName()).thenReturn("ONE");
		when(enumConstant1.getCode()).thenReturn("1");
		when(enumConstant1.getSystem()).thenReturn("http://all.the.numbers");
		when(enumConstant1.getDisplay()).thenReturn(Optional.of("The Number One"));

		final var enumConstant2 = mock(EnumConstant.class);
		when(enumConstant2.getConstantName()).thenReturn("TWO");
		when(enumConstant2.getCode()).thenReturn("2");
		when(enumConstant2.getSystem()).thenReturn("http://all.the.numbers");
		when(enumConstant2.getDisplay()).thenReturn(Optional.of("The Number Two"));

		final var enumConstant3 = mock(EnumConstant.class);
		when(enumConstant3.getConstantName()).thenReturn("THREE");
		when(enumConstant3.getCode()).thenReturn("3");
		when(enumConstant3.getSystem()).thenReturn("http://all.the.numbers");
		when(enumConstant3.getDisplay()).thenReturn(Optional.of("The Number Three"));

		final var enumData = mock(EnumData.class);
		when(enumData.getClassName()).thenReturn(ClassName.get("unit.test", "TestEnum"));
		when(enumData.getValueSetName()).thenReturn("TheValueSet");
		when(enumData.getValueSetURL()).thenReturn("http://the.value.set");
		when(enumData.getDescription()).thenReturn(Optional.of("The Description"));
		when(enumData.getCodingType()).thenReturn(ClassName.get(Coding.class));
		when(enumData.getOutputPath()).thenReturn("target/generator-test");
		when(enumData.getEnumConstants()).thenReturn(ImmutableList.of(enumConstant1, enumConstant2, enumConstant3));

		final var emitter = new CodeEmitter();
		emitter.generate(enumData);

		final var generatedFile = new File("target/generator-test/unit/test/TestEnum.java");
		assertTrue(generatedFile.canRead());

		compileSourceFile(generatedFile);
	}

	@Test
	void test_Generate_WithoutDescriptions() throws GeneratorException, IOException {

		final var enumConstant1 = mock(EnumConstant.class);
		when(enumConstant1.getConstantName()).thenReturn("ONE");
		when(enumConstant1.getCode()).thenReturn("1");
		when(enumConstant1.getSystem()).thenReturn("http://all.the.numbers");
		when(enumConstant1.getDisplay()).thenReturn(Optional.empty());

		final var enumConstant2 = mock(EnumConstant.class);
		when(enumConstant2.getConstantName()).thenReturn("TWO");
		when(enumConstant2.getCode()).thenReturn("2");
		when(enumConstant2.getSystem()).thenReturn("http://all.the.numbers");
		when(enumConstant2.getDisplay()).thenReturn(Optional.empty());

		final var enumConstant3 = mock(EnumConstant.class);
		when(enumConstant3.getConstantName()).thenReturn("THREE");
		when(enumConstant3.getCode()).thenReturn("3");
		when(enumConstant3.getSystem()).thenReturn("http://all.the.numbers");
		when(enumConstant3.getDisplay()).thenReturn(Optional.empty());

		final var enumData = mock(EnumData.class);
		when(enumData.getClassName()).thenReturn(ClassName.get("unit.test", "TestEnum"));
		when(enumData.getValueSetName()).thenReturn("TheValueSet");
		when(enumData.getValueSetURL()).thenReturn("http://the.value.set");
		when(enumData.getDescription()).thenReturn(Optional.empty());
		when(enumData.getCodingType()).thenReturn(ClassName.get(Coding.class));
		when(enumData.getOutputPath()).thenReturn("target/generator-test");
		when(enumData.getEnumConstants()).thenReturn(ImmutableList.of(enumConstant1, enumConstant2, enumConstant3));

		final var emitter = new CodeEmitter();
		emitter.generate(enumData);

		final var generatedFile = new File("target/generator-test/unit/test/TestEnum.java");
		assertTrue(generatedFile.canRead());

		compileSourceFile(generatedFile);
	}

	private void compileSourceFile(final File generatedFile) {
		final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<JavaFileObject>();
		final List<String> optionList = new ArrayList<String>();
		final JavaCompiler.CompilationTask task = this.compiler
			.getTask(null, this.fileManager, diagnostics, optionList, null,
					this.fileManager.getJavaFileObjectsFromFiles(Arrays.asList(generatedFile)));
		if (!task.call()) {
			fail("Compilation Error");
		}
	}

}
