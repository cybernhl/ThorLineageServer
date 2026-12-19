package com.lineage.server.model;

import java.io.Serializable;

/**
 * 留言版暫存狀態零件（實體拆解第三十三輪自 L1PcInstance 抽出）。
 * 欄位原樣搬移：_board_title/_board_content（留言版暫存文字串，
 * 初始 null），原值存取不複製、不夾取，set null 照收；
 * 發文流程與封包留呼叫端。舊方法一對一同名轉呼叫，
 * 外部讀寫者零改動；不進 DB、無同步。
 * implements Serializable 以不破壞 L1Object 的序列化鏈。
 */
public final class PcBoardState implements Serializable {

	private static final long serialVersionUID = 1L;

	private String _board_title;// 暫存文字串

	public void set_board_title(final String text) {
		this._board_title = text;
	}

	public String get_board_title() {
		return this._board_title;
	}

	private String _board_content;// 暫存文字串

	public void set_board_content(final String text) {
		this._board_content = text;
	}

	public String get_board_content() {
		return this._board_content;
	}
}
