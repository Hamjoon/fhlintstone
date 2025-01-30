package the.name.space.fhlintstone.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(
		name = "fhlintstone",
		description ="Fhlintstone command line interface",
		subcommands = { GenerateCodeCommand.class }
		)
public class CommandLineProcessor {

	public static void main(String[] args) {
		final int exitCode = new CommandLine(CommandLineProcessor.class, new CommandLineFactory()).execute(args);
		System.exit(exitCode);
	}

}
