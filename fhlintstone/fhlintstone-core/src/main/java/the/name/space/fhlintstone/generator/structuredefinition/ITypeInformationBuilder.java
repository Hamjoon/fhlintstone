package the.name.space.fhlintstone.generator.structuredefinition;

import java.net.URI;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.dependencies.IDependencyGraph;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.process.config.ProcessConfiguration;

/**
 * Component that takes an {@link IDependencyGraph} and turns it into a list of
 * {@link ITypeInformation}s to generate classes to represent
 * StructureDefinitions.
 */
public interface ITypeInformationBuilder {

	/**
	 * Creates a list of {@link ITypeInformation} items to generate structures
	 * contained in the {@link IDependencyGraph}.
	 *
	 * @param configuration
	 * @param dependencyGraph
	 * @param enumNames
	 * @return a list of {@link ITypeInformation} items
	 * @throws GeneratorException
	 */
	ImmutableList<ITypeInformation> buildTypeInformation(ProcessConfiguration configuration,
			IDependencyGraph dependencyGraph, ImmutableMap<URI, TypeName> enumNames) throws GeneratorException;

}
