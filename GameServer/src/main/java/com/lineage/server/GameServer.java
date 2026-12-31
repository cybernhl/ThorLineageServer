package com.lineage.server;

import com.add.CustomTaiwanMahjong;
import com.custom.ability.CustomArmorAbility;
import com.custom.ability.CustomWeaponAbility;
import com.custom.bless.BlessStatFactory;
import com.custom.clan.ClanSpecialStatFactory;
import com.lineage.DatabaseAutoBackTimer;
import com.lineage.DatabaseFactory;
import com.lineage.config.Config;
import com.lineage.config.ConfigOther;
import com.lineage.data.item_etcitem.hole.CustomHoleGemData;
import com.lineage.data.item_etcitem.hole.CustomHoleGemDataByArmor;
import com.lineage.data.npc.shop.CustomPlayerShopByNpc;
import com.lineage.mina.CustomSafeConnectIP;
import com.lineage.mina.MinaCoreFactory;
import com.lineage.server.datatables.*;
import com.lineage.server.datatables.storage.PolyStorage;
import com.lineage.server.datatables.storage.NpcScoreStorage;
import com.lineage.server.datatables.storage.TrapTableStorage;
import com.lineage.server.datatables.storage.MobGroupStorage;
import com.lineage.server.datatables.storage.ResolventStorage;
import com.lineage.server.datatables.storage.ItemMsgStorage;
import com.lineage.server.datatables.storage.GetBackRestartStorage;
import com.lineage.server.datatables.storage.DungeonRStorage;
import com.lineage.server.datatables.storage.CastleWarGiftStorage;
import com.lineage.server.datatables.storage.BeginnerStorage;
import com.lineage.server.datatables.storage.MapExpStorage;
import com.lineage.server.datatables.storage.ArmorSetStorage;
import com.lineage.server.datatables.storage.MapLevelStorage;
import com.lineage.server.datatables.storage.PetItemStorage;
import com.lineage.server.datatables.storage.DollPowerStorage;
import com.lineage.server.datatables.storage.EventStorage;
import com.lineage.server.datatables.storage.DungeonStorage;
import com.lineage.server.datatables.storage.CommandsStorage;
import com.lineage.server.datatables.storage.WeaponSkillStorage;
import com.lineage.server.datatables.storage.ItemTeleportStorage;
import com.lineage.server.timecontroller.server.TTEDetectBot;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.lineage.echo.BasePacketPooling;
import com.lineage.list.BadNamesList;
import com.lineage.server.datatables.lock.AccountReading;
import com.lineage.server.datatables.lock.AuctionBoardReading;
import com.lineage.server.datatables.lock.BoardReading;
import com.lineage.server.datatables.lock.BuddyReading;
import com.lineage.server.datatables.lock.CastleReading;
import com.lineage.server.datatables.lock.CharBookReading;
import com.lineage.server.datatables.lock.CharBuffReading;
import com.lineage.server.datatables.lock.CharItemsReading;
import com.lineage.server.datatables.lock.CharItemsTimeReading;
import com.lineage.server.datatables.lock.CharOtherReading;
import com.lineage.server.datatables.lock.CharSkillReading;
import com.lineage.server.datatables.lock.CharacterConfigReading;
import com.lineage.server.datatables.lock.CharacterQuestReading;
import com.lineage.server.datatables.lock.ClanEmblemReading;
import com.lineage.server.datatables.lock.ClanReading;
import com.lineage.server.datatables.lock.DwarfForClanReading;
import com.lineage.server.datatables.lock.DwarfForElfReading;
import com.lineage.server.datatables.lock.DwarfReading;
import com.lineage.server.datatables.lock.FurnitureSpawnReading;
import com.lineage.server.datatables.lock.HouseReading;
import com.lineage.server.datatables.lock.IpReading;
import com.lineage.server.datatables.lock.MailReading;
import com.lineage.server.datatables.lock.PetReading;
import com.lineage.server.datatables.lock.ServerReading;
import com.lineage.server.datatables.lock.SpawnBossReading;
import com.lineage.server.datatables.lock.TownReading;
import com.lineage.server.datatables.sql.CharacterTable;
import com.lineage.server.datatables.sql.OpcodesTable;
import com.lineage.server.model.L1AttackList;
import com.lineage.server.model.L1CastleLocation;
import com.lineage.server.model.Instance.L1DoorInstance;
import com.lineage.server.model.Instance.L1ItemPower;
import com.lineage.server.model.Instance.L1PcInstance;
import com.lineage.server.model.gametime.L1GameTimeClock;
import com.lineage.server.model.map.L1WorldMap;
import com.lineage.server.model.skill.L1SkillMode;
import com.lineage.server.templates.L1PcOther;
import com.lineage.server.thread.GeneralThreadPool;
import com.lineage.server.thread.NpcAiThreadPool;
import com.lineage.server.thread.PcOtherThreadPool;
import com.lineage.server.timecontroller.StartTimer_Event;
import com.lineage.server.timecontroller.StartTimer_Npc;
import com.lineage.server.timecontroller.StartTimer_Pc;
import com.lineage.server.timecontroller.StartTimer_Pet;
import com.lineage.server.timecontroller.StartTimer_Server;
import com.lineage.server.timecontroller.StartTimer_Skill;
import com.lineage.server.utils.PerformanceTimer;
import com.lineage.server.utils.SystemUtil;
import com.lineage.server.world.World;
import com.lineage.server.world.WorldCrown;
import com.lineage.server.world.WorldElf;
import com.lineage.server.world.WorldKnight;
import com.lineage.server.world.WorldPet;
import com.lineage.server.world.WorldSummons;
import com.lineage.server.world.WorldWizard;
import com.william.AutoAddSkillTable;
import com.william.Drop_limit;
import com.william.EnchantOrginal;
import com.william.EnchantOrginal1;
import com.william.BlendTable;
import com.william.L1BlendTable;
import com.william.NpcQuest;
import com.william.NpcTalkTable;
import java.sql.*;

/**
 * 加載服務器設置
 * @author dexc
 *
 */
@SuppressWarnings("unused")
public class GameServer {

	private static final Log _log = LogFactory.getLog(GameServer.class);

	private static GameServer _instance;

	public static GameServer getInstance() {
		if (_instance == null) {
			_instance = new GameServer();
		}
		return _instance;
	}

	public void initialize() throws Exception {
		final PerformanceTimer timer = new PerformanceTimer();
		try {
		/*	_log.info(
					"\n\r--------------------------------------------------" +
					"\n\r       外部設置：經驗倍率: " + ConfigRate.RATE_XP +
					"\n\r       外部設置：正義質倍率: " + ConfigRate.RATE_LA +
					"\n\r       外部設置：有好度倍率: " + ConfigRate.RATE_KARMA +
					"\n\r       外部設置：物品掉落倍率: " + ConfigRate.RATE_DROP_ITEMS +
					"\n\r       外部設置：金幣掉落倍率: " + ConfigRate.RATE_DROP_ADENA +
					"\n\r       外部設置：廣播等級限制: " + ConfigAlt.GLOBAL_CHAT_LEVEL +
					"\n\r       外部設置：PK設置: " + (ConfigAlt.ALT_NONPVP ? "允許":"不允許") +
					"\n\r       外部設置：最大連線設置: " + Config.MAX_ONLINE_USERS +
					"\n\r--------------------------------------------------"
					);*/
			
			BasePacketPooling.init();

			try (Connection con = DatabaseFactory.get().getConnection()) {
				try(PreparedStatement ps = con.prepareStatement("UPDATE `character_pc_shop_data` SET `open_type` = 4")) {
					ps.executeUpdate();
				}
			} catch (SQLException e) {
				System.out.println(e);
			}
			
			ServerReading.get().load();// 載入保留的服務器資料

			IdFactory.get().load();// OBJID

			CharObjidTable.get().load();// 人物已用OBJID預先加載/血盟已用OBJID預先加載

			AccountReading.get().load();// 帳戶名稱資料

			GeneralThreadPool.get();// 線程工廠設置
			
			PcOtherThreadPool.get();// 線程工廠設置
			
			NpcAiThreadPool.get();// 線程工廠設置

			ExpTable.get().load();// 經驗資料庫
			
			SprTable.get().load();// 圖形影格資料

			MapsTable.get().load();// 地圖設置

			final MapExpStorage mapExpTable = MapExpTable.get();
			mapExpTable.load();// 地圖經驗設置
			
			final MapLevelStorage mapLevelTable = MapLevelTable.get();
			mapLevelTable.load();// 地圖等級限制
			
			ItemTimeTable.get().load();// 物品可用時間指定
			
			L1WorldMap.get().load();// MAP

			L1GameTimeClock.init();// 遊戲時間時計

			NpcTable.get().load();// NPC資料
			
			final NpcScoreStorage npcScoreTable = NpcScoreTable.get();
			npcScoreTable.load();// NPC積分資料

			CharacterTable.loadAllCharName();// 載入已用名稱

			CharacterTable.clearOnlineStatus();// 全部狀態離線

			CustomSafeConnectIP.getInstance().loadAll(false);

			// 世界儲存中心資料建立
			World.get();
			
			WorldCrown.get();
			
			WorldKnight.get();
			
			WorldElf.get();
			
			WorldWizard.get();
			
		//	WorldDarkelf.get();
			
			WorldPet.get();
			
			WorldSummons.get();

			final TrapTableStorage trapTable = TrapTable.get();
			trapTable.load();// 陷阱資料
			
			TrapsSpawn.get().load();// 陷阱召喚資料

			ItemTable.get().load();// 道具物品資料

			CustomHoleGemData.getInstance().loadAll();
			CustomHoleGemDataByArmor.getInstance().loadAll();
			BlessStatFactory.getInstance().loadAll();

			FinalKillDropFactory.getInstance().load();

			CustomPlayerShopByNpc.getInstance().loadALl();

			DropTable.get().load();// 掉落物品資料

			DropMapTable.get().load();// 掉落物品資料

			DropItemTable.get().load();// 掉落物品機率資料

			SkillsTable.get().load();// 技能設置資料
			
			SkillsItemTable.get().load();// 購買技能 金幣/材料 設置資料

			final MobGroupStorage mobGroupTable = MobGroupTable.get();
			mobGroupTable.load();// MOB隊伍資料

			SpawnTable.get().load();// 召喚清單

			final PolyStorage polyTable = PolyTable.get();
			polyTable.load();// 人物變身資料

			ShopTable.get().load();// 商店販賣資料
			
			ShopCnTable.get().load();// 特殊商店販賣資料

			final DungeonStorage dungeonTable = DungeonTable.get();
			dungeonTable.load();// 地圖切換點設置

			final DungeonRStorage dungeonRTable = DungeonRTable.get();
			dungeonRTable.load();// 地圖切換點設置(多點)

			NPCTalkDataTable.get().load();// NPC對話資料

			NpcSpawnTable.get().load();// 召喚NPC資料
//			CustomBaccarat.getInstance().load();

			DwarfForClanReading.get().load();// 血盟倉庫資料建立
			
			ClanReading.get().load();// 血盟資料

			ClanEmblemReading.get().load();// 血盟盟輝資料

			CastleReading.get().load();// 城堡資料

			L1CastleLocation.setCastleTaxRate(); // 城堡稅收數據

			final GetBackRestartStorage getBackRestartTable = GetBackRestartTable.get();
			getBackRestartTable.load();// 回城座標資料
			
			DoorSpawnTable.get().load();// 門資料

			final WeaponSkillStorage weaponSkillTable = WeaponSkillTable.get();
			weaponSkillTable.load();// 技能武器資料

			NpcActionTable.load();// NPC XML對話結果資料

			GetbackTable.loadGetBack();// 回村座標設置

			PetTypeTable.load();// 寵物種族資料

			final PetItemStorage petItemTable = PetItemTable.get();
			petItemTable.load();// 寵物道具資料
			
			ItemBoxTable.get().load();// 箱子開出物設置

			final ResolventStorage resolventTable = ResolventTable.get();
			resolventTable.load();// 溶解物品設置

			NpcTeleportTable.get().load();// NPC傳送點設置

			NpcChatTable.get().load();// NPC會話資料

			final ArmorSetStorage armorSetTable = ArmorSetTable.get();
			armorSetTable.load();// 套裝設置

			final ItemTeleportStorage itemTeleportTable = ItemTeleportTable.get();
			itemTeleportTable.load();// 傳送卷軸傳送點定義
			
			ItemPowerUpdateTable.get().load();// 特殊物品升級資料
			ItemPowerUpdateTable2.get().load();// 特殊物品升級資料
			ItemPowerUpdateTable3.get().load();// 特殊物品升級資料

			final CommandsStorage commandsTable = CommandsTable.get();
			commandsTable.load();// GM命令

			final BeginnerStorage beginnerTable = BeginnerTable.get();
			beginnerTable.load();// 新手物品資料
			
			ItemRestrictionsTable.get().load();// 物品交易限制清單

			CustomArmorAbility.getInstance().load();

			CustomWeaponAbility.getInstance().load();

			ClanSpecialStatFactory.getInstance().load();

			// TODO 預先加載SQL資料

			// 召喚BOSS資料
			SpawnBossReading.get().load();

			// 血盟小屋
			HouseReading.get().load();

			// 禁止位置
			IpReading.get().load();
			BadIpDatabase.load();

			// 村莊資料
			TownReading.get().load();

			// 信件資料
			MailReading.get().load();

			// 拍賣公告欄資料
			AuctionBoardReading.get().load();

			// 佈告欄資料
			BoardReading.get().load();

			// 保留技能紀錄
			CharBuffReading.get().load();

			// 人物技能紀錄
			CharSkillReading.get().load();

			// 人物快速鍵紀錄
			CharacterConfigReading.get().load();

			// 人物好友紀錄
			BuddyReading.get().load();

			// 人物記憶座標紀錄資料
			CharBookReading.get().load();

			// 人物額外紀錄資料
			CharOtherReading.get().load();
			
			// 任務紀錄
			CharacterQuestReading.get().load();

			// 建立角色名稱時禁止使用的字元
			BadNamesList.get().load();

			// 景觀設置資料
			SceneryTable.get().load();
			
			// 照明資料
			LightSpawnTable.getInstance();

			// 各項技能設置啟用
			L1SkillMode.get().load();
			
			// 物理攻擊/魔法攻擊判定
			L1AttackList.load();

			// 物品能力值
			L1ItemPower.load();
			
			// 加載連續魔法減低損傷資料
			L1PcInstance.load();

			/* 附魔資料建立 */
			CustomAttachStatTable.get().load();
			CustomSpecialStatTable.get().load();

			// 背包資料建立
			CharItemsReading.get().load();
			
			// 倉庫資料建立
			DwarfReading.get().load();
			
			// 精靈倉庫資料建立
			DwarfForElfReading.get().load();
			
			// 娃娃能力資料
			final DollPowerStorage dollPowerTable = DollPowerTable.get();
			dollPowerTable.load();

			// 寵物資料
			PetReading.get().load();
			
			// 人物背包物品使用期限資料
			CharItemsTimeReading.get().load();
			
			// 人物其他相關設置表
			L1PcOther.load();
			
			
			// 各項特殊活動設置啟動
			final EventStorage eventTable = EventTable.get();
			eventTable.load();
			
			// 特殊活動設置召喚啟動
			if (eventTable.size() > 0) {
				EventSpawnTable.get().load();
			}
			
			// 任務(副本)地圖設置加載
			QuestMapTable.get().load();

			// 傢俱召喚資料
			FurnitureSpawnReading.get().load();

			// 打寶公告
			final ItemMsgStorage itemMsgTable = ItemMsgTable.get();
			itemMsgTable.load();
			
			// 武器額外傷害資料
			WeaponPowerTable.get().load();
			
			// 漁獲資料
			FishingTable.get().load();
			
			// 攻城獎勵
			final CastleWarGiftStorage castleWarGiftTable = CastleWarGiftTable.get();
			castleWarGiftTable.load();
			
			//道具使用系統
			ItemUseTable.get();
			
			// W系統NPC對話
			NpcTalkTable.get();
			
			// W系統NPC任務
			NpcQuest.get();
			/** 道具製造DB化 */
			final BlendTable blendTable = L1BlendTable.getInstance();
			blendTable.loadBlendTable();
			/**武器加成 */
			EnchantOrginal.getInstance();// 武器加成
			EnchantOrginal1.getInstance();// 装备加成
			InnTable.getInstance();

			final TTEDetectBot wgjc = new TTEDetectBot();
			if (ConfigOther.wgjc_kg) {
				wgjc.start();
			}

			// TODO TIMER
			// 自动学魔法
			AutoAddSkillTable.get();
			
			// 載入限制道具數量
			Drop_limit.get();
			CustomTaiwanMahjong.get().load();

			// 服務器專用時間軸
			final StartTimer_Server startTimer = new StartTimer_Server();
			startTimer.start();

			// PC專用時間軸
			final StartTimer_Pc pcTimer = new StartTimer_Pc();
			pcTimer.start();

			// NPC專用時間軸
			final StartTimer_Npc npcTimer = new StartTimer_Npc();
			npcTimer.start();

			// PET專用時間軸
			final StartTimer_Pet petTimer = new StartTimer_Pet();
			petTimer.start();

			// SKILL專用時間軸
			final StartTimer_Skill skillTimer = new StartTimer_Skill();
			skillTimer.start();
			
			// EVENT專用時間軸
			final StartTimer_Event eventTimer = new StartTimer_Event();
			eventTimer.start();

			// 自動備份時間軸
			final DatabaseAutoBackTimer backTimer = new DatabaseAutoBackTimer();
			backTimer.start();

			// 設置關機導向
			Runtime.getRuntime().addShutdownHook(Shutdown.getInstance());
			

			// TODO 它向設置
			
			// 打開關閉的門
			L1DoorInstance.openDoor();
			final String[] portList = Config.GAME_SERVER_PORT.split("-");
			for (String ports : portList) {

				int key = Integer.parseInt(ports);
				new MinaCoreFactory(key).run();
			}

			
			// 加載封包存放
			OpcodesTable.get().load();
			//_log.info("遊戲伺服器啟動完成!!");

		} catch (final Exception e) {
			_log.error(e.getLocalizedMessage(), e);

		} finally {
			final String osname = System.getProperties().getProperty("os.name");
			final String username = System.getProperties().getProperty("user.name");

	final String ver = "\n\r--------------------------------------------------"
				+ "\n\r       2020仿正  【1.82 歷史懷舊版火窟版】-"
				+ "\n\r--------------------------------------------------";
			_log.info(ver);
			 SystemUtil.printMemoryUsage(_log);
		}
	}
}
