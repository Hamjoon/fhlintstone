package the.name.space.fhlintstone.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;

/**
 * Main class of the command line application.
 * This application uses <a href="https://picocli.info/#_subcommands">subcommands</a>, so the actual implementation
 * is contained in the referred subcommand implementation classes.
 */
@Command(
		name = "fhlintstone",
		description ="Fhlintstone command line interface",
		subcommands = { GenerateCodeCommand.class }
		)
public class CommandLineProcessor {

	/**
	 * Entry point for the command line application.
	 * @param args command line arguments
	 */
	public static void main(String[] args) {
		final int exitCode = new CommandLine(CommandLineProcessor.class, new CommandLineFactory()).execute(args);
		System.exit(exitCode);
	}

}
