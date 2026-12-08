package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import battle.BattleManager;
import map.GameMap;
import map.MapNode;
import model.Ally;
import model.Enemy;
import model.GameCharacter;
import model.Party;

// GameService 구현 (백엔드의 입구)
public class GameServiceImpl implements GameService {
	private final Random random;
	private Party party;
	private GameMap map;
	private BattleManager battle; // 전투 중이 아니면 null
	private boolean gameClear;

	public GameServiceImpl() {
		this(new Random());
	}

	public GameServiceImpl(Random random) {
		this.random = random;
	} // 테스트용: 시드 지정

	@Override
	public void startNewGame() {
		party = new Party();
		map = new GameMap(random);
		battle = null;
		gameClear = false;
	}

	@Override
	public List<JobType> getAvailableJobs() {
		List<JobType> list = new ArrayList<>();
		for (JobType job : JobType.values()) {
			if (!party.hasJob(job))
				list.add(job);
		}
		return list;
	}

	@Override
	public void addCharacter(JobType job) {
		if (party.hasJob(job))
			throw new IllegalArgumentException("이미 있는 직업입니다: " + job);
		party.add(Ally.create(job));
	}

	@Override
	public MapInfo getMap() {
		List<NodeInfo> nodes = new ArrayList<>();
		for (MapNode n : map.getAllNodes()) {
			nodes.add(new NodeInfo(n.getId(), n.getFloor(), n.getType(), n.isCleared()));
		}
		MapNode cur = map.getCurrent();
		return new MapInfo(nodes, cur == null ? -1 : cur.getId());
	}

	@Override
	public List<Integer> getSelectableNodes() {
		List<Integer> ids = new ArrayList<>();
		for (MapNode n : map.getSelectable())
			ids.add(n.getId());
		return ids;
	}

	@Override
	public NodeType enterNode(int nodeId) {
		MapNode node = map.moveTo(nodeId);
		NodeType type = node.getType();
		if (type == NodeType.NORMAL || type == NodeType.ELITE || type == NodeType.BOSS) {
			battle = new BattleManager(party, BattleManager.createEnemies(type), random);
		} else {
			battle = null;
			node.setCleared(); // 시작방, 특수방은 들어가면 클리어
		}
		return type;
	}

	@Override
	public BattleState getBattleState() {
		if (battle == null)
			throw new IllegalStateException("전투 중이 아닙니다.");
		List<CharacterInfo> allies = new ArrayList<>();
		for (Ally a : party.getMembers())
			allies.add(toInfo(a));
		List<CharacterInfo> enemies = new ArrayList<>();
		for (Enemy e : battle.getEnemies())
			enemies.add(toInfo(e));
		return new BattleState(allies, enemies, battle.getCurrentActor(), battle.getRound(), party.getCoinRate());
	}

	// 게임 객체 → 읽기 전용 DTO
	private CharacterInfo toInfo(GameCharacter c) {
		return new CharacterInfo(c.getName(), c.getHp(), c.getMaxHp(), c.getMp(), c.getMaxMp(), c.getAttack(),
				c.getSkillPower(), c.getSkillCost(), c.isAlive());
	}

	@Override
	public List<BattleEvent> act(ActionType action) {
		if (battle == null)
			throw new IllegalStateException("전투 중이 아닙니다.");
		List<BattleEvent> events = battle.act(action);
		if (battle.isWin()) {
			map.getCurrent().setCleared();
			if (map.getCurrent().getType() == NodeType.BOSS)
				gameClear = true;
		}
		return events;
	}

	@Override
	public boolean isBattleOver() {
		return battle != null && battle.isOver();
	}

	@Override
	public boolean isGameOver() {
		return !party.getMembers().isEmpty() && party.isAllDead();
	}

	@Override
	public boolean isGameClear() {
		return gameClear;
	}

	@Override
	public void chooseReward(ActionType stat) {
		NodeType type = map.getCurrent().getType();
		if (type == NodeType.NORMAL)
			party.addStatToAlive(stat, 3); // 일반: +3
		else if (type == NodeType.ELITE)
			party.multiplyStatToAlive(stat, 1.2); // 엘리트: ×1.2
		else
			throw new IllegalStateException("보상을 받을 수 있는 노드가 아닙니다.");
	}

	@Override
	public void enhance(ActionType stat) {
		party.multiplyStatToAlive(stat, 1.2);
	}

	@Override
	public void increaseCoinRate() {
		party.increaseCoinRate();
	}

	@Override
	public void fullHeal() {
		party.fullRestoreAll();
	}
}