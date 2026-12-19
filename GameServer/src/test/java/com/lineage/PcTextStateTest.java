package com.lineage;

import com.lineage.server.model.PcTextState;

/** PcTextState 暫存文字邊界測試（無 DB/server，CI 直接執行）。 */
public class PcTextStateTest {

	private static int failures = 0;

	private static void check(final String name, final boolean actual, final boolean expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	private static void check(final String name, final long actual, final long expected) {
		if (actual != expected) {
			failures++;
			System.out.println("FAIL " + name + " expected=" + expected + " actual=" + actual);
		} else {
			System.out.println("ok " + name + " value=" + actual);
		}
	}

	public static void main(final String[] args) {
		final PcTextState s = new PcTextState();

		check("initTextNull", s.getText() == null, true);
		check("initTextByteNull", s.getTextByte() == null, true);

		s.setText("receiver");
		check("textSet", "receiver".equals(s.getText()), true);
		s.setText("");
		check("textEmpty", "".equals(s.getText()), true);
		s.setText(null);
		check("textBackToNull", s.getText() == null, true);

		final byte[] data = new byte[] { 1, 2, 3 };
		s.setTextByte(data);
		check("textByteSameReference", s.getTextByte() == data, true);
		check("textByteLength", s.getTextByte().length, 3);
		// 回傳本體：外部改內容即改零件內值
		data[0] = 99;
		check("textByteAliasedMutation", s.getTextByte()[0], 99);
		s.setTextByte(null);
		check("textByteBackToNull", s.getTextByte() == null, true);
		s.setTextByte(new byte[0]);
		check("textByteEmptyLength", s.getTextByte().length, 0);

		final PcTextState other = new PcTextState();
		check("instanceIndependentText", other.getText() == null, true);
		check("instanceIndependentByte", other.getTextByte() == null, true);

		if (failures > 0) {
			System.out.println("PcTextStateTest FAILED: " + failures);
			System.exit(1);
		}
		System.out.println("PcTextStateTest PASS");
	}
}
