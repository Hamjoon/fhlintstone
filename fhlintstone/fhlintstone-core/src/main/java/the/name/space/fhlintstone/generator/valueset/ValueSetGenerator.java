package the.name.space.fhlintstone.generator.valueset;

import javax.inject.Named;

import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.process.ProcessConfiguration;
import the.name.space.fhlintstone.process.ValueSetEnumConfiguration;

/**
 * Default implementation of {@link IValueSetGenerator}.
 */
@Named
public class ValueSetGenerator implements IValueSetGenerator {

	@Override
	public void generate(ProcessConfiguration globalConfiguration, ValueSetEnumConfiguration valueSetEnumConfiguration)
			throws GeneratorException {
		// TODO Auto-generated method stub

	}

}
