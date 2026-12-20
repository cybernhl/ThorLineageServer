package com.lineage.server.clientpackets;

/**
 * NPC 對話分派共享變數 context（實體拆解第一百一十輪自
 * C_NPCAction 建構子抽出，context 化首輪）。原區域變數
 * materials/counts/createitem/createcount/htmlid/
 * success_htmlid/failure_htmlid/htmldata 逐字移入，
 * 初始全 null；分派順序、guard、收尾 sendPackets 出口
 * 本輪不動，只換儲存位置，為後續 handler 主題組抽取
 * 與封包紀錄測試縫鋪路。欄位 public 供同 package
 * 分派與後續 handler 直接存取（原區域變數語意）。
 */
public final class NpcActionContext {

	public int[] materials = null;

	public int[] counts = null;

	public int[] createitem = null;

	public int[] createcount = null;

	public String htmlid = null;

	public String successHtmlid = null;

	public String failureHtmlid = null;

	public String[] htmldata = null;
}
