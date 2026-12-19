package com.lineage.server.model;

import java.io.Serializable;

/**
 * 正義值/面向零件（實體拆解第八十二輪自 L1Character 抽出）。
 * 欄位原樣搬移：_lawful（set 原值無夾取，addLawful 夾
 * -32768..32767 的既有寫法逐字保留）、_heading（原值無
 * 範圍驗證，0..7 以外照存的怪癖保留）。addLawful 的
 * synchronized 與 S_Lawful 封包副作用留呼叫端。每
 * Character 一份。舊方法一對一轉呼叫，外部介面零改動；
 * 不進 DB。implements Serializable 以不破壞序列化鏈。
 */
public final class CharacterLawfulHeadingState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _lawful;

	private int _heading;

	public int getLawful() {
		return this._lawful;
	}

	public void setLawful(final int i) {
		this._lawful = i;
	}

	public void addLawful(final int i) {
		this._lawful += i;
		if (this._lawful > 32767) {
			this._lawful = 32767;

		} else if (this._lawful < -32768) {
			this._lawful = -32768;
		}
	}

	public int getHeading() {
		return this._heading;
	}

	public void setHeading(final int i) {
		this._heading = i;
	}
}
