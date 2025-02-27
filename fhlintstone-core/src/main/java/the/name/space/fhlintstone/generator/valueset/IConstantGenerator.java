package the.name.space.fhlintstone.generator.valueset;

import com.google.common.collect.ImmutableList;

import the.name.space.fhlintstone.accessors.valueset.IValueSetAccessor;
import the.name.space.fhlintstone.generator.GeneratorException;

/**
 * Component of the {@link IValueSetGenerator} that determines which constants
 * to generate
 */
public interface IConstantGenerator {

	/**
	 * Generates the list of {@link EnumConstant} used by the
	 * {@link IValueSetGenerator}
	 *
	 * @param valueSetAccessor
	 * @return the list of constants
	 * @throws GeneratorException
	 */
	ImmutableList<EnumConstant> generateEnumConstants(IValueSetAccessor valueSetAccessor)
			throws GeneratorException;

}
