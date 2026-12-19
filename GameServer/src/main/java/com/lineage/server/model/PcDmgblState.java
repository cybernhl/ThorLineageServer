package com.lineage.server.model;

import java.io.Serializable;

/**
 * 武器加成攻擊倍率零件（實體拆解第六十二輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_dmgbl（初始 1.0D，註解「经验值增加」與
 * getter/setter 註解「武器加成攻击倍率」不一致，原樣保留），
 * 原值存取、不夾取（負值/零照收）。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcDmgblState implements Serializable {

	private static final long serialVersionUID = 1L;

	private double _dmgbl = 1.0D;// 经验值增加

	public void setdmgbl(double d) {
		_dmgbl = d;
	}

	public double getdmgbl() {
		return _dmgbl;
	}
}
