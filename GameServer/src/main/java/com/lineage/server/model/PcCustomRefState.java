package com.lineage.server.model;

import java.io.Serializable;

import com.custom.LookPlayerInstance;
import com.custom.clan.ClanStatData;

/**
 * 自訂功能參照零件（實體拆解第六十三輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：lookPlayerInstance（查看玩家裝備）、
 * clanStatData（血盟階級加成資料），皆初始 null、參照原值存取
 * 不複製（setClanStatData(null) 清除的既有用法保留）。
 * 兩型別皆未 implements Serializable，與原欄位相同：
 * 非 null 時序列化行為不變（原樣保留，不擅自加 transient）。
 * 舊方法一對一同名轉呼叫，外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcCustomRefState implements Serializable {

	private static final long serialVersionUID = 1L;

	private LookPlayerInstance lookPlayerInstance;

	public void setLookPlayerInstance(LookPlayerInstance lookPlayerInstance) {
		this.lookPlayerInstance = lookPlayerInstance;
	}

	public LookPlayerInstance getLookPlayerInstance() {
		return lookPlayerInstance;
	}

	private ClanStatData clanStatData;

	public final ClanStatData getClanStatData() {
		return this.clanStatData;
	}

	public void setClanStatData(final ClanStatData statData) {
		this.clanStatData = statData;
	}
}
