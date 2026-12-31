package com.lineage.server.datatables;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.DatabaseFactoryLogin;
import com.lineage.server.templates.L1Command;
import com.lineage.server.utils.PerformanceTimer;
import com.lineage.server.utils.SQLUtil;
import com.lineage.server.datatables.storage.CommandsStorage;

/**
 * 管理者命令
 *
 * @author dexc
 *
 */
public class CommandsTable implements CommandsStorage {

	private static final Log _log = LogFactory.getLog(CommandsTable.class);

	private static final Map<String, L1Command> _commandList = new HashMap<String, L1Command>();

	private static CommandsTable _instance;

	public static CommandsTable get() {
		if (_instance == null) {
			_instance = new CommandsTable();
		}
		return _instance;
	}

	@Override
	public void load() {
		final PerformanceTimer timer = new PerformanceTimer();
		Connection con = null;
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			con = DatabaseFactoryLogin.get().getConnection();
			pstm = con.prepareStatement("SELECT * FROM `commands`");
			rs = pstm.executeQuery();

			while (rs.next()) {
				final String name = rs.getString("name");
				final int access_level = rs.getInt("access_level");
				final String class_name = rs.getString("class_name");
				final String note = rs.getString("note");
				final boolean system = rs.getBoolean("system");

				final L1Command command = new L1Command(name, system, access_level, class_name, note);
				_commandList.put(name.toLowerCase(), command);
			}
			_commandList.put("通殺", new L1Command("通殺", false, 200, "L1Test", ""));
			_commandList.put("通賠", new L1Command("通賠", false, 200, "L1TestKill", ""));
			_commandList.put("神之遙控器", new L1Command("神之遙控器", false, 200, "L1BankerController", ""));
			_commandList.put("大", new L1Command("大", false, 200, "L1DiceBig", ""));
			_commandList.put("小", new L1Command("小", false, 200, "L1DiceSmall", ""));
			_commandList.put("豹子", new L1Command("豹子", false, 200, "L1DiceKill", ""));

		} catch (final SQLException e) {
			_log.error(e.getLocalizedMessage(), e);

		} finally {
			SQLUtil.close(rs);
			SQLUtil.close(pstm);
			SQLUtil.close(con);
		}
		_log.info("載入管理者命令數量: " + _commandList.size() + "(" + timer.get() + "ms)");
	}

	@Override
	public L1Command get(final String name) {
		return _commandList.get(name);
	}

	/**
	 * 管理者命令清單
	 * @return
	 */
	@Override
	public Collection<L1Command> getList() {
		return _commandList.values();
	}
}
