package com.devlab.ordertracker.order.web;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

/**
 * CSV faylı hazırlayır : dəyərlər vergüllə, sətirlər CRLF ilə ayrılır.
 */
class CsvWriter {

	// Excel bu işarəyə görə faylın UTF-8 olduğunu bilir, onsuz ə, ş, ğ kimi hərflər pozulur
	private static final String BYTE_ORDER_MARK = "\uFEFF";
	private static final String FORMULA_STARTERS = "=+-@\t\r";

	private final StringBuilder content = new StringBuilder(BYTE_ORDER_MARK);

	CsvWriter(String... header) {
		writeRow((Object[]) header);
	}

	void writeRow(Object... values) {
		for (int i = 0; i < values.length; i++) {
			if (i > 0) {
				content.append(',');
			}
			content.append(format(values[i]));
		}
		content.append("\r\n");
	}

	byte[] toBytes() {
		return content.toString().getBytes(StandardCharsets.UTF_8);
	}

	private static String format(Object value) {
		return switch (value) {
			case null -> "";
			case BigDecimal number -> number.toPlainString();
			case String text -> quote(neutralizeFormula(text));
			default -> quote(value.toString());
		};
	}

	private static String neutralizeFormula(String text) {
		return !text.isEmpty() && FORMULA_STARTERS.indexOf(text.charAt(0)) >= 0 ? "'" + text : text;
	}

	private static String quote(String text) {
		boolean special = text.chars().anyMatch(character -> ",\"\r\n".indexOf(character) >= 0);
		return special ? '"' + text.replace("\"", "\"\"") + '"' : text;
	}

}
