package com.lineage.server.model;

import java.io.Serializable;

/**
 * 暫存文字零件（實體拆解第四十五輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_text（暫存文字串/收件者）、_textByte
 * （暫存 byte[] 陣列），初始皆 null；參照原樣存取不複製，
 * getTextByte 回傳本體（外部改內容即改零件內值）怪癖保留。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcTextState implements Serializable {

	private static final long serialVersionUID = 1L;

	private String _text;

	public void setText(final String text) {
		this._text = text;
	}

	public String getText() {
		return this._text;
	}

	private byte[] _textByte = null;

	public void setTextByte(final byte[] textByte) {
		this._textByte = textByte;
	}

	public byte[] getTextByte() {
		return this._textByte;
	}
}
