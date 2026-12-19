package com.lineage.server.model;

import java.io.Serializable;

/**
 * 其他經驗/名稱零件（實體拆解第五十四輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_OtherExpByItem（道具經驗增加，不永久儲存，
 * 初始 0，原值存取無夾取）、OtherName（初始 null，原值存取，
 * null 可寫回）。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcOtherState implements Serializable {

	private static final long serialVersionUID = 1L;

	private int _OtherExpByItem = 0;

	public int getOtherExpByItem() {
		return _OtherExpByItem;
	}

	public void setOtherExpByItem(int i) {
		_OtherExpByItem = i;
	}

	private String OtherName;

	public String getOtherName() {
		return this.OtherName;
	}

	public void setOtherName(final String s) {
		this.OtherName = s;
	}
}
