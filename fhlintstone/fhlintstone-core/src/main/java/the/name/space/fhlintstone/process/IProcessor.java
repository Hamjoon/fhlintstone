package the.name.space.fhlintstone.process;

import the.name.space.fhlintstone.process.config.ProcessConfiguration;

/**
 * Entry point of the code generation process. This interface is used by both the Maven plugin and the CLI to initiate the code generation.
 */
public interface IProcessor {

	/**
	 * Execute the code generation process with the configuration supplied.
	 * @param configuration
	 * @throws ProcessException
	 */
	void execute(ProcessConfiguration configuration) throws ProcessException;
}
