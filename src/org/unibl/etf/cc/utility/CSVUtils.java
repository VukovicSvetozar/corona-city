package org.unibl.etf.cc.utility;

import java.io.IOException;
import java.io.Writer;
import java.util.List;

public class CSVUtils {

	private static final char DEFAULT_SEPARATOR = ',';

	public static void napisiLiniju(Writer w, List<String> values) throws IOException {
		napisiLiniju(w, values, DEFAULT_SEPARATOR, ' ');
	}

	public static void napisiLiniju(Writer w, List<String> values, char separators) throws IOException {
		napisiLiniju(w, values, separators, ' ');
	}

	private static void napisiLiniju(Writer w, List<String> values, char separators, char customQuote)
			throws IOException {

		boolean first = true;

		if (separators == ' ') {
			separators = DEFAULT_SEPARATOR;
		}

		StringBuilder sb = new StringBuilder();
		for (String value : values) {
			if (!first) {
				sb.append(separators);
			}
			if (customQuote == ' ') {
				sb.append(urediCVSformat(value));
			} else {
				sb.append(customQuote).append(urediCVSformat(value)).append(customQuote);
			}

			first = false;
		}
		sb.append("\n");
		w.append(sb.toString());

	}

	private static String urediCVSformat(String value) {

		String result = value;
		if (result.contains("\"")) {
			result = result.replace("\"", "\"\"");
		}
		return result;

	}
}
